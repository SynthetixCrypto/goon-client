package org.goonclient.autotext.client

import org.goonclient.autotext.core.MacroDefinition

internal data class RuntimeSnapshot(
    val revision: Long,
    val macros: List<MacroDefinition>,
)
