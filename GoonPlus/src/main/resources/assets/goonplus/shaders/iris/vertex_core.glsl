vec3 goonplus_vaPosition() {
    vec3 goonplus_position = vaPosition + chunkOffset;
    goonplus_position.y += goonplus_lift(goonplus_position);
    return goonplus_position - chunkOffset;
}
