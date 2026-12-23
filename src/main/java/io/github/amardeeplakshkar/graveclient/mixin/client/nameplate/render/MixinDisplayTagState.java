package io.github.amardeeplakshkar.graveclient.mixin.client.nameplate.render;

//? if >= 1.21.4 {
import net.minecraft.client.renderer.entity.state.TextDisplayEntityRenderState;
import io.github.amardeeplakshkar.graveclient.client.nameplate.render.DisplayTagBinding;
import io.github.amardeeplakshkar.graveclient.client.nameplate.render.DisplayTagState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(TextDisplayEntityRenderState.class)
public class MixinDisplayTagState implements DisplayTagState {
    @Unique
    private DisplayTagBinding graveclient$displayTagBinding;

    @Override
    public DisplayTagBinding graveclient$displayTag() {
        return graveclient$displayTagBinding;
    }

    @Override
    public void graveclient$setDisplayTag(DisplayTagBinding binding) {
        graveclient$displayTagBinding = binding;
    }
}
//?}
