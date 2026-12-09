package gtnharch.fabric.client;

import gtnharch.client.ShapeModels;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.MaterialFinder;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fabric's block model for shapes (Fabric Rendering API): works out the render key from the world, then emits the
 * shared quads, each with the blend mode of its material's render type. Needs a renderer with the Fabric Rendering API:
 * Fabric's own, or Indium next to Sodium.
 */
public class FabricShapeModel implements BakedModel, FabricBakedModel {
   private final BakedModel fallback;
   /** [render type][emissive][ambient occlusion] */
   private final Map<RenderType, RenderMaterial[]> materials = new java.util.concurrent.ConcurrentHashMap<>();

   public FabricShapeModel(BakedModel fallback) {
      this.fallback = fallback;
   }

   @Override
   public boolean isVanillaAdapter() {
      return false;
   }

   @Override
   public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> rand, RenderContext ctx) {
      ShapeModels.RenderKey key = ShapeModels.key(level, pos, null);
      if (key == null) {
         return;
      }
      QuadEmitter emitter = ctx.getEmitter();
      for (Map.Entry<RenderType, List<BakedQuad>> e : ShapeModels.quads(key).entrySet()) {
         RenderMaterial[] mats = this.materials.computeIfAbsent(e.getKey(), FabricShapeModel::materials);
         for (BakedQuad quad : e.getValue()) {
            boolean emissive = !quad.isShade();
            // Forge keeps ambient occlusion off for sloped faces; vanilla quads have no flag, so it is worked out here
            boolean ao = !emissive && axisAligned(quad);
            emitter.fromVanilla(quad, mats[(emissive ? 2 : 0) + (ao ? 1 : 0)], null);
            emitter.emit();
         }
      }
   }

   private static RenderMaterial[] materials(RenderType type) {
      Renderer renderer = RendererAccess.INSTANCE.getRenderer();
      RenderMaterial[] out = new RenderMaterial[4];
      for (int i = 0; i < 4; i++) {
         boolean emissive = i >= 2;
         boolean ao = (i & 1) == 1;
         MaterialFinder f = renderer.materialFinder().blendMode(BlendMode.fromRenderLayer(type));
         f.ambientOcclusion(ao ? TriState.DEFAULT : TriState.FALSE);
         if (emissive) {
            f.emissive(true).disableDiffuse(true);
         }
         out[i] = f.find();
      }
      return out;
   }

   /** the quad's normal (packed into the vertex data) points along an axis */
   static boolean axisAligned(BakedQuad quad) {
      int n = quad.getVertices()[7];
      int x = Math.abs((byte) (n & 0xFF)), y = Math.abs((byte) (n >> 8 & 0xFF)), z = Math.abs((byte) (n >> 16 & 0xFF));
      return Math.max(x, Math.max(y, z)) >= 126;
   }

   @Override
   public void emitItemQuads(ItemStack stack, Supplier<RandomSource> rand, RenderContext ctx) {
      // shape items have their own model (ShapeItemModel)
   }

   @Override
   public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand) {
      return List.of();
   }

   @Override
   public boolean useAmbientOcclusion() {
      return true;
   }

   @Override
   public boolean isGui3d() {
      return false;
   }

   @Override
   public boolean usesBlockLight() {
      return true;
   }

   @Override
   public boolean isCustomRenderer() {
      return false;
   }

   @Override
   public TextureAtlasSprite getParticleIcon() {
      return this.fallback.getParticleIcon();
   }

   @Override
   public ItemTransforms getTransforms() {
      return this.fallback.getTransforms();
   }

   @Override
   public ItemOverrides getOverrides() {
      return ItemOverrides.EMPTY;
   }
}
