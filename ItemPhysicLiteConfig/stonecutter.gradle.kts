plugins {
    id("dev.kikugie.stonecutter")
    alias(libs.plugins.publishing)
}

stonecutter tasks {
    order("publishModrinth")
}

stonecutter active "26.3" /* [SC] DO NOT EDIT */
