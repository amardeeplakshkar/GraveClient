package io.github.amardeeplakshkar.graveclient.mixin.client.access;

//? if > 1.8.9 {
import com.mojang.authlib.minecraft.UserApiService;
import net.minecraft.client.User;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.telemetry.ClientTelemetryManager;
//?} else {
/*import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.client.Session;
import net.minecraft.network.Connection;
import net.minecraft.client.render.pipeline.RenderTarget;
*///?}
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.concurrent.CompletableFuture;

//? if >= 26.3 {
import com.mojang.authlib.services.ProfileResult;
//?}

//? if < 26.3 && > 1.8.9 {
/*import com.mojang.authlib.yggdrasil.ProfileResult;
*///?}

//? if >= 1.21.10
import net.minecraft.client.particle.ParticleEngine;

//? if >= 26.2 {
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
//?}

//? if < 1.21.8 && > 1.8.9 {
/*import com.mojang.blaze3d.pipeline.RenderTarget;
*///?}

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    //? if > 1.8.9 {
    @Accessor("missTime")
    void graveclient$setAttackDelay(int ticks);
    //?} else {
    /*@Accessor("attackCooldown")
    void graveclient$setAttackDelay(int ticks);
    *///?}

    //? if > 1.8.9 {
    @Mutable
    @Accessor("user")
    void graveclient$setUser(User user);

    @Mutable
    @Accessor("profileFuture")
    void graveclient$setProfileFuture(CompletableFuture<ProfileResult> profileFuture);

    @Mutable
    @Accessor("userApiService")
    void graveclient$setUserApiService(UserApiService userApiService);

    @Mutable
    @Accessor("userPropertiesFuture")
    void graveclient$setUserPropertiesFuture(CompletableFuture<UserApiService.UserProperties> userPropertiesFuture);

    @Mutable
    @Accessor("profileKeyPairManager")
    void graveclient$setProfileKeyPairManager(ProfileKeyPairManager profileKeyPairManager);

    @Mutable
    @Accessor("telemetryManager")
    void graveclient$setTelemetryManager(ClientTelemetryManager telemetryManager);

    //? if >= 26.2 {
    @Mutable
    @Accessor("playerSocialManager")
    void graveclient$setPlayerSocialManager(PlayerSocialManager playerSocialManager);

    @Accessor("remoteFriendListUpdateHandler")
    RemoteFriendListUpdateHandler graveclient$getRemoteFriendListUpdateHandler();

    @Mutable
    @Accessor("remoteFriendListUpdateHandler")
    void graveclient$setRemoteFriendListUpdateHandler(RemoteFriendListUpdateHandler handler);
    //?}

    //?} else {
    /*@Mutable
    @Accessor("session")
    void graveclient$setSession(Session session);

    @Accessor("profileProperties")
    PropertyMap graveclient$getProfileProperties();

    @Accessor("renderTarget")
    void graveclient$setMainRenderTarget(RenderTarget target);

    @Accessor("connection")
    Connection graveclient$getConnection();
    *///?}

    //? if >= 1.21.10 {
    @Mutable
    @Accessor("particleEngine")
    void graveclient$setParticleEngine(ParticleEngine engine);
    //?}

    //? if < 1.21.8 && > 1.8.9 {
    /*@Mutable
    @Accessor("mainRenderTarget")
    void graveclient$setMainRenderTarget(RenderTarget target);
    *///?}
}
