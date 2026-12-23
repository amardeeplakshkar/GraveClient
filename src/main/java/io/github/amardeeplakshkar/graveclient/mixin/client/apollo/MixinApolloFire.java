package io.github.amardeeplakshkar.graveclient.mixin.client.apollo;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.sugar.Local;
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloEntityEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 1.21.10 {
import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
//?} else {
/*import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
*///?}

//? if >= 1.21.4 {
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloRenderStateAccess;
//?} else {
/*import net.minecraft.world.entity.Entity;
*///?}

/**
 * Apollo coloured fire: while the flames of an entity the server recoloured are drawn, every fire vertex takes that
 * colour instead of white.
 */
//? if >= 1.21.10 {
@Mixin(FlameFeatureRenderer.class)
//?} else {
/*@Mixin(EntityRenderDispatcher.class)
*///?}
public class MixinApolloFire {
    @Unique
    private static Integer graveclient$fireColor;

    //? if >= 26.2 {
    @Inject(method = "prepare", at = @At("HEAD"))
    private void graveclient$beginFire(CallbackInfo ci, @Local(argsOnly = true) FlameFeatureRenderer.Submit submit) {
        graveclient$fireColor = ApolloEntityEffects.fireColor(((ApolloRenderStateAccess) submit.entityRenderState()).graveclient$apolloUuid());
    }

    @Inject(method = "prepare", at = @At("RETURN"))
    //?} elif >= 1.21.4 {
    /*@Inject(method = "renderFlame", at = @At("HEAD"))
    private void graveclient$beginFire(CallbackInfo ci, @Local(argsOnly = true) EntityRenderState state) {
        graveclient$fireColor = ApolloEntityEffects.fireColor(((ApolloRenderStateAccess) state).graveclient$apolloUuid());
    }

    @Inject(method = "renderFlame", at = @At("RETURN"))
    *///?} else {
    /*@Inject(method = "renderFlame", at = @At("HEAD"))
    private void graveclient$beginFire(CallbackInfo ci, @Local(argsOnly = true) Entity entity) {
        graveclient$fireColor = ApolloEntityEffects.fireColor(entity.getUUID());
    }

    @Inject(method = "renderFlame", at = @At("RETURN"))
    *///?}
    private void graveclient$endFire(CallbackInfo ci) {
        graveclient$fireColor = null;
    }

    @ModifyArg(
        method = "fireVertex",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(I)Lcom/mojang/blaze3d/vertex/VertexConsumer;")
    )
    private static int graveclient$fireVertexColor(int color) {
        Integer apollo = graveclient$fireColor;
        return apollo == null ? color : apollo | 0xFF000000;
    }
}
//?}
