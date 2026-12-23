package io.github.amardeeplakshkar.graveclient.mixin.client.cosmetics;

//? if > 1.8.9 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyAntics;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyHerobrine;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyHerobrineLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.render.CosmeticRenderLayer;
import io.github.amardeeplakshkar.graveclient.client.emotes.props.EmotePropLayer;
import io.github.amardeeplakshkar.graveclient.compat.EntityModelFeaturesCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.geom.ModelPart;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.render.FirstPersonHands;

//? if >= 1.21.11 {
import net.minecraft.client.model.player.PlayerModel;
//?}

//? if >= 1.21.10 {
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.render.PreviewCapeLayer;
//?}

//? if >= 1.21.4 {
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.AvatarEmoteRenderAccess;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.PlayerEmotesAccess;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.signals.PlayerSignals;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.signals.PlayerSignalsRenderAccess;
import io.github.amardeeplakshkar.graveclient.client.emotes.playback.EmoteController;
import io.github.amardeeplakshkar.graveclient.client.gui.pausescreen.PauseAvatar;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyAvatar;
import io.github.amardeeplakshkar.graveclient.compat.NotEnoughAnimationsCompat;
//?}

//? if >= 1.21.10 {
import io.github.amardeeplakshkar.graveclient.client.gui.preview.PlayerPreviewRenderer;
//?}

//? if < 1.21.11 {
/*import net.minecraft.client.model.PlayerModel;
*///?}

//? if < 1.21.10 {
/*import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
*///?}

//? if = 1.21.1 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import io.github.amardeeplakshkar.graveclient.client.emotes.duo.MarkerGhost;
import io.github.amardeeplakshkar.graveclient.client.gui.pausescreen.PauseAvatar;
*///?}

//? if >= 1.21.10 {
@Mixin(AvatarRenderer.class)
//?} else {
/*@Mixin(PlayerRenderer.class)
*///?}
public class MixinAvatarRenderer {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void graveclient$addEffectLayer(EntityRendererProvider.Context context, boolean slimSteve, CallbackInfo ci) {
        EntityModelFeaturesCompat.register();
        LivingEntityRendererInvoker invoker = (LivingEntityRendererInvoker) this;

        //? if >= 1.21.10 {
        @SuppressWarnings("unchecked")
        RenderLayerParent<AvatarRenderState, PlayerModel> parent =
            (RenderLayerParent<AvatarRenderState, PlayerModel>) this;
        //?} else {
        /*@SuppressWarnings("unchecked")
        RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent =
            (RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>) this;
        *///?}

        invoker.graveclient$invokeAddLayer(new EmotePropLayer(parent));
        //? if >= 1.21.10 {
        invoker.graveclient$invokeAddLayer(new CosmeticRenderLayer(parent, context.getEquipmentAssets()));
        //?} else
        /*invoker.graveclient$invokeAddLayer(new CosmeticRenderLayer(parent));*/
        invoker.graveclient$invokeAddLayer(new LobbyHerobrineLayer(parent));

        //? if >= 1.21.10 {
        if (FabricLoader.getInstance().isModLoaded("waveycapes")) {
            invoker.graveclient$layers().add(
                new PreviewCapeLayer(parent, context.getModelSet(), context.getEquipmentAssets()));
        }
        //?}
    }
//?}

    //? if >= 1.21.4 {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
        at = @At("RETURN")
    )
    private void graveclient$bindEmoteState(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        PauseAvatar.apply(entity, state);
        if (entity instanceof LobbyAvatar || PlayerPreviewRenderer.isPreviewEntity(entity)) {
            NotEnoughAnimationsCompat.detach(state);
        }
        if (!(state instanceof AvatarEmoteRenderAccess renderAccess)) {
            return;
        }

        EmoteController controller = entity instanceof PlayerEmotesAccess playerAccess
            ? playerAccess.graveclient$emoteController()
            : null;

        if (controller != null) {
            renderAccess.graveclient$bindEmoteController(controller);
        }
    }

    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
        at = @At("RETURN")
    )
    private void graveclient$extractSignals(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        if (state instanceof PlayerSignalsRenderAccess signalsAccess) {
            PlayerSignals.extract(entity, signalsAccess, partialTicks);
        }
    }
    //?}

    //? if >= 1.21.10 {
    @Inject(
        method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
        at = @At("HEAD")
    )
    private void graveclient$leanHerobrine(AvatarRenderState state, PoseStack poseStack, float bodyRot, float scale, CallbackInfo ci) {
        LobbyHerobrine.lean(state.id, poseStack);
        LobbyAntics.spin(state.id, poseStack);
    }
    //?} elif > 1.8.9 {
    /*@Inject(
        method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
        at = @At("HEAD")
    )
    private void graveclient$leanHerobrine(AbstractClientPlayer player, PoseStack poseStack, float bob, float bodyRot, float partialTick, float scale, CallbackInfo ci) {
        LobbyHerobrine.lean(player.getId(), poseStack);
        LobbyAntics.spin(player.getId(), poseStack);
    }

    @Inject(
        method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void graveclient$hidePauseAvatarName(AbstractClientPlayer player, Component name, PoseStack poseStack, MultiBufferSource buffers, int light, float partialTick, CallbackInfo ci) {
        if (PauseAvatar.hidesName(player) || MarkerGhost.isGhost(player)) ci.cancel();
    }
    *///?}

    //? if >= 1.21.10 {
    //~ if >= 26.4 'renderHand' -> 'submitHand'
    @Inject(method = "submitHand", at = @At("RETURN"))
    private void graveclient$drawHandCosmetics(
        CallbackInfo ci,
        @Local(argsOnly = true) PoseStack poseStack,
        @Local(argsOnly = true) SubmitNodeCollector collector,
        @Local(argsOnly = true) int light,
        @Local(argsOnly = true) ModelPart arm
    ) {
        PlayerModel model = ((AvatarRenderer<?>) (Object) this).getModel();
        FirstPersonHands.submit(poseStack, collector, light, arm, arm == model.rightArm);
    }
    //?} elif > 1.8.9 {
    /*@Inject(method = "renderHand", at = @At("RETURN"))
    private void graveclient$drawHandCosmetics(
        CallbackInfo ci,
        @Local(argsOnly = true) PoseStack poseStack,
        @Local(argsOnly = true) MultiBufferSource buffers,
        @Local(argsOnly = true) int light,
        @Local(argsOnly = true, ordinal = 0) ModelPart arm
    ) {
        PlayerModel<AbstractClientPlayer> model = ((PlayerRenderer) (Object) this).getModel();
        FirstPersonHands.render(poseStack, buffers, light, arm, arm == model.rightArm);
    }
    *///?}
//? if > 1.8.9
}

//? if = 1.8.9 {
/*import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.PlayerRenderer;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyAntics;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyHerobrine;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.render.CosmeticRenderLayer;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.render.FirstPersonHands;
import io.github.amardeeplakshkar.graveclient.client.emotes.playback.EmotePoser;
import io.github.amardeeplakshkar.graveclient.client.emotes.props.EmotePropLayer;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyHerobrineLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public class MixinAvatarRenderer {
    @Inject(method = "<init>(Lnet/minecraft/client/render/entity/EntityRenderDispatcher;Z)V", at = @At("RETURN"))
    private void graveclient$addCosmeticLayer(EntityRenderDispatcher dispatcher, boolean thinArms, CallbackInfo ci) {
        LivingEntityRendererInvoker invoker = (LivingEntityRendererInvoker) this;
        invoker.graveclient$invokeAddLayer(new EmotePropLayer((PlayerRenderer) (Object) this));
        invoker.graveclient$invokeAddLayer(new CosmeticRenderLayer((PlayerRenderer) (Object) this));
        invoker.graveclient$invokeAddLayer(new LobbyHerobrineLayer((PlayerRenderer) (Object) this));
    }

    @Inject(method = {"renderRightArm", "renderLeftArm"}, at = @At("HEAD"))
    private void graveclient$enterFirstPersonHand(CallbackInfo ci) {
        EmotePoser.firstPersonHand = true;
    }

    @Inject(method = {"renderRightArm", "renderLeftArm"}, at = @At("RETURN"))
    private void graveclient$exitFirstPersonHand(CallbackInfo ci) {
        EmotePoser.firstPersonHand = false;
    }

    @Inject(method = "renderRightArm", at = @At("RETURN"))
    private void graveclient$drawRightHandCosmetics(ClientPlayerEntity player, CallbackInfo ci) {
        FirstPersonHands.render(player, ((PlayerRenderer) (Object) this).getModel().rightArm, true);
    }

    @Inject(method = "renderLeftArm", at = @At("RETURN"))
    private void graveclient$drawLeftHandCosmetics(ClientPlayerEntity player, CallbackInfo ci) {
        FirstPersonHands.render(player, ((PlayerRenderer) (Object) this).getModel().leftArm, false);
    }

    @Inject(method = "applyRotation(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;FFF)V", at = @At("HEAD"))
    private void graveclient$leanHerobrine(ClientPlayerEntity player, float bob, float bodyYaw, float tickDelta, CallbackInfo ci) {
        LobbyHerobrine.lean(player.getNetworkId());
        LobbyAntics.spin(player.getNetworkId());
    }
}
*///?}
