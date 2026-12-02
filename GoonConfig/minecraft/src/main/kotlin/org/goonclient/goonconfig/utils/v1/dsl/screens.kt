/*
 * This file is part of OneConfig.
 * OneConfig - Next Generation Config Library for Minecraft: Java Edition
 * Copyright (C) 2021~2026 Polyfrost.
 *   <https://polyfrost.org> <https://github.com/Polyfrost/>
 *
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *   OneConfig is licensed under the terms of version 3 of the GNU Lesser
 * General Public License as published by the Free Software Foundation, AND
 * under the Additional Terms Applicable to OneConfig, as published by Polyfrost,
 * either version 1.0 of the Additional Terms, or (at your option) any later
 * version.
 *
 *   This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 *   You should have received a copy of the GNU Lesser General Public
 * License.  If not, see <https://www.gnu.org/licenses/>. You should
 * have also received a copy of the Additional Terms Applicable
 * to OneConfig, as published by Polyfrost. If not, see
 * <https://polyfrost.org/legal/oneconfig/additional-terms>
 */

package org.goonclient.goonconfig.utils.v1.dsl

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.minecraft.client.gui.screens.Screen
import org.goonclient.goonconfig.api.commands.v1.ClientCommandSource
import org.goonclient.goonconfig.api.commands.v1.CommandManager
import org.goonclient.goonconfig.api.config.v1.Config
import org.goonclient.goonconfig.api.config.v1.Tree
import org.goonclient.goonconfig.api.platform.v1.Platform
import org.goonclient.goonconfig.internal.ui.api.ConfigRegistry
import org.goonclient.goonconfig.internal.ui.api.ConfigSource
import org.goonclient.goonconfig.internal.ui.compose.impls.GoonConfigUIScreen

fun Screen.openScreen(frames: Int = 1) = Platform.screen().display(this, frames)

fun Tree.createScreen(): Screen {
    val treeId = id
    if (treeId != null) {
        ConfigRegistry.registerTree(this, ConfigSource.OC)
        return GoonConfigUIScreen(treeId, null, this)
    }
    return GoonConfigUIScreen.open()
}

fun Tree.createScreen(initialCategory: String): Screen {
    val treeId = id
    if (treeId != null) {
        ConfigRegistry.registerTree(this, ConfigSource.OC)
        return GoonConfigUIScreen(treeId, initialCategory, this)
    }
    return GoonConfigUIScreen.open()
}

fun Tree.openUI() = Platform.screen().display(createScreen())

fun Tree.openUI(initialCategory: String) = Platform.screen().display(createScreen(initialCategory))

fun Config.createScreen(): Screen {
    val tree = tree ?: run {
        preload()
        this.tree
    }
    return tree?.createScreen() ?: GoonConfigUIScreen.open()
}

fun Config.createScreen(initialCategory: String): Screen {
    val tree = tree ?: run {
        preload()
        this.tree
    }
    return tree?.createScreen(initialCategory) ?: GoonConfigUIScreen.open()
}

fun Config.openUI() = Platform.screen().display(createScreen())

fun Config.openUI(initialCategory: String) = Platform.screen().display(createScreen(initialCategory))

fun Config.addDefaultCommand(command: String = this.title.lowercase()): LiteralArgumentBuilder<ClientCommandSource> {
    return CommandManager.literal(command).executes {
        openUI()
        1
    }
}
