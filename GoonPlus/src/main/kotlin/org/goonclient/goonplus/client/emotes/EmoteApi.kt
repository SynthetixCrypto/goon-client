package org.goonclient.goonplus.client.emotes

//? if > 1.8.9 {
import net.minecraft.client.player.AbstractClientPlayer
//?} else {
/*import net.minecraft.client.entity.living.player.ClientPlayerEntity as AbstractClientPlayer
*///?}
import org.goonclient.goonplus.client.cosmetics.CosmeticCatalog
import org.goonclient.goonplus.client.cosmetics.CosmeticService
import org.goonclient.goonplus.client.cosmetics.access.PlayerEmotesAccess

object EmoteApi {
    fun stop(player: AbstractClientPlayer) {
        (player as PlayerEmotesAccess).`goonplus$emoteController`().stop()
    }

    fun playOwnedEmote(player: AbstractClientPlayer, emoteId: Int): Boolean {
        if (emoteId !in CosmeticCatalog.ownedEmoteIds()) {
            return false
        }
        return CosmeticService.playEmote(emoteId).isSuccess
    }
}
