package org.goonclient.goonconfig.internal.ui.navigation

import androidx.navigation.NavGraphBuilder
import org.goonclient.goonconfig.internal.ui.navigation.graph.changeLogGraph
import org.goonclient.goonconfig.internal.ui.navigation.graph.creditsGraph
import org.goonclient.goonconfig.internal.ui.navigation.graph.hotwireGraph
import org.goonclient.goonconfig.internal.ui.navigation.graph.keybindsGraph
import org.goonclient.goonconfig.internal.ui.navigation.graph.modsGraph
import org.goonclient.goonconfig.internal.ui.navigation.graph.modulesGraph
import org.goonclient.goonconfig.internal.ui.navigation.graph.preferencesGraph
import org.goonclient.goonconfig.internal.ui.navigation.graph.profilesGraph
import org.goonclient.goonconfig.internal.ui.navigation.graph.themesGraph

fun NavGraphBuilder.navigation() {
    modulesGraph()
    modsGraph()
    profilesGraph()
    keybindsGraph()
    themesGraph()
    preferencesGraph()
    changeLogGraph()
    creditsGraph()
    hotwireGraph()
    pageDestinations()
}