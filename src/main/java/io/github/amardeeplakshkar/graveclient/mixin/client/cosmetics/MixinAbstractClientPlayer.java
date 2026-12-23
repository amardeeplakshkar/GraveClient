package io.github.amardeeplakshkar.graveclient.mixin.client.cosmetics;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.CosmeticEquipment;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.PlayerSkinCache;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.PlayerCapeAccess;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.PlayerCosmeticsAccess;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.PlayerEmotesAccess;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.capes.CapeCache;
import io.github.amardeeplakshkar.graveclient.client.emotes.playback.EmoteController;
import io.github.amardeeplakshkar.graveclient.compat.LinkedModOutfits;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

//? if >= 1.21.10 {
import net.minecraft.world.entity.player.PlayerSkin;
//?}

//? if < 1.21.10 {
/*import net.minecraft.client.resources.PlayerSkin;
*///?}

@Mixin(value = AbstractClientPlayer.class, priority = 1500)
public abstract class MixinAbstractClientPlayer implements PlayerEmotesAccess, PlayerCosmeticsAccess, PlayerCapeAccess {
    @Shadow
    private PlayerInfo playerInfo;

    @Unique
    private EmoteController graveclient$emoteController;

    @Unique
    private CosmeticEquipment graveclient$cosmeticEquipment;

    @Unique
    private final PlayerSkinCache graveclient$skinCache = new PlayerSkinCache();

    @Override
    public EmoteController graveclient$emoteController() {
        EmoteController controller = graveclient$emoteController;
        if (controller == null) {
            controller = new EmoteController();
            graveclient$emoteController = controller;
        }
        return controller;
    }

    @Override
    public CosmeticEquipment graveclient$cosmeticEquipment() {
        CosmeticEquipment equipment = graveclient$cosmeticEquipment;
        if (equipment == null) {
            equipment = new CosmeticEquipment();
            graveclient$cosmeticEquipment = equipment;
        }
        return equipment;
    }

    @Override
    public CapeCache graveclient$capeCache() {
        return graveclient$skinCache.getCapes();
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void graveclient$tickEmote(CallbackInfo ci) {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        graveclient$emoteController().tick(self);
        LinkedModOutfits.tick(self, self.getUUID(), self.tickCount);
    }

    @ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
    private PlayerSkin graveclient$replaceCapeTexture(PlayerSkin original) {
        if (this.playerInfo == null) {
            return original;
        }

        GameProfile profile = this.playerInfo.getProfile();
        //~ if >= 1.21.10 'getId' -> 'id'
        UUID player = profile.id();
        return graveclient$skinCache.apply(player, profile, original);
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.world.World;
import io.github.amardeeplakshkar.graveclient.client.PolyPlusConfig;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.CapeResolver;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.CosmeticEquipment;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.LocalSkinOverride;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.MojangSkinService;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.PlayerCapeAccess;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.PlayerCosmeticsAccess;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.PlayerEmotesAccess;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.access.VanillaCapeLookup;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.capes.CapeCache;
import io.github.amardeeplakshkar.graveclient.client.cosmetics.capes.CapeLook;
import io.github.amardeeplakshkar.graveclient.client.emotes.playback.EmoteController;
import io.github.amardeeplakshkar.graveclient.client.gui.preview.PreviewSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(value = ClientPlayerEntity.class, priority = 1500)
public abstract class MixinAbstractClientPlayer extends PlayerEntity implements PlayerEmotesAccess, PlayerCosmeticsAccess, PlayerCapeAccess, VanillaCapeLookup {
    @Unique
    private EmoteController graveclient$emoteController;

    @Unique
    private CosmeticEquipment graveclient$cosmeticEquipment;

    @Unique
    private final CapeCache graveclient$capeCache = new CapeCache();

    private MixinAbstractClientPlayer(World world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    protected abstract PlayerInfo getInfo();

    @Override
    public EmoteController graveclient$emoteController() {
        EmoteController controller = graveclient$emoteController;
        if (controller == null) {
            controller = new EmoteController();
            graveclient$emoteController = controller;
        }
        return controller;
    }

    @Override
    public CosmeticEquipment graveclient$cosmeticEquipment() {
        CosmeticEquipment equipment = graveclient$cosmeticEquipment;
        if (equipment == null) {
            equipment = new CosmeticEquipment();
            graveclient$cosmeticEquipment = equipment;
        }
        return equipment;
    }

    @Override
    public CapeCache graveclient$capeCache() {
        return graveclient$capeCache;
    }

    @Override
    public Object graveclient$vanillaCape() {
        PlayerInfo info = getInfo();
        return info == null ? null : info.getCapeTexture();
    }

    @Override
    public void tick() {
        super.tick();
        graveclient$emoteController().tick((ClientPlayerEntity) (Object) this);
    }

    @WrapMethod(method = "getCapeTextureLocation")
    private Identifier graveclient$replaceCapeTexture(Operation<Identifier> operation) {
        Identifier original = operation.call();
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        String namespace = original == null ? null : original.getNamespace();
        CapeLook look = graveclient$capeCache.resolve(self.getUuid(), self.getGameProfile().getName(), namespace, this);
        return CapeResolver.legacyCape(look, original, this);
    }

    @ModifyReturnValue(method = "getSkinTextureLocation()Lnet/minecraft/resource/Identifier;", at = @At("RETURN"))
    private Identifier graveclient$replaceSkinTexture(Identifier original) {
        PreviewSkin skin = graveclient$localSkin();
        return skin != null ? skin.getTexture() : original;
    }

    @ModifyReturnValue(method = "getModelType", at = @At("RETURN"))
    private String graveclient$replaceSkinModel(String original) {
        PreviewSkin skin = graveclient$localSkin();
        if (skin == null) return original;
        return skin.getSlim() ? "slim" : "default";
    }

    @Unique
    private PreviewSkin graveclient$localSkin() {
        UUID playerId = ((ClientPlayerEntity) (Object) this).getUuid();
        PreviewSkin skin = LocalSkinOverride.forPlayer(playerId);
        if (skin == null) return null;
        PlayerInfo info = getInfo();
        return info == null || MojangSkinService.isStaleLocalSkin(playerId, info.getSkinTexture().toString()) ? skin : null;
    }

    @Inject(method = "getFovModifier", at = @At("HEAD"), cancellable = true)
    private void graveclient$disableDynamicFov(CallbackInfoReturnable<Float> cir) {
        if (!PolyPlusConfig.getDynamicFov()) cir.setReturnValue(1.0F);
    }
}
*///?}
