package io.github.amardeeplakshkar.graveclient.mixin.client.cosmetics;

//? if > 1.8.9 {
import io.github.amardeeplakshkar.graveclient.client.emotes.playback.EmoteController;
import io.github.amardeeplakshkar.graveclient.client.gui.pausescreen.PauseAvatar;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyHerobrine;
import io.github.amardeeplakshkar.graveclient.client.render.PlayerRenderContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 1.21.11 {
import net.minecraft.client.model.player.PlayerModel;
//?}

//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?}

//? if >= 1.21.4 {
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.AvatarEmoteRenderAccess;
//?}

//? if < 1.21.11 {
/*import net.minecraft.client.model.PlayerModel;
*///?}

//? if = 1.21.1 {
/*import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.PlayerEmotesAccess;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.PlayerModelRootAccess;
import org.spongepowered.asm.mixin.Unique;
*///?}

@Mixin(PlayerModel.class)
public class MixinPlayerModel
    //? if < 1.21.4
    //implements PlayerModelRootAccess
{

    //? if < 1.21.4 {
    /*@Unique
    private ModelPart graveclient$root;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void graveclient$captureRoot(ModelPart root, boolean thinArms, CallbackInfo ci) {
        graveclient$root = root;
    }

    @Override
    public ModelPart graveclient$root() {
        return graveclient$root;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void graveclient$resetRoot(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yRot, float xRot, CallbackInfo ci) {
        graveclient$root.getAllParts().forEach(ModelPart::resetPose);
    }

    @Unique
    private boolean graveclient$tilted;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
    private void graveclient$tiltHerobrine(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yRot, float xRot, CallbackInfo ci) {
        PlayerModel model = (PlayerModel) (Object) this;
        float tilt = entity == null ? 0f : LobbyHerobrine.tilt(entity.getId());
        if (tilt == 0f && !graveclient$tilted) return;
        graveclient$tilted = tilt != 0f;
        model.head.zRot = tilt;
        model.hat.zRot = tilt;
    }
    *///?}

    //? if >= 1.21.10 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void graveclient$tiltHerobrine(AvatarRenderState state, CallbackInfo ci) {
        ((PlayerModel) (Object) this).head.zRot += LobbyHerobrine.tilt(state.id);
    }
    //?}

    //? if >= 1.21.10 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void graveclient$applyEmote(AvatarRenderState state, CallbackInfo ci) {
        PauseAvatar.breathe((PlayerModel) (Object) this, state);
    //?} else {
    /*@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
    private void graveclient$applyEmote(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yRot, float xRot, CallbackInfo ci) {
        PauseAvatar.breathe((PlayerModel) (Object) this, entity);
        if (!(entity instanceof AbstractClientPlayer player) || !(player instanceof PlayerEmotesAccess playerAccess))
            return;

        EmoteController controller = playerAccess.graveclient$emoteController();
        if (!controller.isActive())
            return;

        PlayerModel model = (PlayerModel) (Object) this;
        controller.applyToModel(model, PlayerRenderContext.Companion.from(player, 0f, limbSwingAmount, ageInTicks));
        return;
    *///?}
        //? if >= 1.21.4 {
        if (!(state instanceof AvatarEmoteRenderAccess renderAccess))
            return;

        EmoteController controller = renderAccess.graveclient$boundEmoteController();
        if (!controller.isActive())
            return;

        PlayerModel model = (PlayerModel) (Object) this;
        controller.applyToModel(model, PlayerRenderContext.Companion.from(state));
        //?}
    }
}
//?} else {
/*import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.entity.Entity;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.ModelPartScaleAccess;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.PlayerModelRootAccess;
import io.github.amardeeplakshkar.graveclient.client.emotes.playback.EmotePoser;
import io.github.amardeeplakshkar.graveclient.client.gui.pausescreen.PauseAvatar;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyHerobrine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class MixinPlayerModel implements PlayerModelRootAccess {
    @Shadow public ModelPart head;
    @Shadow public ModelPart hat;
    @Shadow public ModelPart body;
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;
    @Shadow public ModelPart rightLeg;
    @Shadow public ModelPart leftLeg;

    @Unique
    private ModelPart graveclient$root;

    @Unique
    private float[] graveclient$pivots;

    @Unique
    private boolean graveclient$posed;

    @Unique
    private boolean graveclient$tilted;

    @Unique
    private ModelPart[] graveclient$parts() {
        return new ModelPart[]{head, hat, body, rightArm, leftArm, rightLeg, leftLeg};
    }

    @Override
    public ModelPart graveclient$root() {
        if (graveclient$root == null) {
            HumanoidModel model = (HumanoidModel) (Object) this;
            graveclient$root = new ModelPart(model);
            model.parts.remove(graveclient$root);
        }
        return graveclient$root;
    }

    @Override
    public void graveclient$resetPart(ModelPart part) {
        ModelPart[] parts = graveclient$parts();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i] == part) {
                part.x = graveclient$pivots[i * 3];
                part.y = graveclient$pivots[i * 3 + 1];
                part.z = graveclient$pivots[i * 3 + 2];
                part.rotationX = part.rotationY = part.rotationZ = 0f;
                ((ModelPartScaleAccess) part).graveclient$setScale(1f, 1f, 1f);
                return;
            }
        }
        if (part == graveclient$root) {
            part.x = part.y = part.z = 0f;
            part.rotationX = part.rotationY = part.rotationZ = 0f;
            ((ModelPartScaleAccess) part).graveclient$setScale(1f, 1f, 1f);
        }
    }

    @Override
    public void graveclient$copyRest(ModelPart part, float[] out) {
        ModelPart[] parts = graveclient$parts();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i] == part && graveclient$pivots != null) {
                out[0] = graveclient$pivots[i * 3];
                out[1] = graveclient$pivots[i * 3 + 1];
                out[2] = graveclient$pivots[i * 3 + 2];
                return;
            }
        }
        out[0] = out[1] = out[2] = 0f;
    }

    @Override
    public void graveclient$markPosed() {
        graveclient$posed = true;
    }

    @Inject(method = "setupAnimation", at = @At("RETURN"))
    private void graveclient$breathePauseAvatar(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        PauseAvatar.breathe((HumanoidModel) (Object) this, entity);
    }

    @Override
    public void graveclient$resetPose() {
        graveclient$capturePivots();
        graveclient$posed = false;
        for (ModelPart part : graveclient$parts()) graveclient$resetPart(part);
        graveclient$resetPart(graveclient$root());
    }

    @Unique
    private void graveclient$capturePivots() {
        if (graveclient$pivots != null) return;
        ModelPart[] parts = graveclient$parts();
        graveclient$pivots = new float[parts.length * 3];
        for (int i = 0; i < parts.length; i++) {
            graveclient$pivots[i * 3] = parts[i].x;
            graveclient$pivots[i * 3 + 1] = parts[i].y;
            graveclient$pivots[i * 3 + 2] = parts[i].z;
        }
    }

    @Inject(method = "setupAnimation", at = @At("HEAD"))
    private void graveclient$resetEmotePose(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        graveclient$capturePivots();
        if (graveclient$posed) graveclient$resetPose();
    }

    @Inject(method = "setupAnimation", at = @At("RETURN"))
    private void graveclient$tiltHerobrine(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        float tilt = entity == null ? 0f : LobbyHerobrine.tilt(entity.getNetworkId());
        if (tilt == 0f && !graveclient$tilted) return;
        graveclient$tilted = tilt != 0f;
        head.rotationZ = tilt;
        hat.rotationZ = tilt;
    }

    @Inject(method = "setupAnimation", at = @At("RETURN"))
    private void graveclient$applyEmote(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        EmotePoser.afterSetupAnimation((HumanoidModel) (Object) this, entity, walkAnimationSpeed, bob);
    }
}
*///?}
