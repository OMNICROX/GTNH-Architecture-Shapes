package gtnharch.forge.mixin;

import gtnharch.forge.client.OculusCompat;
import me.jellysquid.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remembers which chunk build buffers the block being rendered goes into (see OculusCompat). */
@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public class EmbeddiumBlockRendererMixin {
    @Inject(method = "renderModel", at = @At("HEAD"), remap = false, require = 0)
    private void gtnharch$buffers(BlockRenderContext ctx, ChunkBuildBuffers buffers, CallbackInfo ci) {
        OculusCompat.BUFFERS.set(buffers);
    }
}
