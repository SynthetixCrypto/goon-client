package org.goonclient.overflowparticles.client.event

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import org.goonclient.goonconfig.api.event.v1.events.Event

data class AttackEntityEvent(
    val player: Player,
    val target: Entity
) : Event
