package io.github.amardeeplakshkar.graveclient.client.cosmetics.access;

//? if > 1.8.9 {
import net.minecraft.client.model.geom.ModelPart;

public interface PlayerModelRootAccess {
    ModelPart graveclient$root();
}
//?} else {
/*import net.minecraft.client.render.model.ModelPart;

public interface PlayerModelRootAccess {
    ModelPart graveclient$root();

    void graveclient$resetPart(ModelPart part);

    void graveclient$copyRest(ModelPart part, float[] out);

    void graveclient$markPosed();

    void graveclient$resetPose();
}
*///?}
