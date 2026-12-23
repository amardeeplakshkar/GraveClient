package io.github.amardeeplakshkar.graveclient.mixin.client.nameplate.render;

//? if >= 1.21.4 {
import io.github.amardeeplakshkar.graveclient.client.nameplate.render.NameTagBinding;
import io.github.amardeeplakshkar.graveclient.client.nameplate.render.NameTagState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

@Mixin(AvatarRenderState.class)
public class MixinNameTagState implements NameTagState {
    @Unique
    private NameTagBinding graveclient$nameTagBinding;

    @Override
    public NameTagBinding graveclient$nameTag() {
        return graveclient$nameTagBinding;
    }

    @Override
    public void graveclient$setNameTag(NameTagBinding binding) {
        graveclient$nameTagBinding = binding;
    }
}
//?}
