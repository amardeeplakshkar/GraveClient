package io.github.amardeeplakshkar.graveclient.mixin.client.nameplate.render;

//? if > 1.8.9 {
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >= 1.21.10 {
import io.github.amardeeplakshkar.graveclient.client.cosmetics.render.CosmeticRenderer;
import io.github.amardeeplakshkar.graveclient.client.nameplate.render.NameTagCanvas;
//?} else {
/*import io.github.amardeeplakshkar.graveclient.client.nameplate.render.NameTags;
*///?}
//? if >= 26.3 {
import net.minecraft.client.renderer.DynamicGpuData;
//?} elif >= 1.21.8 {
/*import net.minecraft.client.renderer.DynamicUniforms;
*///?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
*///?}

//? if >= 26.3 {
@Mixin(DynamicGpuData.class)
//?} elif >= 1.21.8 {
/*@Mixin(DynamicUniforms.class)
*///?} else {
/*@Mixin(RenderSystem.class)
*///?}
public class MixinNameTagFrameEnd {
    //? if >= 1.21.10 {
    @Inject(method = "reset", at = @At("TAIL"))
    private void graveclient$endNameTagFrame(CallbackInfo ci) {
        NameTagCanvas.endFrame();
        CosmeticRenderer.endFrame();
    }
    //?} else {
    /*@Inject(method = "flipFrame", at = @At("TAIL"))
    private static void graveclient$endNameTagFrame(CallbackInfo ci) {
        NameTags.endFrame();
    }
    *///?}
}
//?}
