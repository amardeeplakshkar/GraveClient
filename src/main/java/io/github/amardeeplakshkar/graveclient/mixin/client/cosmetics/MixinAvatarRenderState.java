package io.github.amardeeplakshkar.graveclient.mixin.client.cosmetics;

//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?}

//? if >= 1.21.4 {
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.AvatarEmoteRenderAccess;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.signals.PlayerSignalRecord;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.signals.PlayerSignalsRenderAccess;
import io.github.amardeeplakshkar.graveclient.client.emotes.playback.EmoteController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
//?}

//? if >= 1.21.10 {
@Mixin(AvatarRenderState.class)
//?}
public class MixinAvatarRenderState
    //? if >= 1.21.4
    implements AvatarEmoteRenderAccess, PlayerSignalsRenderAccess
{
    //? if >= 1.21.4 {
    @Unique
    private EmoteController graveclient$boundEmoteController;

    @Override
    public EmoteController graveclient$boundEmoteController() {
        EmoteController controller = graveclient$boundEmoteController;
        if (controller == null) {
            controller = new EmoteController();
            graveclient$boundEmoteController = controller;
        }
        return controller;
    }

    @Override
    public void graveclient$bindEmoteController(EmoteController controller) {
        graveclient$boundEmoteController = controller;
    }

    @Unique
    private PlayerSignalRecord graveclient$signals;

    @Override
    public PlayerSignalRecord graveclient$signals() {
        return graveclient$signals;
    }

    @Override
    public void graveclient$setSignals(PlayerSignalRecord record) {
        graveclient$signals = record;
    }
    //?}
}
