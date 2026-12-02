package org.goonclient.waveycapes

import org.goonclient.waveycapes.sim.CapeSimulation
import org.goonclient.waveycapes.sim.DungeonsSimulation
import org.goonclient.waveycapes.sim.StickSimulation
import org.goonclient.waveycapes.sim.StickSimulation3d

enum class CapeMovement {
    VANILLA,
    BASIC_SIMULATION,
    BASIC_SIMULATION_3D,
    DUNGEONS;

    fun createSimulation(): CapeSimulation? = when (this) {
        VANILLA -> null
        BASIC_SIMULATION -> StickSimulation()
        BASIC_SIMULATION_3D -> StickSimulation3d()
        DUNGEONS -> DungeonsSimulation()
    }
}
