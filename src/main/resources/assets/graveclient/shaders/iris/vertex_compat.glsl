vec4 graveclient_vertex() {
    vec4 graveclient_position = gl_Vertex;
    graveclient_position.y += graveclient_lift(graveclient_position.xyz);
    return graveclient_position;
}
