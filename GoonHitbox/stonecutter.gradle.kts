plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.3" /* [SC] DO NOT EDIT */

stonecutter tasks {
    order("publishModrinth")
    order("publishCurseforge")
}

stonecutter handlers {
    inherit("aw", "classtweaker")
}

stonecutter parameters {
    replacements {
        string(eval(current.version, "< 26.1")) {
            replace(
                "classTweaker v1 official",
                "classTweaker v1 named",
            )
        }
        string(eval(current.version, "= 1.8.9")) {
            replace(
                "com.mojang.blaze3d.platform.InputConstants",
                "org.goonclient.goonconfig.internal.legacy.InputConstants",
            )
            replace(
                "net.minecraft.client.gui.screens.Screen",
                "net.minecraft.client.gui.screen.Screen",
            )
            replace(
                "import com.mojang.blaze3d.vertex.VertexConsumer",
                "import com.mojang.blaze3d.vertex.BufferBuilder as VertexConsumer",
            )
            replace(
                "net.minecraft.util.Mth",
                "org.goonclient.goonhitbox.legacy.Mth",
            )
            replace(
                "net.minecraft.world.entity.projectile.Fireball",
                "org.goonclient.goonhitbox.legacy.Fireball",
            )
        }
    }
}
