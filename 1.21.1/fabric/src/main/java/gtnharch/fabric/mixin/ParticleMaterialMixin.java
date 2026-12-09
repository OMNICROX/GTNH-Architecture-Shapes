package gtnharch.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnharch.GtnhArch;
import gtnharch.ShapeBE;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** breaking and mining particles of a shape show its material (Forge / NeoForge ask the block; Fabric has no hook here) */
@Mixin(TerrainParticle.class)
public abstract class ParticleMaterialMixin {
   @WrapOperation(method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockModelShaper;getParticleIcon(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"))
   private TextureAtlasSprite gtnharch$material(BlockModelShaper shaper, BlockState state, Operation<TextureAtlasSprite> op,
         ClientLevel level, double x, double y, double z, double xd, double yd, double zd, BlockState state2, BlockPos pos) {
      if (level != null && pos != null && state.is(GtnhArch.SHAPE.get())) {
         try {
            if (level.getBlockEntity(pos) instanceof ShapeBE be && be.data() != null && be.data().base() != null) {
               return op.call(shaper, be.data().base());
            }
         } catch (RuntimeException e) {
            // fall back to the shape's own particle
         }
      }
      return op.call(shaper, state);
   }
}
