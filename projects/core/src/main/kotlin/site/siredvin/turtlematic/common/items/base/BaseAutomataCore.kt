@file:Suppress("ktlint:standard:import-ordering") // Stonecutter selects imports before compilation.

package site.siredvin.turtlematic.common.items.base

import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
//? if <1.21 {
import net.minecraft.world.level.Level
//?}
import site.siredvin.broccolium.modules.base.item.HiddenDescriptiveItemItem
import site.siredvin.turtlematic.api.IAutomataCoreTier
import site.siredvin.turtlematic.util.commonTooltips
import site.siredvin.turtlematic.util.isDisabled
import java.util.function.BiFunction
import java.util.function.Function
import java.util.function.Supplier

open class BaseAutomataCore(
    val coreTier: IAutomataCoreTier,
    p: Properties,
    enableSup: Supplier<Boolean>,
    vararg tooltipHook: Function<HiddenDescriptiveItemItem, List<Component>>,
    //? if <1.21 {
    private val coreHook: BiFunction<ItemStack, Level?, List<Component>>? = null,
    //?} else {
    /*private val coreHook: BiFunction<ItemStack, TooltipContext, List<Component>>? = null,*/
    //?}
) : HiddenDescriptiveItemItem(p, enableSup, alwaysShow = false, isDisabled, commonTooltips, *tooltipHook) {
    //? if <1.21 {
    constructor(coreTier: IAutomataCoreTier, enableSup: Supplier<Boolean>, vararg tooltipHook: Function<HiddenDescriptiveItemItem, List<Component>>, coreHook: BiFunction<ItemStack, Level?, List<Component>>? = null) : this(
        //?} else {
        /*constructor(coreTier: IAutomataCoreTier, enableSup: Supplier<Boolean>, vararg tooltipHook: Function<HiddenDescriptiveItemItem, List<Component>>, coreHook: BiFunction<ItemStack, TooltipContext, List<Component>>? = null) : this(*/
        //?}
        coreTier,
        Properties().stacksTo(1),
        enableSup,
        *tooltipHook,
        coreHook = coreHook,
    )

    override fun appendHoverText(
        itemStack: ItemStack,
        //? if <1.21 {
        level: Level?,
        //?} else {
        /*context: TooltipContext,*/
        //?}
        list: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        if (coreHook != null) {
            //? if <1.21 {
            list.addAll(coreHook.apply(itemStack, level))
            //?} else {
            /*list.addAll(coreHook.apply(itemStack, context))*/
            //?}
        }
        //? if <1.21 {
        super.appendHoverText(itemStack, level, list, tooltipFlag)
        //?} else {
        /*super.appendHoverText(itemStack, context, list, tooltipFlag)*/
        //?}
    }
}
