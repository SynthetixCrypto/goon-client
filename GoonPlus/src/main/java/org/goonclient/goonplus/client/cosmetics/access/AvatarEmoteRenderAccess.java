package org.goonclient.goonplus.client.cosmetics.access;

//? if > 1.8.9 {
import org.goonclient.goonplus.client.bedrock.playback.BoneTransform;
import org.goonclient.goonplus.client.emotes.playback.EmoteController;
import java.util.Map;

public interface AvatarEmoteRenderAccess {

    EmoteController goonplus$boundEmoteController();

    void goonplus$bindEmoteController(EmoteController controller);

    Map<String, BoneTransform> goonplus$lastEmoteSample();

    void goonplus$setLastEmoteSample(Map<String, BoneTransform> sample);
}
//?}
