package io.github.amardeeplakshkar.graveclient.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientHandshakePacketListenerImpl.class)
public interface ClientHandshakePacketListenerAccessor {
    @Accessor("connection")
    Connection graveclient$getConnection();

    @Accessor("serverData")
    ServerData graveclient$getServerData();
}
//?} else {
/*import net.minecraft.client.network.handler.ClientLoginNetworkHandler;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientLoginNetworkHandler.class)
public interface ClientHandshakePacketListenerAccessor {
    @Accessor("connection")
    Connection graveclient$getConnection();
}
*///?}
