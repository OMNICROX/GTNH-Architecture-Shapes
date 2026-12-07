package gtnharch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import gtnharch.Detail;
import gtnharch.ShapeBE;
import gtnharch.ShapeData;
import gtnharch.ShapeItem;
import gtnharch.ShapeItems;
import gtnharch.geom.Geometry;
import gtnharch.geom.Mesh;
import gtnharch.geom.Placement;
import gtnharch.geom.V3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "gtnh_arch",
   value = {Dist.CLIENT}
)
public final class PlacementPreview {
   /**
    * The ghost is drawn like a translucent entity (block atlas, world light). As translucent terrain at full brightness,
    * which it was until 1.5.6, shader packs drew it as a solid glowing block.
    */
   private static RenderType ghost() {
      return net.minecraft.client.renderer.Sheets.m_110792_();
   }

   @SubscribeEvent
   public static void onRender(RenderLevelStageEvent var0) {
      if (var0.getStage() == Stage.AFTER_TRANSLUCENT_BLOCKS) {
         Minecraft var1 = Minecraft.m_91087_();
         if (var1.f_91074_ != null && var1.f_91073_ != null && var1.f_91077_ instanceof BlockHitResult var2 && var2.m_6662_() == Type.BLOCK) {
            ItemStack var34 = var1.f_91074_.m_21205_();
            if (var34.m_41720_() instanceof ShapeItem) {
               try {
                  int var4 = Detail.codeOf(var34);
                  if (var4 >= 0) {
                     detail(var0, var1, var2, var34, var4);
                     return;
                  }

                  BlockPos var5 = var2.m_82425_();
                  BlockPos var6 = var1.f_91073_.m_8055_(var5).m_247087_() ? var5 : var5.m_121945_(var2.m_82434_());
                  if (!var1.f_91073_.m_8055_(var6).m_247087_()) {
                     return;
                  }

                  Vec3 var7 = var2.m_82450_();
                  V3 var8 = new V3(
                     var7.f_82479_ - (double)var6.m_123341_() - 0.5,
                     var7.f_82480_ - (double)var6.m_123342_() - 0.5,
                     var7.f_82481_ - (double)var6.m_123343_() - 0.5
                  );
                  BlockPos var9 = var6.m_121945_(var2.m_82434_().m_122424_());
                  ShapeData var10 = var1.f_91073_.m_7702_(var9) instanceof ShapeBE var11 ? var11.data() : null;
                  int var35 = ShapeItems.shapeOf(var34);
                  Placement.Result var36 = ShapeItem.orient(var35, var2.m_82434_().m_122411_(), var8, var1.f_91074_.m_6144_(), var10);
                  Mesh var13 = Geometry.mesh(new Geometry.Key(var35, var36.side(), var36.turn(), var36.offX(), 0, ShapeItems.extraOf(var34)));
                  BlockState var14 = ShapeItems.baseOf(var34);
                  TextureAtlasSprite var15 = ShapeBakedModel.mat(var14).sprite();
                  Vec3 var16 = var0.getCamera().m_90583_();
                  PoseStack var17 = var0.getPoseStack();
                  var17.m_85836_();
                  var17.m_85837_(
                     (double)var6.m_123341_() - var16.f_82479_, (double)var6.m_123342_() - var16.f_82480_, (double)var6.m_123343_() - var16.f_82481_
                  );
                  Pose var18 = var17.m_85850_();
                  BufferSource var19 = var1.m_91269_().m_110104_();
                  int light = net.minecraft.client.renderer.LevelRenderer.m_109541_(var1.f_91073_, var6);
                  VertexConsumer var20 = var19.m_6299_(ghost());

                  for (Mesh.Face var22 : var13.faces) {
                     int var23 = var22.count();
                     int[][] var24 = var23 == 4 ? new int[][]{{0, 1, 2, 3}} : new int[var23 - 2][];
                     if (var23 != 4) {
                        for (int var25 = 1; var25 + 1 < var23; var25++) {
                           var24[var25 - 1] = new int[]{0, var25, var25 + 1, var25 + 1};
                        }
                     }

                     for (int[] var28 : var24) {
                        for (int var32 : var28) {
                           var20.m_252986_(var18.m_252922_(), (float)var22.pos[var32 * 3], (float)var22.pos[var32 * 3 + 1], (float)var22.pos[var32 * 3 + 2])
                              .m_6122_(255, 255, 255, 128)
                              .m_7421_(var15.m_118367_(var22.uv[var32 * 2] * 16.0), var15.m_118393_(var22.uv[var32 * 2 + 1] * 16.0))
                              .m_86008_(net.minecraft.client.renderer.texture.OverlayTexture.f_118083_)
                              .m_85969_(light)
                              .m_252939_(var18.m_252943_(), (float)var22.nrm[var32 * 3], (float)var22.nrm[var32 * 3 + 1], (float)var22.nrm[var32 * 3 + 2])
                              .m_5752_();
                        }
                     }
                  }

                  var19.m_109912_(ghost());
                  var17.m_85849_();
               } catch (RuntimeException var33) {
               }
            }
         }
      }
   }

   static void detail(RenderLevelStageEvent var0, Minecraft var1, BlockHitResult var2, ItemStack var3, int var4) {
      BlockState var5 = ShapeItems.baseOf(var3);
      Detail.Preview var6 = Detail.preview(var1.f_91073_, var2.m_82450_(), var2.m_82434_(), var4, var5);
      if (var6 != null) {
         StringBuilder var7 = new StringBuilder();

         for (int var8 = 0; var8 < var6.boxes().length; var8++) {
            if (var8 > 0) {
               var7.append(',');
            }

            var7.append(var6.boxes()[var8]);
         }

         Mesh var32 = Geometry.mesh(new Geometry.Key(202, 0, 0, 0, 0, var7.toString()));
         TextureAtlasSprite var9 = ShapeBakedModel.mat(var5).sprite();
         Vec3 var10 = var0.getCamera().m_90583_();
         PoseStack var11 = var0.getPoseStack();
         var11.m_85836_();
         BlockPos var12 = var6.pos();
         var11.m_85837_((double)var12.m_123341_() - var10.f_82479_, (double)var12.m_123342_() - var10.f_82480_, (double)var12.m_123343_() - var10.f_82481_);
         var11.m_85837_(0.5, 0.5, 0.5);
         var11.m_85841_(1.002F, 1.002F, 1.002F);
         var11.m_85837_(-0.5, -0.5, -0.5);
         Pose var13 = var11.m_85850_();
         BufferSource var14 = var1.m_91269_().m_110104_();
         int light = net.minecraft.client.renderer.LevelRenderer.m_109541_(var1.f_91073_, var12);
         VertexConsumer var15 = var14.m_6299_(ghost());
         short var16 = 255;
         int var17 = var6.ok() ? 255 : 80;
         int var18 = var6.ok() ? 255 : 80;
         int var19 = var6.ok() ? 140 : 120;

         for (Mesh.Face var21 : var32.faces) {
            int var22 = var21.count();
            int[][] var23 = var22 == 4 ? new int[][]{{0, 1, 2, 3}} : new int[var22 - 2][];
            if (var22 != 4) {
               for (int var24 = 1; var24 + 1 < var22; var24++) {
                  var23[var24 - 1] = new int[]{0, var24, var24 + 1, var24 + 1};
               }
            }

            for (int[] var27 : var23) {
               for (int var31 : var27) {
                  var15.m_252986_(var13.m_252922_(), (float)var21.pos[var31 * 3], (float)var21.pos[var31 * 3 + 1], (float)var21.pos[var31 * 3 + 2])
                     .m_6122_(var16, var17, var18, var19)
                     .m_7421_(var9.m_118367_(var21.uv[var31 * 2] * 16.0), var9.m_118393_(var21.uv[var31 * 2 + 1] * 16.0))
                     .m_86008_(net.minecraft.client.renderer.texture.OverlayTexture.f_118083_)
                     .m_85969_(light)
                     .m_252939_(var13.m_252943_(), (float)var21.nrm[var31 * 3], (float)var21.nrm[var31 * 3 + 1], (float)var21.nrm[var31 * 3 + 2])
                     .m_5752_();
               }
            }
         }

         var14.m_109912_(ghost());
         var11.m_85849_();
      }
   }
}
