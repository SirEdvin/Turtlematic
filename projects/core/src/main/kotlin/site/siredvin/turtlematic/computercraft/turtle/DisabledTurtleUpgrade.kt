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
import site.siredvin.turtlematic.TurtlematicCore
import site.siredvin.tweakium.modules.peripheral.DisabledPeripheral
import site.siredvin.tweakium.modules.turtle.PeripheralTurtleUpgrade

//? if <1.21 {
class DisabledTurtleUpgrade(id: ResourceLocation, item: ItemStack) : PeripheralTurtleUpgrade<DisabledPeripheral>(id, item) {
//?} else {
/*class DisabledTurtleUpgrade(id: ResourceLocation, private val type: TurtleUpgradeSerialiser<out ITurtleUpgrade>, item: ItemStack) : PeripheralTurtleUpgrade<DisabledPeripheral>(id, item) {*/
//?}
    init {
        TurtlematicCore.logger.warn("Creating new disabled turtle upgrade with id $id and for item ${item.item}, something clearly wrong here")
    }
    override fun buildPeripheral(turtle: ITurtleAccess, side: TurtleSide): DisabledPeripheral = DisabledPeripheral

    //? if >=1.21 {
    /*override fun getType(): TurtleUpgradeSerialiser<out ITurtleUpgrade> = type*/
    //?}
}
