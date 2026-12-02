package org.goonclient.goonconfig.internal.ui.components

internal fun iconButtonLabel(iconName: String): String = when (iconName) {
    "left-arrow" -> translated("goonconfig.button.back", "Back")
    "right-arrow" -> translated("goonconfig.button.forward", "Forward")
    "close" -> translated("goonconfig.button.close", "Close")
    "folder" -> translated("goonconfig.button.browse", "Browse")
    "trash" -> translated("goonconfig.list.remove", "Remove")
    else -> iconName.replace('-', ' ').replaceFirstChar { it.uppercase() }
}
