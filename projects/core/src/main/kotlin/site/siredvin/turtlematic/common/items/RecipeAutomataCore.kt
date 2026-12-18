@file:Suppress("ktlint:standard:import-ordering") // Stonecutter selects imports before compilation.

package site.siredvin.turtlematic.common.items

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
//? if <1.21 {
import net.minecraft.world.level.Level
//?}
import site.siredvin.broccolium.modules.base.item.HiddenDescriptiveItemItem
import site.siredvin.turtlematic.api.IAutomataCoreTier
import site.siredvin.turtlematic.common.items.base.BaseAutomataCore
import site.siredvin.turtlematic.common.recipe.SoulHarvestRecipeRegistry
import site.siredvin.turtlematic.data.ModTooltip
import java.util.function.BiFunction
import java.util.function.Function
import java.util.function.Supplier

class RecipeAutomataCore(
    coreTier: IAutomataCoreTier,
    p: Properties,
    enableSup: Supplier<Boolean>,
    vararg tooltipHook: Function<HiddenDescriptiveItemItem, List<Component>>,
    //? if <1.21 {
    coreHook: BiFunction<ItemStack, Level?, List<Component>>? = null,
    //?} else {
    /*coreHook: BiFunction<ItemStack, TooltipContext, List<Component>>? = null,*/
    //?}
) : BaseAutomataCore(coreTier, p, enableSup, *tooltipHook, coreHook = coreHook) {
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
        //? if <1.21 {
        super.appendHoverText(itemStack, level, list, tooltipFlag)
        //?} else {
        /*super.appendHoverText(itemStack, context, list, tooltipFlag)*/
        //?}
        if (InputConstants.isKeyDown(Minecraft.getInstance().window.window, InputConstants.KEY_LCONTROL)) {
            val recipe = SoulHarvestRecipeRegistry.get(this)
            if (recipe == null) {
                list.add(ModTooltip.RECIPE_MISSING.text)
            } else {
                list.add(ModTooltip.SOUL_UPGRADE_FROM.format(recipe.second.description.string))
                list.add(ModTooltip.REQUIRED_SOULS.format(recipe.first.ingredients.joinToString { it.description }))
            }
        } else {
            list.add(ModTooltip.PRESS_FOR_RECIPE.text)
        }
    }
}
