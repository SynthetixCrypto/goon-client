package org.goonclient.goonconfig.internal.ui.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import kotlinx.serialization.Serializable
import org.goonclient.goonconfig.internal.ui.screens.Modules

@Serializable
data object ModulesGraph

@Serializable
data object ModulesRoute

/** The page the menu opens on and falls back to */
val HomeGraph: Any get() = ModulesGraph

fun NavGraphBuilder.modulesGraph() {
    navigation<ModulesGraph>(startDestination = ModulesRoute) {
        composable<ModulesRoute> {
            Modules()
        }
    }
}
