const float GOONPLUS_WAVE_WIDTH = 10.0;
const float GOONPLUS_WAVE_DEPTH = 4.0;
const float GOONPLUS_WAVE_CREST = 0.5;

float goonplus_front(vec3 goonplus_position) {
    if (goonplus_LobbyWave == vec4(0.0)) {
        return 1.0;
    }
    float fromAim = max(dot(goonplus_position.xz, goonplus_LobbyWave.xy) - goonplus_LobbyWave.z, 0.0);
    return goonplus_LobbyWave.w - fromAim;
}

float goonplus_lift(vec3 goonplus_position) {
    if (goonplus_LobbyWave == vec4(0.0)) {
        return 0.0;
    }
    float risen = clamp(goonplus_front(goonplus_position) / GOONPLUS_WAVE_WIDTH, 0.0, 1.0);
    float eased = risen * risen * (3.0 - 2.0 * risen);
    float crest = sin(risen * 3.14159) * GOONPLUS_WAVE_CREST;
    return (eased - 1.0) * GOONPLUS_WAVE_DEPTH + crest;
}
