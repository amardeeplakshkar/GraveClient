package io.github.amardeeplakshkar.graveclient.client.apollo;

import java.util.UUID;

/** Added to entity render states (1.21.4+) so Apollo effects can tell which entity a state belongs to. */
public interface ApolloRenderStateAccess {
    int graveclient$apolloEntityId();

    UUID graveclient$apolloUuid();

    void graveclient$setApolloEntity(int entityId, UUID uuid);
}
