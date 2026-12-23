package io.github.amardeeplakshkar.graveclient.mixin.client.lobby;

//? if < 1.21.4 && > 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public class MixinRenderSystem {
    @ModifyReturnValue(method = "getRendertypeSolidShader", at = @At("RETURN"))
    private static ShaderInstance graveclient$solid(ShaderInstance original) {
        return LobbyPipelines.solid(original);
    }

    @ModifyReturnValue(method = "getRendertypeCutoutMippedShader", at = @At("RETURN"))
    private static ShaderInstance graveclient$cutoutMipped(ShaderInstance original) {
        return LobbyPipelines.cutoutMipped(original);
    }

    @ModifyReturnValue(method = "getRendertypeCutoutShader", at = @At("RETURN"))
    private static ShaderInstance graveclient$cutout(ShaderInstance original) {
        return LobbyPipelines.cutout(original);
    }

    @ModifyReturnValue(method = "getRendertypeTranslucentShader", at = @At("RETURN"))
    private static ShaderInstance graveclient$translucent(ShaderInstance original) {
        return LobbyPipelines.translucent(original);
    }

    @ModifyReturnValue(method = "getRendertypeTripwireShader", at = @At("RETURN"))
    private static ShaderInstance graveclient$tripwire(ShaderInstance original) {
        return LobbyPipelines.tripwire(original);
    }

    @ModifyReturnValue(method = "getRendertypeEntityCutoutNoCullShader", at = @At("RETURN"))
    private static ShaderInstance graveclient$entity(ShaderInstance original) {
        return LobbyPipelines.entity(original);
    }

    @ModifyReturnValue(method = "getRendertypeEntitySolidShader", at = @At("RETURN"))
    private static ShaderInstance graveclient$hologramSolid(ShaderInstance original) {
        return LobbyPipelines.hologram(original);
    }

    @ModifyReturnValue(method = "getRendertypeEntityCutoutShader", at = @At("RETURN"))
    private static ShaderInstance graveclient$hologramCutout(ShaderInstance original) {
        return LobbyPipelines.hologram(original);
    }

    @ModifyReturnValue(method = "getRendertypeEntityTranslucentShader", at = @At("RETURN"))
    private static ShaderInstance graveclient$hologramTranslucent(ShaderInstance original) {
        return LobbyPipelines.hologram(original);
    }
}
*///?}
