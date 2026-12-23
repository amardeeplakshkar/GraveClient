package io.github.amardeeplakshkar.graveclient.mixin.client.cosmetics;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.ModelPartScaleAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelPart.class)
public class MixinModelPartScale implements ModelPartScaleAccess {
    @Unique
    private float graveclient$scaleX = 1f;

    @Unique
    private float graveclient$scaleY = 1f;

    @Unique
    private float graveclient$scaleZ = 1f;

    @Override
    public float graveclient$scaleX() {
        return graveclient$scaleX;
    }

    @Override
    public float graveclient$scaleY() {
        return graveclient$scaleY;
    }

    @Override
    public float graveclient$scaleZ() {
        return graveclient$scaleZ;
    }

    @Override
    public void graveclient$setScale(float x, float y, float z) {
        graveclient$scaleX = x;
        graveclient$scaleY = y;
        graveclient$scaleZ = z;
    }

    @Unique
    private boolean graveclient$scaled() {
        return graveclient$scaleX != 1f || graveclient$scaleY != 1f || graveclient$scaleZ != 1f;
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;callList(I)V"))
    private void graveclient$scaleBoxes(int list, Operation<Void> original) {
        if (!graveclient$scaled()) {
            original.call(list);
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.scalef(graveclient$scaleX, graveclient$scaleY, graveclient$scaleZ);
        original.call(list);
        GlStateManager.popMatrix();
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/model/ModelPart;render(F)V"))
    private void graveclient$scaleChildren(ModelPart child, float scale, Operation<Void> original) {
        if (!graveclient$scaled()) {
            original.call(child, scale);
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.scalef(graveclient$scaleX, graveclient$scaleY, graveclient$scaleZ);
        original.call(child, scale);
        GlStateManager.popMatrix();
    }

    @Inject(method = "transform", at = @At("TAIL"))
    private void graveclient$scaleTransform(float scale, CallbackInfo ci) {
        if (graveclient$scaled()) GlStateManager.scalef(graveclient$scaleX, graveclient$scaleY, graveclient$scaleZ);
    }
}
*///?}
