package org.goonclient.goonplus.client.party

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.network.eos.EosNativeSupport

object PartyVoiceSettings {
    private const val DEFAULT_VOLUME = 1f
    private const val MAX_VOLUME = 2f

    var memberVolumes by mutableStateOf(parseVolumes(GoonPlusConfig.voiceMemberVolumes))
        private set

    var memberMutes by mutableStateOf(parseMutes(GoonPlusConfig.voiceMemberMutes))
        private set

    fun inputDevice(): String = GoonPlusConfig.voiceInputDevice

    fun outputDevice(): String = GoonPlusConfig.voiceOutputDevice

    fun inputGain(): Float = GoonPlusConfig.voiceInputVolume / 100f

    fun outputGain(): Float = GoonPlusConfig.voiceOutputVolume / 100f

    fun inputVolume(): Float = GoonPlusConfig.voiceInputVolume

    fun outputVolume(): Float = GoonPlusConfig.voiceOutputVolume

    fun setInputVolume(percent: Float) {
        GoonPlusConfig.voiceInputVolume = percent
        RtcVoice.setInputGain(inputGain())
    }

    fun setOutputVolume(percent: Float) {
        GoonPlusConfig.voiceOutputVolume = percent
    }

    fun saveVolumes() = GoonPlusConfig.save()

    fun inputMode(): VoiceInputMode = GoonPlusConfig.voiceInputMode

    fun setInputMode(mode: VoiceInputMode) {
        GoonPlusConfig.voiceInputMode = mode
        GoonPlusConfig.save()
    }

    fun proximityRange(): Float = GoonPlusConfig.voiceProximityRange.coerceIn(16f, 128f)

    fun pushToTalk(): Boolean = GoonPlusConfig.voiceInputMode == VoiceInputMode.PUSH_TO_TALK

    fun activityThreshold(): Float {
        val db = -70f + GoonPlusConfig.voiceActivityThreshold.coerceIn(0f, 100f) * 0.6f
        return Math.pow(10.0, db / 20.0).toFloat()
    }

    fun voiceAvailable(): Boolean = GoonPlusConfig.voiceEnabled && EosNativeSupport.unsupportedReason == null

    fun volumeOf(player: String): Float = memberVolumes[player.lowercase()] ?: DEFAULT_VOLUME

    fun isMuted(player: String): Boolean = player.lowercase() in memberMutes

    fun setVolume(player: String, volume: Float) {
        val key = player.lowercase()
        val clamped = volume.coerceIn(0f, MAX_VOLUME)
        memberVolumes = if (clamped == DEFAULT_VOLUME) memberVolumes - key else memberVolumes + (key to clamped)
        GoonPlusConfig.voiceMemberVolumes = memberVolumes.entries.joinToString(",") { "${it.key}=${it.value}" }
        GoonPlusConfig.save()
    }

    fun toggleMute(player: String) {
        val key = player.lowercase()
        memberMutes = if (key in memberMutes) memberMutes - key else memberMutes + key
        GoonPlusConfig.voiceMemberMutes = memberMutes.joinToString(",")
        GoonPlusConfig.save()
    }

    fun setInputDevice(name: String) {
        GoonPlusConfig.voiceInputDevice = name
        GoonPlusConfig.save()
        PartyVoice.onSettingsChanged(restartAudio = true)
    }

    fun setOutputDevice(name: String) {
        GoonPlusConfig.voiceOutputDevice = name
        GoonPlusConfig.save()
        PartyVoice.onSettingsChanged(restartAudio = true)
    }

    private fun parseVolumes(raw: String): Map<String, Float> = raw.split(',').mapNotNull { entry ->
        val key = entry.substringBefore('=', "").trim().lowercase()
        val value = entry.substringAfter('=', "").toFloatOrNull()
        if (key.isEmpty() || value == null) null else key to value.coerceIn(0f, MAX_VOLUME)
    }.toMap()

    private fun parseMutes(raw: String): Set<String> = raw.split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
}
