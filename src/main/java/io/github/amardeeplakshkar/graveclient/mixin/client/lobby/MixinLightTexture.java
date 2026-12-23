package io.github.amardeeplakshkar.graveclient.mixin.client.lobby;

//? if < 26.1 && > 1.8.9 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.util.Mth;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//? if < 1.21.11 {
/^import com.llamalad7.mixinextras.sugar.Local;
import org.joml.Vector3f;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbySky;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;
^///?}

@Mixin(LightTexture.class)
public class MixinLightTexture {
    //? if < 1.21.11 {
    /^@ModifyVariable(method = "updateLightTexture", at = @At("STORE"), ordinal = 2)
    private float graveclient$lobbySkyFactor(float factor) {
        return LobbyScene.terrainActive() ? LobbySky.skyLightFactor(factor) : factor;
    }

    @ModifyExpressionValue(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lorg/joml/Vector3f;lerp(Lorg/joml/Vector3fc;F)Lorg/joml/Vector3f;", ordinal = 0, remap = false))
    private Vector3f graveclient$lobbySkyLight(Vector3f color) {
        return LobbyScene.terrainActive() ? new Vector3f(LobbySky.skyLightColor(color)) : color;
    }

    @ModifyExpressionValue(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LightTexture;notGamma(F)F", ordinal = 0))
    private float graveclient$notGammaRed(float original, @Local(ordinal = 1) Vector3f color) {
        return LobbyScene.terrainActive() ? LobbySky.notGamma(color.x, color) : original;
    }

    @ModifyExpressionValue(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LightTexture;notGamma(F)F", ordinal = 1))
    private float graveclient$notGammaGreen(float original, @Local(ordinal = 1) Vector3f color) {
        return LobbyScene.terrainActive() ? LobbySky.notGamma(color.y, color) : original;
    }

    @ModifyExpressionValue(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LightTexture;notGamma(F)F", ordinal = 2))
    private float graveclient$notGammaBlue(float original, @Local(ordinal = 1) Vector3f color) {
        return LobbyScene.terrainActive() ? LobbySky.notGamma(color.z, color) : original;
    }

    @ModifyArg(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lorg/joml/Vector3f;lerp(Lorg/joml/Vector3fc;F)Lorg/joml/Vector3f;", remap = false), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;gamma()Lnet/minecraft/client/OptionInstance;")))
    ^///?} else {
    /^@ModifyArg(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 6))
    ^///?}
    private float graveclient$lobbyBrightness(float brightness) {
        return LobbyScene.terrainActive() ? Mth.clamp(Minecraft.getInstance().options.gamma().get().floatValue(), 0f, 1f) : brightness;
    }

    @ModifyExpressionValue(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F"))
    private float graveclient$noLobbyNightVision(float scale) {
        return LobbyScene.terrainActive() ? 0f : scale;
    }
}
*///?}
