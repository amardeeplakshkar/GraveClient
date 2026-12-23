package io.github.amardeeplakshkar.graveclient.mixin.client.apollo;

//? if = 1.8.9 {
/*import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.LivingEntity;
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloEntityEffects;
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloNametags;
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloServerRules;
import io.github.amardeeplakshkar.graveclient.client.apollo.ApolloStaffMods;
import io.github.amardeeplakshkar.graveclient.server.apollo.Nametag;
import io.github.amardeeplakshkar.graveclient.server.apollo.StaffMod;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.living.player.PlayerEntity;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 1.8.9: Apollo nametags (PolyPlus draws them, the server's render distance applies), the entity module's flip and the
// glow module's outline colour, on the living-entity renderer.
@Mixin(LivingEntityRenderer.class)
public class MixinApolloLegacyLivingRenderer {
    @Shadow
    protected boolean renderMarker;

    @Unique
    private static LivingEntity graveclient$solidEntity;

    @Inject(method = "shouldRenderNameTag(Lnet/minecraft/entity/living/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void graveclient$apolloNametag(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        boolean staffDraws = entity instanceof PlayerEntity && ApolloStaffMods.isEnabled(StaffMod.Mod.NAMETAGS);
        if (staffDraws || ApolloNametags.isHidden(entity.getUuid())) cir.setReturnValue(false);
    }

    // a SHOWN override forces the tag past the scoreboard team rule, like on Lunar
    @ModifyReturnValue(method = "shouldRenderNameTag(Lnet/minecraft/entity/living/LivingEntity;)Z", at = @At("RETURN"))
    private boolean graveclient$forceApolloNametag(boolean shown, LivingEntity entity) {
        if (shown) return true;
        Nametag.Override override = ApolloNametags.INSTANCE.override(entity.getUuid());
        if (override == null || override.getVisibility() != Nametag.Visibility.SHOWN) return false;
        Minecraft mc = Minecraft.getInstance();
        return Minecraft.isDisplayGui() && mc.player != null && entity != mc.player && !entity.isInvisibleTo(mc.player);
    }

    @ModifyExpressionValue(method = "renderNameTag(Lnet/minecraft/entity/living/LivingEntity;DDD)V", at = @At(value = "CONSTANT", args = "floatValue=64.0"))
    private float graveclient$apolloNametagDistance(float distance) {
        return (float) ApolloServerRules.nametagDistance(distance);
    }

    @ModifyExpressionValue(method = "renderNameTag(Lnet/minecraft/entity/living/LivingEntity;DDD)V", at = @At(value = "CONSTANT", args = "floatValue=32.0"))
    private float graveclient$apolloSneakingNametagDistance(float distance) {
        return Math.min(distance, (float) ApolloServerRules.nametagDistance(distance));
    }

    @Inject(method = "applyRotation(Lnet/minecraft/entity/living/LivingEntity;FFF)V", at = @At("TAIL"))
    private void graveclient$apolloFlip(LivingEntity entity, float age, float bodyYaw, float tickDelta, CallbackInfo ci) {
        if (!ApolloEntityEffects.isFlipped(entity.getNetworkId(), entity.getUuid())) return;
        GlStateManager.translatef(0.0F, entity.height + 0.1F, 0.0F);
        GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
    }

    // The outline pass shows an invisible entity the server made glow, like the glowing effect on newer versions
    @ModifyExpressionValue(method = "renderModel(Lnet/minecraft/entity/living/LivingEntity;FFFFFF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/living/LivingEntity;isInvisible()Z"))
    private boolean graveclient$apolloGlowInvisible(boolean invisible, LivingEntity entity) {
        return invisible && !(renderMarker && ApolloEntityEffects.glowColor(entity.getUuid()) != null);
    }

    @Inject(method = "setupSolidState(Lnet/minecraft/entity/living/LivingEntity;)Z", at = @At("HEAD"))
    private void graveclient$apolloGlowEntity(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        graveclient$solidEntity = entity;
    }

    @WrapOperation(method = "setupSolidState(Lnet/minecraft/entity/living/LivingEntity;)Z",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;color4f(FFFF)V"))
    private void graveclient$apolloGlowColor(float red, float green, float blue, float alpha, Operation<Void> original) {
        LivingEntity entity = graveclient$solidEntity;
        graveclient$solidEntity = null;
        Integer glow = entity == null ? null : ApolloEntityEffects.glowColor(entity.getUuid());
        if (glow == null || glow == ApolloEntityEffects.TEAM_COLOR) {
            original.call(red, green, blue, alpha);
        } else {
            GlStateManager.color4f((glow >> 16 & 0xFF) / 255.0F, (glow >> 8 & 0xFF) / 255.0F, (glow & 0xFF) / 255.0F, alpha);
        }
    }
}
*///?}
