package gtnharch;

import gtnharch.geom.Placement;
import gtnharch.geom.V3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class ToolItems {
   static V3 hit(UseOnContext var0) {
      BlockPos var1 = var0.m_8083_();
      Vec3 var2 = var0.m_43720_();
      return new V3(
         var2.f_82479_ - (double)var1.m_123341_() - 0.5, var2.f_82480_ - (double)var1.m_123342_() - 0.5, var2.f_82481_ - (double)var1.m_123343_() - 0.5
      );
   }

   /** the shape's own side whose face was clicked, for face panels */
   static int panelSide(ShapeData data, UseOnContext ctx) {
      V3 h = hit(ctx);
      return Panels.sideAt(data, h.x + 0.5, h.y + 0.5, h.z + 0.5);
   }

   public static class Chisel extends Item {
      public Chisel(Properties var1) {
         super(var1);
      }

      @Override
      public InteractionResult m_6225_(UseOnContext var1) {
         Level var2 = var1.m_43725_();
         if (!(var2.m_7702_(var1.m_8083_()) instanceof ShapeBE var3)) {
            return InteractionResult.PASS;
         } else {
            if (!var2.f_46443_) {
               ShapeData var12 = var3.data();
               int var5 = Placement.zoneHit(var1.m_43719_().m_122411_(), ToolItems.hit(var1));
               if (var1.m_43723_() != null && var1.m_43723_().m_6144_() && Panels.allowed(var12.shape()) && !var12.panels().isEmpty()) {
                  // sneaking: only ever take a panel off
                  var5 = -1;
               }

               if (var5 >= 0) {
                  int var6 = var12.disc() ^ 1 << var5;
                  var3.setData(new ShapeData(var12.shape(), var12.side(), var12.turn(), var12.offX(), var6, var12.base(), var12.sec(), var12.extra(), var12.panels()));
                  BlockPos var7 = var1.m_8083_().m_121945_(Direction.m_122376_(var5));
                  if (var2.m_7702_(var7) instanceof ShapeBE var8) {
                     ShapeData var13 = var8.data();
                     int var10 = 1 << (var5 ^ 1);
                     int var11 = (var6 & 1 << var5) != 0 ? var13.disc() | var10 : var13.disc() & ~var10;
                     var8.setData(new ShapeData(var13.shape(), var13.side(), var13.turn(), var13.offX(), var11, var13.base(), var13.sec(), var13.extra(), var13.panels()));
                  }
               } else if (Panels.allowed(var12.shape()) && !var12.panels().isEmpty()
                  && panelSide(var12, var1) >= 0 && var12.panels().get(panelSide(var12, var1)) != null) {
                  int face = panelSide(var12, var1);
                  if (var1.m_43723_() == null || !var1.m_43723_().m_150110_().f_35937_) {
                     Block.m_49840_(var2, var1.m_8083_(), ShapeItems.cladding(var12.panels().get(face), 1));
                  }

                  var3.setData(var12.withPanels(var12.panels().with(face, null)));
                  // the light came off with the panel
                  ShapeBlock.lightGone(var2, var1.m_8083_());
               } else if (var12.sec() != null) {
                  if (var1.m_43723_() == null || !var1.m_43723_().m_150110_().f_35937_) {
                     Block.m_49840_(var2, var1.m_8083_(), ShapeItems.cladding(var12.sec(), 1));
                  }

                  var3.setData(new ShapeData(var12.shape(), var12.side(), var12.turn(), var12.offX(), var12.disc(), var12.base(), null, var12.extra(), var12.panels()));
                  ShapeBlock.lightGone(var2, var1.m_8083_());
               }
            }

            return InteractionResult.m_19078_(var2.f_46443_);
         }
      }
   }

   public static class GlowBrush extends Item {
      public GlowBrush(Properties var1) {
         super(var1);
      }

      @Override
      public InteractionResult m_6225_(UseOnContext var1) {
         Level var2 = var1.m_43725_();
         BlockState var3 = var2.m_8055_(var1.m_8083_());
         if (!var3.m_60713_(GtnhArch.SHAPE.get())) {
            return InteractionResult.PASS;
         } else {
            boolean var4 = var1.m_43723_() == null || !var1.m_43723_().m_6144_();
            if (!var2.f_46443_ && var3.m_61143_(ShapeBlock.GLOW) != var4) {
               var2.m_7731_(var1.m_8083_(), var3.m_61124_(ShapeBlock.GLOW, Boolean.valueOf(var4)), 3);
            }

            return InteractionResult.m_19078_(var2.f_46443_);
         }
      }
   }

   public static class Hammer extends Item {
      public Hammer(Properties var1) {
         super(var1);
      }

      @Override
      public InteractionResult m_6225_(UseOnContext var1) {
         if (!(var1.m_43725_().m_7702_(var1.m_8083_()) instanceof ShapeBE var2)) {
            return InteractionResult.PASS;
         } else {
            if (!var1.m_43725_().f_46443_) {
               ShapeData var8 = var2.data();
               int var4 = var8.side();
               int var5 = var8.turn();
               int var6 = var8.offX();
               Player var7 = var1.m_43723_();
               if (var7 != null && var7.m_6144_()) {
                  var4 = (var4 + 1) % 6;
               } else {
                  if (var6 != 0) {
                     var6 = -var6;
                  }

                  if (var6 >= 0) {
                     var5 = (var5 + 1) % 4;
                  }
               }

               var2.setData(new ShapeData(var8.shape(), var4, var5, var6, var8.disc(), var8.base(), var8.sec(), var8.extra(), var8.panels()));
            }

            return InteractionResult.m_19078_(var1.m_43725_().f_46443_);
         }
      }
   }
}
