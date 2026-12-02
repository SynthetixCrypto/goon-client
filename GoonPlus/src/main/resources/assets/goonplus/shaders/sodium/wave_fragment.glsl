const float GOONPLUS_RING_GAIN = 0.6;
const float GOONPLUS_RING_WIDTH = 7.0;
const float GOONPLUS_RING_RAMP = 28.0;
const float GOONPLUS_WAVE_SPEED = 28.0;

vec4 goonplus_lobbyReveal(vec4 color) {
    if (goonplus_waveFront <= 0.0) {
        discard;
    }
    if (goonplus_waveFront < GOONPLUS_RING_WIDTH) {
        float ring = 1.0 - clamp(goonplus_waveFront / GOONPLUS_RING_WIDTH, 0.0, 1.0);
        ring *= smoothstep(GOONPLUS_RING_WIDTH, GOONPLUS_RING_WIDTH + GOONPLUS_RING_RAMP, u_GoonLobbyWave.x * GOONPLUS_WAVE_SPEED);
        vec3 tint = u_FogColor.rgb / max(max(u_FogColor.r, max(u_FogColor.g, u_FogColor.b)), 0.05);
        color.rgb += mix(tint, vec3(1.0), ring) * GOONPLUS_RING_GAIN * ring * ring;
    }
    return color;
}
