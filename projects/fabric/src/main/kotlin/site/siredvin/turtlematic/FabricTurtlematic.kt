@file:Suppress("ktlint:standard:import-ordering") // Stonecutter selects imports before compilation.

package site.siredvin.turtlematic

//? if <1.21 {
import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry
//?} else {
/*import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry*/
//?}
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
//? if <1.21 {
import net.minecraftforge.fml.config.ModConfig
//?} else {
/*import net.neoforged.fml.config.ModConfig*/
//?}
import site.siredvin.broccolium.FabricBroccolium
import site.siredvin.turtlematic.common.configuration.ConfigHolder
import site.siredvin.turtlematic.fabric.FabricModInnerPlatform
import site.siredvin.turtlematic.fabric.FabricModRecipeIngredients
import site.siredvin.turtlematic.xplat.TurtlematicCommonHooks
import site.siredvin.tweakium.modules.FabricTweakium

@Suppress("UNUSED")
object FabricTurtlematic : ModInitializer {

    override fun onInitialize() {
        // Register configuration
        FabricBroccolium.sayHi()
        FabricTweakium.sayHi()
        TurtlematicCore.configure(FabricModInnerPlatform, FabricModRecipeIngredients)
        // Register items and blocks
        TurtlematicCommonHooks.onRegister()
        TurtlematicCommonHooks.commonSetup()
        // Load all integrations
        // Pretty important to setup configuration after integration loading!
        //? if <1.21 {
        ForgeConfigRegistry.INSTANCE.register(TurtlematicCore.MOD_ID, ModConfig.Type.COMMON, ConfigHolder.commonConfigSpec)
        //?} else {
        /*NeoForgeConfigRegistry.INSTANCE.register(TurtlematicCore.MOD_ID, ModConfig.Type.COMMON, ConfigHolder.commonConfigSpec)*/
        //?}
        registerHooks()
    }

    fun registerHooks() {
        // Chunk loader (mostly) hooks
        ServerLifecycleEvents.SERVER_STARTED.register(
            ServerLifecycleEvents.ServerStarted {
                TurtlematicCommonHooks.onServerStarted(it)
            },
        )
        ServerLifecycleEvents.SERVER_STOPPING.register(
            ServerLifecycleEvents.ServerStopping {
                TurtlematicCommonHooks.onServerStopping(it)
            },
        )
        ServerTickEvents.END_SERVER_TICK.register(
            ServerTickEvents.EndTick {
                TurtlematicCommonHooks.onEndOfServerTick(it)
            },
        )
    }
}
