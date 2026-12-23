package io.github.amardeeplakshkar.graveclient.mixin.compat.sodium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//? if sodium && < 26.2 {
/*import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.gl.shader.GlProgram;
import net.caffeinemc.mods.sodium.client.gl.shader.uniform.GlUniformFloat2v;
import net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderInterface;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbySodiumWave;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer", remap = false)
public abstract class MixinShaderChunkRendererLobby {
    //? if sodium && < 26.2 {
    /*@Unique
    private static final Logger graveclient$LOGGER = LogManager.getLogger("GraveClient/Lobby");
    @Unique
    private static final String graveclient$LOBBY_PATH = "graveclient_lobby/block_layer_opaque";
    @Unique
    private static final String graveclient$WAVE_UNIFORM = "u_PolyLobbyWave";

    @Unique
    private static boolean graveclient$resolved;
    @Unique
    private static MethodHandle graveclient$createShader;
    @Unique
    private static MethodHandle graveclient$activeProgram;

    @Unique
    private final Map<ChunkShaderOptions, GlProgram<ChunkShaderInterface>> graveclient$lobbyPrograms = new HashMap<>();
    @Unique
    private final Map<GlProgram<ChunkShaderInterface>, GlUniformFloat2v> graveclient$waveUniforms = new IdentityHashMap<>();

    @Unique
    private static boolean graveclient$resolve() {
        if (!graveclient$resolved) {
            graveclient$resolved = true;
            try {
                Method create = ShaderChunkRenderer.class.getDeclaredMethod("createShader", String.class, ChunkShaderOptions.class);
                create.setAccessible(true);
                Field active = ShaderChunkRenderer.class.getDeclaredField("activeProgram");
                active.setAccessible(true);
                MethodHandles.Lookup lookup = MethodHandles.lookup();
                graveclient$activeProgram = lookup.unreflectGetter(active);
                graveclient$createShader = lookup.unreflect(create);
            } catch (Throwable error) {
                graveclient$createShader = null;
                graveclient$activeProgram = null;
                LobbySodiumWave.fail("Sodium's ShaderChunkRenderer has no createShader(String, ChunkShaderOptions) or activeProgram", error);
            }
        }
        return graveclient$createShader != null;
    }

    @Inject(method = "compileProgram(Lnet/caffeinemc/mods/sodium/client/render/chunk/shader/ChunkShaderOptions;)Lnet/caffeinemc/mods/sodium/client/gl/shader/GlProgram;", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private void graveclient$lobbyProgram(ChunkShaderOptions options, CallbackInfoReturnable<GlProgram<ChunkShaderInterface>> cir) {
        if (!LobbySodiumWave.active()) {
            return;
        }
        GlProgram<ChunkShaderInterface> program = this.graveclient$lobbyPrograms.get(options);
        if (program == null) {
            program = this.graveclient$buildLobbyProgram(options);
        }
        if (program != null) {
            cir.setReturnValue(program);
        }
    }

    @Unique
    @SuppressWarnings("unchecked")
    private GlProgram<ChunkShaderInterface> graveclient$buildLobbyProgram(ChunkShaderOptions options) {
        if (!graveclient$resolve()) {
            return null;
        }
        GlProgram<ChunkShaderInterface> program;
        GlUniformFloat2v wave;
        try {
            Object built = graveclient$createShader.invoke((Object) this, graveclient$LOBBY_PATH, options);
            program = (GlProgram<ChunkShaderInterface>) built;
            wave = program.bindUniformOptional(graveclient$WAVE_UNIFORM, GlUniformFloat2v::new);
        } catch (Throwable error) {
            LobbySodiumWave.fail("building the lobby chunk program", error);
            return null;
        }
        if (wave == null || !LobbySodiumWave.active()) {
            program.delete();
            if (wave == null) {
                LobbySodiumWave.fail("the lobby chunk program has no " + graveclient$WAVE_UNIFORM, null);
            }
            return null;
        }
        this.graveclient$lobbyPrograms.put(options, program);
        this.graveclient$waveUniforms.put(program, wave);
        graveclient$LOGGER.info("Built Sodium lobby chunk program for pass {}", options.pass());
        return program;
    }

    @Inject(method = "begin", at = @At("TAIL"), remap = false, require = 0, expect = 0)
    private void graveclient$lobbyWave(CallbackInfo ci) {
        if (this.graveclient$waveUniforms.isEmpty() || graveclient$activeProgram == null) {
            return;
        }
        Object active;
        try {
            active = graveclient$activeProgram.invoke((Object) this);
        } catch (Throwable error) {
            return;
        }
        GlUniformFloat2v wave = this.graveclient$waveUniforms.get(active);
        if (wave != null) {
            wave.set(LobbySodiumWave.seconds(), LobbySodiumWave.aim());
        }
    }

    @Inject(method = "delete", at = @At("TAIL"), remap = false, require = 0, expect = 0)
    private void graveclient$deleteLobbyPrograms(CallbackInfo ci) {
        this.graveclient$lobbyPrograms.values().forEach(GlProgram::delete);
        this.graveclient$lobbyPrograms.clear();
        this.graveclient$waveUniforms.clear();
    }
    *///?}
}
