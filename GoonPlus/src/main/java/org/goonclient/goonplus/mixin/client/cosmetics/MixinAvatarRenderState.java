package org.goonclient.goonplus.mixin.client.cosmetics;

//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?}

//? if >= 1.21.4 {
import org.goonclient.goonplus.client.bedrock.playback.BoneTransform;
import org.goonclient.goonplus.client.cosmetics.access.AvatarEmoteRenderAccess;
import org.goonclient.goonplus.client.emotes.playback.EmoteController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import java.util.Collections;
import java.util.Map;
//?}

//? if >= 1.21.4 && < 1.21.10 {
/*import net.minecraft.client.renderer.entity.state.PlayerRenderState;
*///?}

//? if >= 1.21.10 {
@Mixin(AvatarRenderState.class)
//?} elif >= 1.21.4 {
/*@Mixin(PlayerRenderState.class)
*///?}
public class MixinAvatarRenderState
    //? if >= 1.21.4
    implements AvatarEmoteRenderAccess
{
    //? if >= 1.21.4 {
    @Unique
    private EmoteController goonplus$boundEmoteController;

    @Unique
    private Map<String, BoneTransform> goonplus$lastEmoteSample;

    @Override
    public EmoteController goonplus$boundEmoteController() {
        EmoteController controller = goonplus$boundEmoteController;
        if (controller == null) {
            controller = new EmoteController();
            goonplus$boundEmoteController = controller;
        }
        return controller;
    }

    @Override
    public void goonplus$bindEmoteController(EmoteController controller) {
        goonplus$boundEmoteController = controller;
    }

    @Override
    public Map<String, BoneTransform> goonplus$lastEmoteSample() {
        Map<String, BoneTransform> sample = goonplus$lastEmoteSample;
        return sample == null ? Collections.emptyMap() : sample;
    }

    @Override
    public void goonplus$setLastEmoteSample(Map<String, BoneTransform> sample) {
        goonplus$lastEmoteSample = sample == null ? Collections.emptyMap() : sample;
    }
    //?}
}
