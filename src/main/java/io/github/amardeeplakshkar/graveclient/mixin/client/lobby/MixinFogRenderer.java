package io.github.amardeeplakshkar.graveclient.mixin.client.lobby;

//? if >= 1.21.4 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.fog.FogRenderer;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if < 26.1 {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.fog.FogData;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.joml.Vector4f;
*///?}

@Mixin(FogRenderer.class)
public class MixinFogRenderer {
    //~ if < 26.2 'GameRenderer;nightVisionScale' -> 'GameRenderer;getNightVisionScale'
    @ModifyExpressionValue(method = "computeFogColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;nightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F"))
    private float graveclient$noLobbyNightVision(float scale) {
        return LobbyScene.terrainActive() ? 0f : scale;
    }

    //? if < 26.1 {
    /*@Inject(method = "setupFog", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;getDevice()Lcom/mojang/blaze3d/systems/GpuDevice;"))
    private void graveclient$shapeLobbyFog(CallbackInfoReturnable<Vector4f> cir, @Local FogData fog) {
        LobbyScene.onFogBuilt(fog);
    }
    *///?}
}
//?} elif > 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import org.joml.Vector4f;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyScene;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbySky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class MixinFogRenderer {
    @Shadow
    private static float fogRed;

    @Shadow
    private static float fogGreen;

    @Shadow
    private static float fogBlue;

    @Inject(method = "setupFog(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/FogRenderer$FogMode;FZF)V", at = @At("RETURN"))
    private static void graveclient$shapeLobbyFog(Camera camera, FogRenderer.FogMode mode, float far, boolean thick, float partialTick, CallbackInfo ci) {
        LobbyScene.shapeFog(mode);
    }

    @Inject(method = "setupColor", at = @At("RETURN"))
    private static void graveclient$lobbyFogColor(CallbackInfo ci) {
        if (!LobbyScene.terrainActive()) return;
        Vector4f tinted = LobbySky.fogColor(new Vector4f(fogRed, fogGreen, fogBlue, 1f));
        fogRed = tinted.x;
        fogGreen = tinted.y;
        fogBlue = tinted.z;
        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0f);
    }

    @ModifyExpressionValue(method = "setupColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F"))
    private static float graveclient$noLobbyNightVision(float scale) {
        return LobbyScene.terrainActive() ? 0f : scale;
    }
}
*///?}
