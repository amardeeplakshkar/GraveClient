package io.github.amardeeplakshkar.graveclient.mixin.client;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Session;
import io.github.amardeeplakshkar.graveclient.client.utils.SessionUuidCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

@Mixin(Session.class)
public class MixinSession {
    @Unique
    private final SessionUuidCache graveclient$uuidCache = new SessionUuidCache();

    @WrapOperation(method = "getProfile", at = @At(value = "INVOKE", target = "Lcom/mojang/util/UUIDTypeAdapter;fromString(Ljava/lang/String;)Ljava/util/UUID;"))
    private UUID graveclient$cacheUuid(String input, Operation<UUID> original) {
        UUID uuid = this.graveclient$uuidCache.lookup(input);
        if (uuid != null) {
            return uuid;
        }
        try {
            uuid = original.call(input);
        } catch (IllegalArgumentException error) {
            this.graveclient$uuidCache.storeFailure(input, error);
            throw error;
        }
        this.graveclient$uuidCache.store(input, uuid);
        return uuid;
    }
}
*///?}
