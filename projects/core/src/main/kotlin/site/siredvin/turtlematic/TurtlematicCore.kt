package site.siredvin.turtlematic
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.CreativeModeTab
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import site.siredvin.turtlematic.common.setup.Items
import site.siredvin.turtlematic.data.ModText
import site.siredvin.turtlematic.xplat.ModPlatform
import site.siredvin.turtlematic.xplat.ModRecipeIngredients
import site.siredvin.turtlematic.xplat.TurtlematicCommonHooks
import site.siredvin.tweakium.modules.platform.api.InnerComputerBasePlatform

@Suppress("UNUSED")
object TurtlematicCore {
    const val MOD_ID = "turtlematic"

    var logger: Logger = LogManager.getLogger(MOD_ID)

    fun id(text: String): ResourceLocation = ResourceLocation.tryBuild(MOD_ID, text)!!

    fun configureCreativeTab(builder: CreativeModeTab.Builder): CreativeModeTab.Builder = builder.icon { Items.AUTOMATA_CORE.get().defaultInstance }
        .title(ModText.CREATIVE_TAB.text)
        //? if <1.21 {
        .displayItems { _, output ->
            //?} else {
            /*.displayItems { params, output ->*/
            //?}
            ModPlatform.holder.items.forEach { output.accept(it.get()) }
            //? if <1.21 {
            TurtlematicCommonHooks.registerTurtlesInCreativeTab(output)
            //?} else {
            /*TurtlematicCommonHooks.registerTurtlesInCreativeTab(params.holders(), output)*/
            //?}
        }

    fun configure(platform: InnerComputerBasePlatform, ingredients: ModRecipeIngredients) {
        ModPlatform.configure(platform)
        ModRecipeIngredients.configure(ingredients)
    }
}
