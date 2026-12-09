package gtnharch.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import gtnharch.ShapeBlock;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class ShapeRender {
   private ShapeRender() {
   }

   public static boolean render(BlockAndTintGetter var0, BlockPos var1, BlockState var2, ShapeModels.RenderKey var3, RenderType var4, VertexConsumer var5) {
      return render(var0, var1, var2, var3, var4, var5, 0);
   }

   /** part: 0 = every face, 1 = only the faces that do not glow, 2 = only the glowing faces (light materials) */
   public static boolean render(BlockAndTintGetter var0, BlockPos var1, BlockState var2, ShapeModels.RenderKey var3, RenderType var4, VertexConsumer var5, int part) {
      ShapeModels.RenderKey var6 = var3;
      if (var6 == null) {
         return false;
      } else {

         List var7 = ShapeModels.quadsFor(var6, var4);
         if (var7.isEmpty()) {
            return true;
         } else {
            int var8 = var2.getLightEmission();
            boolean var9 = ArchLight.aoEnabled();
            boolean var10 = ArchLight.shaderPackInUse();
            ArchLight.Sampler var11 = new ArchLight.Sampler(var0, var1, var8);
            ArchLight.Result var12 = new ArchLight.Result();
            int var13 = var1.getX();
            int var14 = var1.getY();
            int var15 = var1.getZ();
            int[] var16 = new int[8];
            java.util.Arrays.fill(var16, Integer.MIN_VALUE);

            for (BakedQuad var18 : (Iterable<BakedQuad>) (Iterable) var7) {
               if (part != 0 && var18.isShade() == (part == 2)) continue;
               int[] var19 = var18.getVertices();
               float[] var20 = new float[4];
               float[] var21 = new float[4];
               float[] var22 = new float[4];

               for (int var23 = 0; var23 < 4; var23++) {
                  var20[var23] = Float.intBitsToFloat(var19[var23 * 8]);
                  var21[var23] = Float.intBitsToFloat(var19[var23 * 8 + 1]);
                  var22[var23] = Float.intBitsToFloat(var19[var23 * 8 + 2]);
               }

               double var50 = (double)(var20[2] - var20[0]);
               double var25 = (double)(var21[2] - var21[0]);
               double var27 = (double)(var22[2] - var22[0]);
               double var29 = (double)(var20[3] - var20[1]);
               double var31 = (double)(var21[3] - var21[1]);
               double var33 = (double)(var22[3] - var22[1]);
               double var35 = var25 * var33 - var27 * var31;
               double var37 = var27 * var29 - var50 * var33;
               double var39 = var50 * var31 - var25 * var29;
               double var41 = Math.sqrt(var35 * var35 + var37 * var37 + var39 * var39);
               if (var41 < 1.0E-9) {
                  Vec3i var43 = var18.getDirection().getNormal();
                  var35 = (double)var43.getX();
                  var37 = (double)var43.getY();
                  var39 = (double)var43.getZ();
               } else {
                  var35 /= var41;
                  var37 /= var41;
                  var39 /= var41;
                  int var54 = var19[7];
                  double var44 = (double)((byte)(var54 & 0xFF));
                  double var46 = (double)((byte)(var54 >> 8 & 0xFF));
                  double var48 = (double)((byte)(var54 >> 16 & 0xFF));
                  if (var44 * var35 + var46 * var37 + var48 * var39 < 0.0) {
                     var35 = -var35;
                     var37 = -var37;
                     var39 = -var39;
                  }
               }

               boolean var55 = !var18.isShade();
               float var56 = 1.0F;
               float var45 = 1.0F;
               float var57 = 1.0F;
               int var47 = var18.getTintIndex();
               if (var47 >= 0 && var47 < 8) {
                  if (var16[var47] == Integer.MIN_VALUE) {
                     var16[var47] = Minecraft.getInstance().getBlockColors().getColor(var2, var0, var1, var47);
                  }

                  int var58 = var16[var47];
                  if (var58 != -1) {
                     var56 = (float)(var58 >> 16 & 0xFF) / 255.0F;
                     var45 = (float)(var58 >> 8 & 0xFF) / 255.0F;
                     var57 = (float)(var58 & 0xFF) / 255.0F;
                  }
               }

               for (int var59 = 0; var59 < 4; var59++) {
                  ArchLight.light(
                     var11,
                     var9,
                     var55,
                     var10,
                     (double)((float)var13 + var20[var59]),
                     (double)((float)var14 + var21[var59]),
                     (double)((float)var15 + var22[var59]),
                     var35,
                     var37,
                     var39,
                     var12
                  );
                  float var49 = var12.mul;
                  var5.vertex((double)var20[var59], (double)var21[var59], (double)var22[var59])
                     .color(clamp(var56 * var49), clamp(var45 * var49), clamp(var57 * var49), 255)
                     .uv(Float.intBitsToFloat(var19[var59 * 8 + 4]), Float.intBitsToFloat(var19[var59 * 8 + 5]))
                     .overlayCoords(OverlayTexture.NO_OVERLAY)
                     .uv2(var12.light)
                     .normal((float)var35, (float)var37, (float)var39)
                     .endVertex();
               }
            }

            return true;
         }
      }
   }

   private static int clamp(float var0) {
      return Math.max(0, Math.min(255, Math.round(var0 * 255.0F)));
   }

   public static boolean isShape(BlockState var0) {
      return var0.getBlock() instanceof ShapeBlock;
   }
}
