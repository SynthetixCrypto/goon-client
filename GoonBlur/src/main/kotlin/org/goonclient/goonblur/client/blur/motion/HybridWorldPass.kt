package org.goonclient.goonblur.client.blur.motion

//? if >1.21.5 {
import com.mojang.blaze3d.pipeline.RenderTarget
import org.goonclient.goonblur.client.blur.phosphor.RenderTargetTracker
import org.goonclient.goonblur.client.blur.phosphor.WorldSnapshotTracker

object HybridWorldPass {
    @JvmStatic
    fun run(mainTarget: RenderTarget) {
        val snapshot = WorldSnapshotTracker.ensure(mainTarget) ?: return

        if (WorldCamera.velocitySettled) {
            WorldSnapshotTracker.markCaptured(RenderTargetTracker.blit(mainTarget, snapshot))
            return
        }

        MotionVelocityPass.run(mainTarget)
        if (MotionBlurReproject.render(mainTarget, snapshot)) {
            WorldSnapshotTracker.markCaptured(true)
        } else {
            WorldSnapshotTracker.markCaptured(RenderTargetTracker.blit(mainTarget, snapshot))
        }
    }
}
//?}
