package site.siredvin.turtlematic.data

import site.siredvin.broccolium.modules.data.api.GeneratorSink
import site.siredvin.turtlematic.TurtlematicCore

object ModDataProviders {
    fun add(generator: GeneratorSink) {
        //? if <1.21 {
        generator.add {
            ModRecipeProvider(it)
        }
        generator.add {
            ModTurtleUpgradeDataProvider(it)
        }
        //?} else {
        /*generator.add(::ModRecipeProvider)
        generator.addRegistryPatch(TurtlematicCore.MOD_ID, ModTurtleUpgradeDataProvider::makeUpgradeRegistry)*/
        //?}
        val blockTags = generator.blockTags(TurtlematicCore.MOD_ID, ModTagsProvider::blockTags)
        generator.itemTags(TurtlematicCore.MOD_ID, ModTagsProvider::itemTags, blockTags)
        generator.entityTags(TurtlematicCore.MOD_ID, ModTagsProvider::entityTypeTags)
        generator.models({}, ModItemModelProvider::addModels)
        generator.add(::ModEnLanguageProvider)
    }
}
