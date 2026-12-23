package io.github.amardeeplakshkar.graveclient.mixin.client;

//? if = 1.8.9 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.WorldSettings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.amardeeplakshkar.graveclient.mixin.client.access.MinecraftServerAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraftStartGame {
    @Unique
    private static final Logger graveclient$LOGGER = LogManager.getLogger("GraveClient");

    @Unique
    private static final long graveclient$STOP_WAIT_MILLIS = 10_000L;

    @Shadow
    private IntegratedServer server;

    @Unique
    private Thread graveclient$stoppingServer;

    @Inject(method = "setWorld(Lnet/minecraft/client/world/ClientWorld;Ljava/lang/String;)V", at = @At("HEAD"))
    private void graveclient$rememberStoppingServer(ClientWorld world, String message, CallbackInfo ci) {
        if (world == null && server != null) graveclient$stoppingServer = ((MinecraftServerAccessor) server).graveclient$getThread();
    }

    @Inject(method = "startGame(Ljava/lang/String;Ljava/lang/String;Lnet/minecraft/world/WorldSettings;)V", at = @At("HEAD"))
    private void graveclient$waitForStoppingServer(String folder, String name, WorldSettings settings, CallbackInfo ci) {
        Thread previous = graveclient$stoppingServer;
        graveclient$stoppingServer = null;
        if (previous == null || !previous.isAlive() || previous == Thread.currentThread()) return;
        try {
            previous.join(graveclient$STOP_WAIT_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (previous.isAlive()) graveclient$LOGGER.debug("Previous integrated server is still stopping after {} ms; starting the new one anyway", graveclient$STOP_WAIT_MILLIS);
    }
}
*///?}
