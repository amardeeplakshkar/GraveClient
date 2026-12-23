vec3 graveclient_vaPosition() {
    vec3 graveclient_position = vaPosition + chunkOffset;
    graveclient_position.y += graveclient_lift(graveclient_position);
    return graveclient_position - chunkOffset;
}
