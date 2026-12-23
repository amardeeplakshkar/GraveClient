package io.github.amardeeplakshkar.graveclient.mixin.compat.sodium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//? if >= 26.4 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ShaderCompilationParameters;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.resources.Identifier;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbySodiumUniforms;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbySodiumWave;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}

// Sodium on 26.4 builds its terrain pipelines here instead of in ShaderChunkRenderer
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.shader.SodiumTerrainPipelines", remap = false)
public abstract class MixinSodiumTerrainPipelinesLobby {
    //? if >= 26.4 {
    @Unique
    private static final String graveclient$BUILDER = "Lcom/mojang/blaze3d/pipeline/RenderPipeline$Builder;";
    @Unique
    private static final String graveclient$IDENTIFIER = "Lnet/minecraft/resources/Identifier;";
    @Unique
    private static final String graveclient$CREATE = "createShader(Lnet/caffeinemc/mods/sodium/client/render/chunk/shader/ShaderCompilationParameters;)Lcom/mojang/blaze3d/pipeline/RenderPipeline;";

    @Unique
    private static final Map<ShaderCompilationParameters, RenderPipeline> graveclient$programs = new HashMap<>();
    @Unique
    private static boolean graveclient$building;

    @Inject(method = "compileProgram", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void graveclient$lobbyProgram(ShaderCompilationParameters parameters, CallbackInfoReturnable<RenderPipeline> cir) {
        if (!LobbySodiumWave.active()) return;
        RenderPipeline program = LobbySodiumUniforms.ready() ? graveclient$program(parameters) : null;
        LobbySodiumUniforms.bound = program != null;
        if (program != null) cir.setReturnValue(program);
    }

    @Unique
    private static RenderPipeline graveclient$program(ShaderCompilationParameters parameters) {
        try {
            RenderPipeline program = graveclient$programs.get(parameters);
            if (program == null) {
                program = graveclient$build(parameters);
                graveclient$programs.put(parameters, program);
                LobbySodiumUniforms.built(program.getLocation());
            }
            // matches the subpass vanilla draws terrain in for each transparency stage
            RenderPassLayout.Subpass subpass = parameters.stage() == null ? RenderPassLayouts.COLOR_DEPTH.subpass(0) : parameters.stage().subpass();
            if (RenderSystem.getCompiledPipelineNullable(program, subpass) != null) return program;
            LobbySodiumWave.fail("Sodium lobby pipeline " + program.getLocation() + " did not compile", null);
        } catch (Throwable error) {
            LobbySodiumWave.fail("Sodium lobby pipeline", error);
        }
        return null;
    }

    @Unique
    private static RenderPipeline graveclient$build(ShaderCompilationParameters parameters) throws Throwable {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle handle = lookup.unreflect(lookup.lookupClass().getDeclaredMethod("createShader", ShaderCompilationParameters.class));
        graveclient$building = true;
        try {
            return (RenderPipeline) handle.invoke(parameters);
        } finally {
            graveclient$building = false;
        }
    }

    @ModifyExpressionValue(
            method = graveclient$CREATE,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderPipeline;builder([Lcom/mojang/blaze3d/pipeline/RenderPipeline$Snippet;)" + graveclient$BUILDER),
            remap = false,
            require = 0
    )
    private static RenderPipeline.Builder graveclient$waveGroup(RenderPipeline.Builder builder) {
        return graveclient$building ? builder.withBindGroupLayout(LobbySodiumUniforms.LAYOUT) : builder;
    }

    @ModifyArg(
            method = graveclient$CREATE,
            at = @At(value = "INVOKE", target = graveclient$BUILDER + "withLocation(" + graveclient$IDENTIFIER + ")" + graveclient$BUILDER),
            remap = false,
            require = 0
    )
    private static Identifier graveclient$location(Identifier id) {
        return graveclient$building ? LobbySodiumUniforms.lobbyPipelineId(id) : id;
    }

    @ModifyArg(
            method = graveclient$CREATE,
            at = @At(value = "INVOKE", target = graveclient$BUILDER + "withVertexShader(" + graveclient$IDENTIFIER + ")" + graveclient$BUILDER),
            remap = false,
            require = 0
    )
    private static Identifier graveclient$vertex(Identifier id) {
        return graveclient$building ? LobbySodiumUniforms.lobbyId(id) : id;
    }

    @ModifyArg(
            method = graveclient$CREATE,
            at = @At(value = "INVOKE", target = graveclient$BUILDER + "withFragmentShader(" + graveclient$IDENTIFIER + ")" + graveclient$BUILDER),
            remap = false,
            require = 0
    )
    private static Identifier graveclient$fragment(Identifier id) {
        return graveclient$building ? LobbySodiumUniforms.lobbyId(id) : id;
    }
    //?}
}
