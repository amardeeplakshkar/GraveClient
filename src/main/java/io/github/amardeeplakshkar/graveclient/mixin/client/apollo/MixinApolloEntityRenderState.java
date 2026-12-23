package io.github.amardeeplakshkar.graveclient.mixin.client.apollo;

//? if >= 1.21.4 {
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloRenderStateAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.UUID;

@Mixin(EntityRenderState.class)
public class MixinApolloEntityRenderState implements ApolloRenderStateAccess {
    @Unique
    private int graveclient$apolloEntityId;

    @Unique
    private UUID graveclient$apolloUuid;

    @Override
    public int graveclient$apolloEntityId() {
        return graveclient$apolloEntityId;
    }

    @Override
    public UUID graveclient$apolloUuid() {
        return graveclient$apolloUuid;
    }

    @Override
    public void graveclient$setApolloEntity(int entityId, UUID uuid) {
        graveclient$apolloEntityId = entityId;
        graveclient$apolloUuid = uuid;
    }
}
//?}
