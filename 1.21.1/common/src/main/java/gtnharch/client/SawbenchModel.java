package gtnharch.client;

import gtnharch.SawbenchBlock;
import gtnharch.geom.ObjModel;
import gtnharch.geom.T3;
import gtnharch.geom.V3;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;

public class SawbenchModel implements BakedModel {
   volatile List<BakedQuad> quads;
   TextureAtlasSprite wood;
   final BakedModel fb;
   final int turn;

   public SawbenchModel(int var1, BakedModel var2) {
      this.turn = var1;
      this.fb = var2;
   }

   static TextureAtlasSprite sprite(String var0) {
      return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ResourceLocation.fromNamespaceAndPath("gtnh_arch", "block/" + var0));
   }

   synchronized List<BakedQuad> quads() {
      if (this.quads != null) {
         return this.quads;
      } else {
         ArrayList var1 = new ArrayList();
         TextureAtlasSprite var2 = sprite("sawbench_metal");
         this.wood = sprite("sawbench_wood");
         T3 var3 = T3.of(0, this.turn, 0.0);
         ObjModel var4 = ObjModel.get("sawbench");
         if (var4.faces != null) {
            for (ObjModel.FaceData var8 : var4.faces) {
               TextureAtlasSprite var9 = var8.texture == 1 ? var2 : this.wood;

               for (int[] var13 : var8.triangles) {
                  int[] var14 = new int[32];
                  V3 var15 = null;

                  for (int var16 = 0; var16 < 4; var16++) {
                     double[] var17 = var8.vertices[var13[Math.min(var16, 2)]];
                     V3 var18 = var3.p(var17[0], var17[1], var17[2]);
                     V3 var19 = var3.v(var17[3], var17[4], var17[5]);
                     if (var15 == null) {
                        var15 = var19;
                     }

                     int var20 = var16 * 8;
                     var14[var20] = Float.floatToRawIntBits((float)var18.x);
                     var14[var20 + 1] = Float.floatToRawIntBits((float)var18.y);
                     var14[var20 + 2] = Float.floatToRawIntBits((float)var18.z);
                     var14[var20 + 3] = -1;
                     var14[var20 + 4] = Float.floatToRawIntBits(var9.getU((float) var17[6]));
                     var14[var20 + 5] = Float.floatToRawIntBits(var9.getV((float) var17[7]));
                     var14[var20 + 6] = 0;
                     var14[var20 + 7] = (int)Math.round(var19.x * 127.0) & 0xFF
                        | ((int)Math.round(var19.y * 127.0) & 0xFF) << 8
                        | ((int)Math.round(var19.z * 127.0) & 0xFF) << 16;
                  }

                  var1.add(new BakedQuad(var14, -1, Direction.from3DDataValue(var15.facing()), var9, true));
               }
            }
         }

         this.quads = var1;
         return var1;
      }
   }

   @Override
   public List<BakedQuad> getQuads(BlockState var1, Direction var2, RandomSource var3) {
      return var2 == null ? this.quads() : List.of();
   }

   @Override
   public boolean useAmbientOcclusion() {
      return true;
   }

   @Override
   public boolean isGui3d() {
      return true;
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
      this.quads();
      return this.wood;
   }

   @Override
   public ItemOverrides getOverrides() {
      return ItemOverrides.EMPTY;
   }

   @Override
   public ItemTransforms getTransforms() {
      return this.fb.getTransforms();
   }

   static int turn(BlockState var0) {
      return SawbenchBlock.turn(var0.getValue(SawbenchBlock.FACING));
   }
}
