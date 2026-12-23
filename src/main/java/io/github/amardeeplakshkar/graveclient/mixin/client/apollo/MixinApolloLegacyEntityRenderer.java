package io.github.amardeeplakshkar.graveclient.mixin.client.apollo;

//? if = 1.8.9 {
/*import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloEntityEffects;
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloServerRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 1.8.9: the Apollo nametag render distance for labels drawn at a set range, and coloured fire.
@Mixin(EntityRenderer.class)
public class MixinApolloLegacyEntityRenderer {
    @Unique
    private static Entity graveclient$burning;

    @ModifyVariable(method = "renderNameTag(Lnet/minecraft/entity/Entity;Ljava/lang/String;DDDI)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int graveclient$apolloNametagDistance(int distance) {
        return (int) ApolloServerRules.nametagDistance(distance);
    }

    @Inject(method = "renderOnFire", at = @At("HEAD"))
    private void graveclient$beginFire(Entity entity, double x, double y, double z, float tickDelta, CallbackInfo ci) {
        graveclient$burning = entity;
    }

    @WrapOperation(method = "renderOnFire", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;color4f(FFFF)V"))
    private void graveclient$fireColor(float red, float green, float blue, float alpha, Operation<Void> original) {
        Integer apollo = graveclient$burning == null ? null : ApolloEntityEffects.fireColor(graveclient$burning.getUuid());
        if (apollo == null) {
            original.call(red, green, blue, alpha);
        } else {
            GlStateManager.color4f((apollo >> 16 & 0xFF) / 255.0F, (apollo >> 8 & 0xFF) / 255.0F, (apollo & 0xFF) / 255.0F, alpha);
        }
    }

    @Inject(method = "renderOnFire", at = @At("RETURN"))
    private void graveclient$endFire(Entity entity, double x, double y, double z, float tickDelta, CallbackInfo ci) {
        graveclient$burning = null;
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
*///?}
