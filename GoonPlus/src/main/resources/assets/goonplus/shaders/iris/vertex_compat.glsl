vec4 goonplus_vertex() {
    vec4 goonplus_position = gl_Vertex;
    goonplus_position.y += goonplus_lift(goonplus_position.xyz);
    return goonplus_position;
}
