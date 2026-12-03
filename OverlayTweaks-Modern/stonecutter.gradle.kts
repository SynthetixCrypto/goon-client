plugins {
    id("dev.kikugie.stonecutter")
    alias(libs.plugins.publishing)
}

stonecutter tasks {
    order("publishModrinth")
}

stonecutter active "26.3" /* [SC] DO NOT EDIT */

stonecutter parameters {
    replacements {
        string(current.parsed <= "26.2") {
            replace("renderer.FirstPersonHandsAndItemsRenderer;", "renderer.ItemInHandRenderer;")
            replace("FirstPersonHandsAndItemsRenderer.class", "ItemInHandRenderer.class")
            replace(".renderpearl.api.pipeline.", ".blaze3d.pipeline.")
            replace("/renderpearl/api/pipeline/", "/blaze3d/pipeline/")
        }
        string(current.parsed <= "26.1") {
            replace("client.gui.Hud;", "client.gui.Gui;")
            replace("client/gui/Hud;", "client/gui/Gui;")
            replace("Hud.class", "Gui.class")
            replace("submitWater", "renderWater")
            replace("submitFire", "renderFire")
            replace("submitArmWithItem", "renderArmWithItem")
            replace("gui/GuiRenderState;isHudHidden", "OptionsRenderState;hideGui")
        }
    }
}
