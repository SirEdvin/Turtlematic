plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.20.1"

stonecutter parameters {
    replacements.string(current.parsed >= "1.21") {
        replace("net.minecraftforge.common.ForgeConfigSpec", "net.neoforged.neoforge.common.ModConfigSpec")
        replace("ForgeConfigSpec", "ModConfigSpec")
        replace("dan200.computercraft.api.turtle.TurtleUpgradeSerialiser", "dan200.computercraft.api.upgrades.UpgradeType")
        replace("TurtleUpgradeSerialiser<", "UpgradeType<")
        replace("ResourceLocation(TurtlematicCore.MOD_ID,", "ResourceLocation.fromNamespaceAndPath(TurtlematicCore.MOD_ID,")
        replace("ResourceLocation(this.namespace,", "ResourceLocation.fromNamespaceAndPath(this.namespace,")
        replace("SHOOTED_ITEM_TYPE_ID = ResourceLocation(", "SHOOTED_ITEM_TYPE_ID = ResourceLocation.fromNamespaceAndPath(")
    }
}
