package org.goonclient.glintcolorizer.command

import org.goonclient.glintcolorizer.GlintColorizer
import org.goonclient.glintcolorizer.config.GlintConfig
import org.goonclient.goonconfig.api.commands.v1.factories.annotated.Command
import org.goonclient.goonconfig.api.commands.v1.factories.annotated.Handler
import org.goonclient.goonconfig.utils.v1.dsl.openUI

@Command(
    value = [GlintColorizer.ID],
    description = "Access the " + GlintColorizer.NAME + " GUI."
)
class GlintCommand {

    @Handler
    fun main() {
        GlintConfig.openUI()
    }
}