package io.github.amardeeplakshkar.graveclient.mixin.client.apollo;

//? if > 1.8.9 {
import net.minecraft.client.model.geom.ModelPart;
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloEntityEffects;
import io.github.amardeeplakshkar.graveclient.server.apollo.Limb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

//? if >= 1.21.11 {
import net.minecraft.client.model.player.PlayerModel;
//?} else {
/*import net.minecraft.client.model.PlayerModel;*/
//?}

//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?} elif >= 1.21.4 {
/*import net.minecraft.client.renderer.entity.state.PlayerRenderState;
*///?} else {
/*import net.minecraft.world.entity.LivingEntity;
*///?}

//? if >= 1.21.4
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloRenderStateAccess;

/**
 * Apollo limb module: hides the body parts the server picked. Vanilla sets every part's
 * visibility again for each player except the head's, so a head hidden here is shown again for the next player.
 */
@Mixin(PlayerModel.class)
public class MixinApolloPlayerModel {
    @Unique
    private boolean graveclient$apolloHidHead;

    //? if >= 1.21.10 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void graveclient$apolloHideParts(AvatarRenderState state, CallbackInfo ci) {
        graveclient$apply(((ApolloRenderStateAccess) state).graveclient$apolloUuid());
    }
    //?} elif >= 1.21.4 {
    /*@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;)V", at = @At("RETURN"))
    private void graveclient$apolloHideParts(PlayerRenderState state, CallbackInfo ci) {
        graveclient$apply(((ApolloRenderStateAccess) state).graveclient$apolloUuid());
    }
    *///?} else {
    /*@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
    private void graveclient$apolloHideParts(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yRot, float xRot, CallbackInfo ci) {
        graveclient$apply(entity.getUUID());
    }
    *///?}

    @Unique
    private void graveclient$apply(UUID uuid) {
        PlayerModel model = (PlayerModel) (Object) this;
        if (graveclient$apolloHidHead) {
            model.head.visible = true;
            graveclient$apolloHidHead = false;
        }
        if (!ApolloEntityEffects.hasHiddenBodyParts(uuid)) return;
        graveclient$part(uuid, Limb.Body.HEAD, model.head, model.hat);
        graveclient$part(uuid, Limb.Body.TORSO, model.body, model.jacket);
        graveclient$part(uuid, Limb.Body.LEFT_ARM, model.leftArm, model.leftSleeve);
        graveclient$part(uuid, Limb.Body.RIGHT_ARM, model.rightArm, model.rightSleeve);
        graveclient$part(uuid, Limb.Body.LEFT_LEG, model.leftLeg, model.leftPants);
        graveclient$part(uuid, Limb.Body.RIGHT_LEG, model.rightLeg, model.rightPants);
        graveclient$apolloHidHead = !model.head.visible;
    }

    @Unique
    private void graveclient$part(UUID uuid, Limb.Body part, ModelPart base, ModelPart overlay) {
        if (!ApolloEntityEffects.isBodyPartHidden(uuid, part)) return;
        base.visible = false;
        overlay.visible = false;
    }
}
//?}
