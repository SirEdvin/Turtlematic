@file:Suppress("ktlint:standard:import-ordering") // Stonecutter selects imports before compilation.

package site.siredvin.turtlematic.computercraft.turtle

import dan200.computercraft.api.turtle.ITurtleAccess
//? if >=1.21 {
/*import dan200.computercraft.api.turtle.ITurtleUpgrade*/
//?}
import dan200.computercraft.api.turtle.TurtleSide
//? if >=1.21 {
/*import dan200.computercraft.api.turtle.TurtleUpgradeSerialiser*/
//?}
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import site.siredvin.turtlematic.common.configuration.TurtlematicConfig
//? if >=1.21 {
/*import site.siredvin.turtlematic.common.setup.TurtleUpgradeSerializers*/
//?}
import site.siredvin.turtlematic.computercraft.peripheral.misc.ChunkVialPeripheral
import site.siredvin.tweakium.modules.peripheral.owner.TurtlePeripheralOwner
import site.siredvin.tweakium.modules.turtle.PeripheralTurtleUpgrade

class ChunkVialTurtle(id: ResourceLocation, itemStack: ItemStack) : PeripheralTurtleUpgrade<ChunkVialPeripheral>(id, itemStack) {
    override fun buildPeripheral(turtle: ITurtleAccess, side: TurtleSide): ChunkVialPeripheral = ChunkVialPeripheral(TurtlePeripheralOwner(turtle, side))

    //? if >=1.21 {
    /*override fun getType(): TurtleUpgradeSerialiser<out ITurtleUpgrade> = TurtleUpgradeSerializers.CHUNK_VIAL.get()*/
    //?}

    override fun update(turtle: ITurtleAccess, side: TurtleSide) {
        super.update(turtle, side)
        if (TurtlematicConfig.enableChunkVial) {
            val peripheral = turtle.getPeripheral(side) as? ChunkVialPeripheral ?: return
            peripheral.updateChunkState()
        }
    }
}
