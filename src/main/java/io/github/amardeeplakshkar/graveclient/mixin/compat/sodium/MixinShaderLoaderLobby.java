//~ identifier
package io.github.amardeeplakshkar.graveclient.mixin.compat.sodium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//? if sodium && < 26.2 {
/*import java.util.regex.Pattern;
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderLoader;
import net.minecraft.resources.Identifier;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbySodiumWave;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.gl.shader.ShaderLoader", remap = false)
public abstract class MixinShaderLoaderLobby {
    //? if sodium && < 26.2 {
    /*@Unique
    private static final String graveclient$REQUEST = "graveclient_lobby/";
    @Unique
    private static final String graveclient$NAMESPACE = "graveclient";
    @Unique
    private static final String graveclient$LOBBY = "sodium_lobby/";
    @Unique
    private static final Pattern graveclient$CHUNK_FADE = Pattern.compile("\\bfadeFactor\\s*=\\s*([^;]*);");

    @ModifyVariable(method = "loadShader", at = @At("HEAD"), argsOnly = true, remap = false, require = 0, expect = 0)
    private static Identifier graveclient$lobbyShaderId(Identifier name) {
        if (!"sodium".equals(name.getNamespace()) || !name.getPath().startsWith(graveclient$REQUEST)) {
            return name;
        }
        return Identifier.fromNamespaceAndPath(graveclient$NAMESPACE, graveclient$LOBBY + name.getPath().substring(graveclient$REQUEST.length()));
    }

    @Inject(method = "getShaderSource", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private static void graveclient$lobbyShaderSource(Identifier name, CallbackInfoReturnable<String> cir) {
        if (!graveclient$NAMESPACE.equals(name.getNamespace()) || !name.getPath().startsWith(graveclient$LOBBY)) {
            return;
        }
        String file = name.getPath().substring(graveclient$LOBBY.length());
        String source = ShaderLoader.getShaderSource(Identifier.fromNamespaceAndPath("sodium", "blocks/" + file));
        String patched;
        if (file.endsWith(".vsh")) {
            patched = LobbySodiumWave.patchVertex(source, LobbySodiumWave.Flavour.GL);
            if (patched != null) {
                patched = graveclient$CHUNK_FADE.matcher(patched).replaceAll("fadeFactor = u_PolyLobbyWave.x >= 0.0 ? 1.0 : ($1);");
            }
        } else {
            patched = LobbySodiumWave.patchFragment(source, source.contains(LobbySodiumWave.Flavour.GL_DIFFUSE.getFragmentAnchor()) ? LobbySodiumWave.Flavour.GL_DIFFUSE : LobbySodiumWave.Flavour.GL);
        }
        cir.setReturnValue(patched != null ? patched : source);
    }
    *///?}
}
