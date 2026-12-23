package io.github.amardeeplakshkar.graveclient.client.cosmetics.access;

//? if > 1.8.9 {
import io.github.amardeeplakshkar.graveclient.client.emotes.playback.EmoteController;

public interface AvatarEmoteRenderAccess {

    EmoteController graveclient$boundEmoteController();

    void graveclient$bindEmoteController(EmoteController controller);
}
//?}
