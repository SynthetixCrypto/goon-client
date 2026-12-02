package org.goonclient.goonblur.client.blur.motion

//? if =1.21.5 {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.platform.DepthTestFunction
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import com.mojang.renderpearl.api.pipeline.UniformType
import com.mojang.renderpearl.api.vertex.VertexFormat
import org.goonclient.goonblur.GoonBlurConstants
import org.goonclient.goonblur.client.GoonBlurConfig
import org.goonclient.goonblur.client.blur.phosphor.FullscreenQuad
import org.goonclient.goonblur.client.blur.phosphor.InternalTargetTracker
import org.goonclient.goonblur.client.blur.phosphor.RenderTargetTracker
import org.goonclient.goonblur.client.blur.phosphor.location
import java.util.OptionalInt

object MotionBlurReproject {
    const val MAX_BLUR = 0.15f

    private val pipeline by lazy {
        RenderPipeline.builder()
            .withLocation(location(GoonBlurConstants.ID, "unity_motion_blur_reproject_pipeline"))
            .withVertexShader(location(GoonBlurConstants.ID, "core/fullscreen_quad"))
            .withFragmentShader(location(GoonBlurConstants.ID, "post/unity_motion_blur_reproject_uniform"))
            .withVertexFormat(DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS)
            .withDepthWrite(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withColorWrite(true, true)
            .withUniform("Intensity", UniformType.FLOAT)
            .withUniform("MaxSamples", UniformType.FLOAT)
            .withUniform("Jitter", UniformType.FLOAT)
            .withUniform("MaxVel", UniformType.FLOAT)
            .withUniform("InvIntensity", UniformType.FLOAT)
            .withUniform("MinLen", UniformType.FLOAT)
            .withUniform("ScreenW", UniformType.FLOAT)
            .withUniform("ScreenH", UniformType.FLOAT)
            .withSampler("DiffuseSampler")
            .withSampler("VelocitySampler")
            .build()
    }

    @JvmStatic
    fun render(renderTarget: RenderTarget) {
        val velTarget = VelocityTarget.current ?: return
        if (!WorldCamera.hasPrev) return

        if (!RenderTargetTracker.isAttachmentInSync(renderTarget)) return

        InternalTargetTracker.updateSize(renderTarget.width, renderTarget.height)
        val tempTarget = InternalTargetTracker.target ?: return

        val intensity = (GoonBlurConfig.strength / 10f) * MAX_BLUR

        val autoStorageIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS)
        val indexBuffer = autoStorageIndexBuffer.getBuffer(6)
        val vertexBuffer = FullscreenQuad.vertexBuffer

        // all targets here are allocated with a color attachment
        RenderSystem.getDevice().createCommandEncoder().createRenderPass(
            tempTarget.getColorTexture()!!,
            OptionalInt.empty()
        ).use { renderPass ->
            renderPass.setPipeline(pipeline)
            renderPass.setVertexBuffer(0, vertexBuffer)
            renderPass.setIndexBuffer(indexBuffer, autoStorageIndexBuffer.type())
            renderPass.bindSampler("DiffuseSampler", renderTarget.getColorTexture()!!)
            renderPass.bindSampler("VelocitySampler", velTarget.getColorTexture()!!)
            renderPass.setUniform("Intensity", intensity)
            renderPass.setUniform("MaxSamples", GoonBlurConfig.motionBlurSamples)
            renderPass.setUniform("Jitter", 1f)
            renderPass.setUniform("MaxVel", MotionVelocityPass.maxVel)
            renderPass.setUniform("InvIntensity", 1f / maxOf(intensity, 1e-6f))
            renderPass.setUniform("MinLen", MotionVelocityPass.maxVel * (4f / 255f))
            renderPass.setUniform("ScreenW", renderTarget.width.toFloat())
            renderPass.setUniform("ScreenH", renderTarget.height.toFloat())
            renderPass.drawIndexed(0, 6)
        }

        RenderTargetTracker.blit(tempTarget, renderTarget)
    }
}
*///?}
