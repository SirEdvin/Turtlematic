@file:Suppress("ktlint:standard:import-ordering") // Stonecutter selects imports before compilation.

package site.siredvin.turtlematic.fabric

import dan200.computercraft.shared.ModRegistry
//? if <1.21 {
import net.fabricmc.fabric.api.tag.convention.v1.ConventionalItemTags
//?} else {
/*import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags*/
//?}
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import site.siredvin.turtlematic.xplat.ModRecipeIngredients

object FabricModRecipeIngredients : ModRecipeIngredients {

    override val peripheraliumUpgrade: Ingredient
        get() = Ingredient.of(site.siredvin.peripheralium.Items.PERIPHERALIUM_UPGRADE_TEMPLATE.get())
    override val soulLantern: Ingredient
        get() = Ingredient.of(Items.SOUL_LANTERN)
    override val emerald: Ingredient
        //? if <1.21 {
        get() = Ingredient.of(ConventionalItemTags.EMERALDS)

    //?} else {
    /*get() = Ingredient.of(ConventionalItemTags.EMERALD_GEMS)*/
    //?}
    override val redstoneDust: Ingredient
        get() = Ingredient.of(ConventionalItemTags.REDSTONE_DUSTS)
    override val diamond: Ingredient
        //? if <1.21 {
        get() = Ingredient.of(ConventionalItemTags.DIAMONDS)

    //?} else {
    /*get() = Ingredient.of(ConventionalItemTags.DIAMOND_GEMS)*/
    //?}
    override val stick: Ingredient
        get() = Ingredient.of(Items.STICK)
    override val ironIngot: Ingredient
        get() = Ingredient.of(ConventionalItemTags.IRON_INGOTS)
    override val goldIngot: Ingredient
        get() = Ingredient.of(ConventionalItemTags.GOLD_INGOTS)
    override val netheriteIngot: Ingredient
        get() = Ingredient.of(ConventionalItemTags.NETHERITE_INGOTS)
    override val netherStar: Ingredient
        get() = Ingredient.of(Items.NETHER_STAR)
    override val computerSpeaker: Ingredient
        get() = Ingredient.of(ModRegistry.Items.SPEAKER.get())
}
