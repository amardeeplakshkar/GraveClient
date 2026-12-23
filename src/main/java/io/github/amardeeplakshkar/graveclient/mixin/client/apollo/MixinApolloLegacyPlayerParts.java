package io.github.amardeeplakshkar.graveclient.mixin.client.apollo;

//? if = 1.8.9 {
/*import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.PlayerModel;
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloEntityEffects;
import io.github.amardeeplakshkar.graveclient.server.apollo.Limb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

// 1.8.9: the Apollo limb module's body-part hiding. The player renderer sets every part visible (skin options aside)
// before each player is drawn, so parts hidden here come back for the next player.
@Mixin(PlayerRenderer.class)
public class MixinApolloLegacyPlayerParts {
    @Inject(method = "setModelStatus", at = @At("TAIL"))
    private void graveclient$apolloHideParts(ClientPlayerEntity player, CallbackInfo ci) {
        UUID uuid = player.getUuid();
        if (!ApolloEntityEffects.hasHiddenBodyParts(uuid)) return;
        PlayerModel model = ((PlayerRenderer) (Object) this).getModel();
        graveclient$hide(uuid, Limb.Body.HEAD, model.head, model.hat);
        graveclient$hide(uuid, Limb.Body.TORSO, model.body, model.jacket);
        graveclient$hide(uuid, Limb.Body.LEFT_ARM, model.leftArm, model.leftSleeve);
        graveclient$hide(uuid, Limb.Body.RIGHT_ARM, model.rightArm, model.rightSleeve);
        graveclient$hide(uuid, Limb.Body.LEFT_LEG, model.leftLeg, model.leftPants);
        graveclient$hide(uuid, Limb.Body.RIGHT_LEG, model.rightLeg, model.rightPants);
    }

    private static void graveclient$hide(UUID uuid, Limb.Body part, ModelPart inner, ModelPart outer) {
        if (!ApolloEntityEffects.isBodyPartHidden(uuid, part)) return;
        inner.visible = false;
        outer.visible = false;
    }
}
*///?}
