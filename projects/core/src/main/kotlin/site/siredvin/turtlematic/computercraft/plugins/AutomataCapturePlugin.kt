package site.siredvin.turtlematic.computercraft.plugins

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.lua.LuaException
import dan200.computercraft.api.lua.LuaFunction
import dan200.computercraft.api.lua.MethodResult
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import site.siredvin.broccolium.modules.platform.PlatformRegistries
import site.siredvin.broccolium.modules.platform.PlatformToolkit
import site.siredvin.broccolium.modules.tricks.DropConsumer
import site.siredvin.turtlematic.computercraft.operations.SingleOperation
import site.siredvin.turtlematic.computercraft.peripheral.automatas.BaseAutomataCorePeripheral
import site.siredvin.turtlematic.tags.BlockTags
import site.siredvin.turtlematic.tags.EntityTags
import site.siredvin.tweakium.modules.peripheral.api.*
import site.siredvin.tweakium.modules.peripheral.representation.LuaRepresentation
import site.siredvin.tweakium.modules.platform.ComputerPlatformToolkit
import java.util.function.Predicate

class AutomataCapturePlugin(
    automataCore: BaseAutomataCorePeripheral,
    private val allowedMods: Set<InteractionMode>,
    private val suitableEntity: Predicate<Entity> = Predicate { false },
) : AutomataCorePlugin(automataCore) {

    companion object {
        private const val STORED_OBJECT_NBT_KEY = "storedObject"
        private const val STORED_OBJECT_TYPE_NBT_KEY = "storedObjectType"

        fun isSomethingPresent(dataStorage: IDataStorage): Boolean = !dataStorage.getCompound(STORED_OBJECT_NBT_KEY).isEmpty

        fun getStoredType(dataStorage: IDataStorage): InteractionMode? = InteractionMode.optValueOf(dataStorage.getString(STORED_OBJECT_TYPE_NBT_KEY))

        fun getStoredData(dataStorage: IDataStorage): CompoundTag = dataStorage.getCompound(STORED_OBJECT_NBT_KEY)

        fun extractEntity(dataStorage: IDataStorage, level: Level): Entity? {
            if (getStoredType(dataStorage) != InteractionMode.ENTITY) {
                return null
            }
            val data = getStoredData(dataStorage)
            val type: EntityType<*>? = EntityType.byString(data.getString("entity")).orElse(null)
            if (type != null) {
                val entity: Entity = type.create(level) ?: return null
                entity.load(data)
                return entity
            }
            return null
        }

        fun extractBlock(dataStorage: IDataStorage): Pair<BlockState, CompoundTag>? {
            if (getStoredType(dataStorage) != InteractionMode.BLOCK) {
                return null
            }
            val data: CompoundTag = getStoredData(dataStorage)
            val blockState = NbtUtils.readBlockState(PlatformRegistries.BLOCKS, data.getCompound("state"))
            if (blockState.isAir) {
                return null
            }
            return Pair(blockState, data.getCompound("nbt"))
        }
    }

    override val operations: List<IPeripheralOperation<*>>
        get() = listOf(SingleOperation.CAPTURE)

    protected val isFilled: Boolean
        get() = isSomethingPresent(automataCore.peripheralOwner.dataStorage)

    protected fun saveSomething(data: CompoundTag, type: InteractionMode) {
        automataCore.peripheralOwner.dataStorage.putCompound(STORED_OBJECT_NBT_KEY, data)
        automataCore.peripheralOwner.dataStorage.putString(STORED_OBJECT_TYPE_NBT_KEY, type.toString())
        //? if <1.21 {
        print("5")
        //?}
    }

    protected val storedData: CompoundTag
        get() = getStoredData(automataCore.peripheralOwner.dataStorage)

    protected val storedType: InteractionMode?
        get() = getStoredType(automataCore.peripheralOwner.dataStorage)

    protected fun clear() {
        automataCore.peripheralOwner.dataStorage.remove(STORED_OBJECT_NBT_KEY)
        automataCore.peripheralOwner.dataStorage.remove(STORED_OBJECT_TYPE_NBT_KEY)
    }

    protected fun captureEntity(hit: EntityHitResult): MethodResult {
        val entity = hit.entity
        if (entity is Player || !entity.isAlive) {
            return MethodResult.of(null, "Unsuitable entity")
        }
        if (entity.type.`is`(EntityTags.CAPTURE_BLOCKLIST)) {
            return MethodResult.of(null, "Entity in blacklist")
        }
        return automataCore.withOperation(
            SingleOperation.CAPTURE,
            IPeripheralFunction {
                val nbt = CompoundTag()
                nbt.putString("entity", EntityType.getKey(entity.type).toString())
                entity.saveWithoutId(nbt)
                DropConsumer.configure(entity.level(), entity.blockPosition(), { ItemStack.EMPTY }, range = 4.0)
                entity.remove(Entity.RemovalReason.CHANGED_DIMENSION)
                DropConsumer.reset()
                saveSomething(nbt, InteractionMode.ENTITY)
                MethodResult.of(true)
            },
            IPeripheralCheck {
                if (isFilled) return@IPeripheralCheck MethodResult.of(null, "Something else already captured")
                null
            },
        )
    }

    protected fun captureBlock(hit: BlockHitResult): MethodResult {
        val owner = automataCore.peripheralOwner
        val level = owner.level!!
        val state = level.getBlockState(hit.blockPos)
        if (owner.withPlayer({ PlatformToolkit.get().isBlockProtected(hit.blockPos, state, it.fakePlayer) })) {
            return MethodResult.of(null, "Block is protected")
        }
        if (state.`is`(BlockTags.CAPTURE_BLOCKLIST)) {
            return MethodResult.of(null, "Block is in blacklist")
        }
        if (!state.fluidState.isEmpty) {
            return MethodResult.of(null, "Cannot capture fluids")
        }
        return automataCore.withOperation(
            SingleOperation.CAPTURE,
            {
                val serializedData = CompoundTag()
                serializedData.put("state", NbtUtils.writeBlockState(state))
                val entity = level.getBlockEntity(hit.blockPos)
                if (entity != null) {
                    //? if <1.21 {
                    serializedData.put("nbt", entity.saveWithoutMetadata())
                    //?} else {
                    /*serializedData.put("nbt", entity.saveWithoutMetadata(PlatformToolkit.get().registries!!))*/
                    //?}
                }
                saveSomething(serializedData, InteractionMode.BLOCK)
                DropConsumer.configure(level, hit.blockPos, { ItemStack.EMPTY }, range = 4.0)
                level.setBlockAndUpdate(hit.blockPos, Blocks.AIR.defaultBlockState())
                DropConsumer.reset()
                MethodResult.of(true)
            },
            IPeripheralCheck {
                if (isFilled) return@IPeripheralCheck MethodResult.of(null, "Something else already captured")
                null
            },
        )
    }

    protected fun releaseEntity(): MethodResult {
        val owner = automataCore.peripheralOwner
        val extractedEntity = extractEntity(automataCore.peripheralOwner.dataStorage, automataCore.peripheralOwner.level!!) ?: return MethodResult.of(null, "Problem with entity unpacking")
        val blockPos = owner.pos.offset(owner.facing.normal)
        extractedEntity.absMoveTo(blockPos.x + 0.5, blockPos.y.toDouble(), blockPos.z + 0.5, 0f, 0f)
        clear()
        owner.level!!.addFreshEntity(extractedEntity)
        return MethodResult.of(true)
    }

    protected fun releaseBlock(): MethodResult {
        val owner = automataCore.peripheralOwner
        val level = owner.level!!
        val extractedBlock = extractBlock(owner.dataStorage) ?: return MethodResult.of(null, "Problem with block unpacking")
        val pos = owner.pos.offset(owner.facing.normal)
        if (!level.isEmptyBlock(pos)) {
            return MethodResult.of(null, "Target area should be empty")
        }
        val isProtected = owner.withPlayer(
            { PlatformToolkit.get().isBlockProtected(pos, level.getBlockState(pos), it.fakePlayer) },
        )
        if (isProtected) {
            return MethodResult.of(null, "This block is protected")
        }
        level.setBlockAndUpdate(pos, extractedBlock.first)
        val entity = level.getBlockEntity(pos)
        if (entity != null && !extractedBlock.second.isEmpty) {
            //? if <1.21 {
            entity.load(extractedBlock.second)
            //?} else {
            /*entity.loadWithComponents(extractedBlock.second, PlatformToolkit.get().registries!!)*/
            //?}
        }
        clear()
        return MethodResult.of(true)
    }

    @LuaFunction(mainThread = true)
    @Throws(LuaException::class)
    fun capture(arguments: IArguments): MethodResult {
        val mode = InteractionMode.luaValueOf(arguments.getString(0), allowedMods)
        val directionArgument = arguments.optString(1)
        val overwrittenDirection = if (directionArgument.isEmpty) {
            null
        } else {
            VerticalDirection.luaValueOf(
                directionArgument.get(),
            )
        }
        val hit = automataCore.peripheralOwner.withPlayer({
            it.findHit(
                skipEntity = mode.skipEntry,
                skipBlock = mode.skipBlock,
                entityFilter = suitableEntity,
            )
        }, overwrittenDirection = overwrittenDirection?.minecraftDirection)
        return when (hit.type) {
            HitResult.Type.MISS -> MethodResult.of(null, "nothing found")
            HitResult.Type.BLOCK -> captureBlock(hit as BlockHitResult)
            HitResult.Type.ENTITY -> captureEntity(hit as EntityHitResult)
            else -> throw LuaException("This should never, never happen at all")
        }
    }

    @LuaFunction(mainThread = true)
    fun release(): MethodResult {
        if (!isFilled) return MethodResult.of(null, "Nothing is stored")
        return when (storedType) {
            InteractionMode.BLOCK -> releaseBlock()
            InteractionMode.ENTITY -> releaseEntity()
            InteractionMode.ANY, null -> throw LuaException("This is pretty impossible to occur, how is this?")
        }
    }

    @get:LuaFunction(mainThread = true)
    val captured: MethodResult
        get() {
            return when (storedType) {
                InteractionMode.ENTITY -> {
                    val entity = extractEntity(automataCore.peripheralOwner.dataStorage, automataCore.peripheralOwner.level!!)!!
                    val base = LuaRepresentation.forEntity(entity)
                    val tag = CompoundTag()
                    entity.saveWithoutId(tag)
                    if (!tag.isEmpty) {
                        val serializerTag = ComputerPlatformToolkit.get().nbtToLua(tag)
                        if (serializerTag != null) {
                            base["nbt"] = serializerTag
                        }
                    }
                    MethodResult.of(base)
                }
                InteractionMode.BLOCK -> {
                    val blockData = extractBlock(automataCore.peripheralOwner.dataStorage)!!
                    val base = LuaRepresentation.forBlockState(blockData.first)
                    if (!blockData.second.isEmpty) {
                        val serializerTag = ComputerPlatformToolkit.get().nbtToLua(blockData.second)
                        if (serializerTag != null) {
                            base["nbt"] = serializerTag
                        }
                    }
                    MethodResult.of(base)
                }
                InteractionMode.ANY, null -> MethodResult.of(emptyMap<String, Any>())
            }
        }
}
