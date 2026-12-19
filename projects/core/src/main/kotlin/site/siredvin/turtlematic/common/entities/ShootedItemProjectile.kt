@file:Suppress("ktlint:standard:import-ordering") // Stonecutter selects imports before compilation.

package site.siredvin.turtlematic.common.entities

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.Containers
import net.minecraft.world.entity.projectile.ItemSupplier
import net.minecraft.world.entity.projectile.ThrowableProjectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3
import site.siredvin.broccolium.modules.base.ext.toBlockPos
//? if <1.21 {
import site.siredvin.broccolium.modules.storage.item.AgnosticItemSinkLookup
//?} else {
/*import site.siredvin.broccolium.modules.platform.PlatformToolkit
import site.siredvin.broccolium.modules.storage.item.AgnosticItemStorageLookup*/
//?}
import site.siredvin.broccolium.modules.storage.item.ItemStorageUtils
import site.siredvin.turtlematic.common.setup.EntityTypes

class ShootedItemProjectile(level: Level, x: Double, y: Double, z: Double) :
    ThrowableProjectile(EntityTypes.SHOOTED_ITEM_TYPE.get(), x, y, z, level),
    ItemSupplier {

    constructor(level: Level) : this(level, 0.0, 0.0, 0.0)

    companion object {
        private val DATA_ITEM_STACK: EntityDataAccessor<ItemStack> = SynchedEntityData.defineId(ShootedItemProjectile::class.java, EntityDataSerializers.ITEM_STACK)
        private const val DEFAULT_DECAY_TICKS = 10
    }

    var stack: ItemStack
        get() = getEntityData().get(DATA_ITEM_STACK) as ItemStack
        set(value) {
            entityData.set(DATA_ITEM_STACK, value.copy())
        }

    private var decayTicker: Int = DEFAULT_DECAY_TICKS
    private var startDecaying: Boolean = false

    override fun onHitBlock(hit: BlockHitResult) {
        if (!level().isClientSide) {
            val targetableStorage =
                //? if <1.21 {
                AgnosticItemSinkLookup.extractFromBlock(level(), hit.blockPos, level().getBlockEntity(hit.blockPos), hit.direction.opposite)
            //?} else {
            /*AgnosticItemStorageLookup.extractFromBlock(level(), hit.blockPos, level().getBlockEntity(hit.blockPos), hit.direction.opposite)*/
            //?}
            if (targetableStorage != null) {
                this.kill()
                ItemStorageUtils.toInventoryOrToWorld(stack, targetableStorage, hit.blockPos, level())
                return
            }
        }
        super.onHitBlock(hit)
        if (deltaMovement.length() != 0.0) {
            deltaMovement = Vec3.ZERO
            startDecaying = true
        }
    }

    override fun onHitEntity(hit: EntityHitResult) {
        if (!level().isClientSide) {
            //? if <1.21 {
            val targetableStorage = AgnosticItemSinkLookup.extractFromEntity(level(), hit.entity, null)
            //?} else {
            /*val targetableStorage = AgnosticItemStorageLookup.extractFromEntity(level(), hit.entity, null)*/
            //?}
            if (targetableStorage != null) {
                this.kill()
                ItemStorageUtils.toInventoryOrToWorld(stack, targetableStorage, hit.location.toBlockPos(), level())
                return
            }
        }
        super.onHitEntity(hit)
        //? if >=1.21 {
    /*}

    override fun defineSynchedData(p0: SynchedEntityData.Builder) {
        p0.define(DATA_ITEM_STACK, ItemStack.EMPTY).build()*/
        //?}
    }

    override fun tick() {
        super.tick()
        if (!level().isClientSide) {
            if (deltaMovement.length() == 0.0) {
                if (startDecaying) {
                    decayTicker--
                    if (decayTicker <= 0) {
                        Containers.dropItemStack(level(), x, y + 0.5, z, stack)
                        this.kill()
                    }
                }
            }
        }
    }

    //? if <1.21 {
    override fun defineSynchedData() {
        getEntityData().define(DATA_ITEM_STACK, ItemStack.EMPTY)
    }

    //?}
    override fun isNoGravity(): Boolean = super.isNoGravity() || deltaMovement.length() == 0.0

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        val stack = this.stack
        if (!stack.isEmpty) {
            //? if <1.21 {
            tag.put("Item", stack.save(CompoundTag()))
            //?} else {
            /*tag.put("Item", stack.save(PlatformToolkit.get().registries!!, CompoundTag()))*/
            //?}
        }
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)
        //? if <1.21 {
        stack = ItemStack.of(tag.getCompound("Item"))
        //?} else {
        /*stack = ItemStack.parseOptional(PlatformToolkit.get().registries!!, tag.getCompound("Item"))*/
        //?}
    }

    override fun getItem(): ItemStack = stack
}
