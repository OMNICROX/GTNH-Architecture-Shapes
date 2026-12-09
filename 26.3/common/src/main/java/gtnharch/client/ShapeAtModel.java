package gtnharch.client;

import java.util.List;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

/**
 * The shape at one position as a plain block model. Used where the game draws a block from its model alone, without
 * the world position (the cracks while breaking), so the shape itself is drawn there and not the stand-in cube.
 */
public final class ShapeAtModel implements BlockStateModel, BlockStateModelPart {
   private final ShapeModels.Baked baked;
   private final Material.Baked particle;

   private ShapeAtModel(ShapeModels.Baked baked, TextureAtlasSprite particle) {
      this.baked = baked;
      this.particle = new Material.Baked(particle, false);
   }

   /** the shape at the position, or null when there is none */
   public static @Nullable BlockStateModel at(BlockAndTintGetter level, BlockPos pos) {
      if (level == null) {
         return null;
      }
      ShapeModels.RenderKey key = ShapeModels.key(level, pos, null);
      if (key == null) {
         return null;
      }
      return new ShapeAtModel(ShapeModels.quads(key), ShapeModels.mat(key.base()).sprite());
   }

   @Override
   public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
      output.add(this);
   }

   @Override
   public List<BakedQuad> getQuads(@Nullable Direction direction) {
      return direction == null ? this.baked.quads() : List.of();
   }

   @Override
   public boolean useAmbientOcclusion() {
      return true;
   }

   @Override
   public Material.Baked particleMaterial() {
      return this.particle;
   }

   @Override
   public int materialFlags() {
      return this.baked.flags();
   }
}
