package gtnharch;

import gtnharch.geom.Placement;
import gtnharch.geom.V3;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ShapeItem extends BlockItem {
   public ShapeItem(Properties var1) {
      super(GtnhArch.SHAPE.get(), var1);
   }

   @Override
   public InteractionResult m_6225_(UseOnContext var1) {
      int var2 = Detail.codeOf(var1.m_43722_());
      return var2 >= 0 ? Detail.use(var1, var2) : super.m_6225_(var1);
   }

   @Override
   public InteractionResult m_40576_(BlockPlaceContext var1) {
      BlockPos var6 = var1.m_8083_();
      int var7 = var1.m_43719_().m_122411_();
      Vec3 var8 = var1.m_43720_();
      V3 var9 = new V3(
         var8.f_82479_ - (double)var6.m_123341_() - 0.5, var8.f_82480_ - (double)var6.m_123342_() - 0.5, var8.f_82481_ - (double)var6.m_123343_() - 0.5
      );
      boolean var10 = var1.m_43723_() != null && var1.m_43723_().m_6144_();
      Level var11 = var1.m_43725_();
      ShapeData var3;
      if (var11.m_7702_(var6.m_121945_(var1.m_43719_().m_122424_())) instanceof ShapeBE var4) {
         var3 = var4.data();
      } else {
         var3 = null;
      }

      ItemStack var14 = var1.m_43722_();
      int var15 = ShapeItems.shapeOf(var14);
      InteractionResult var16 = super.m_40576_(var1);
      BlockEntity var2;
      if (var16.m_19077_() && !var11.f_46443_ && (var2 = var11.m_7702_(var6)) instanceof ShapeBE) {
         ShapeBE var17 = (ShapeBE)var2;
         ShapeData var19 = var17.data();
         Placement.Result var18 = orient(var15, var7, var9, var10, var3);
         var17.setData(new ShapeData(var19.shape(), var18.side(), var18.turn(), var18.offX(), 0, var19.base(), var19.sec(), var19.extra(), var19.panels()));
      }

      return var16;
   }

   public static Placement.Result orient(int var0, int var1, V3 var2, boolean var3, ShapeData var4) {
      return var0 >= 200
         ? new Placement.Result(0, 0, 0)
         : Placement.orient(
            var0,
            var1,
            var2,
            var3,
            var4 != null && var4.shape() < 200 ? var4.shape() : -1,
            var4 == null ? 0 : var4.side(),
            var4 == null ? 0 : var4.turn(),
            var4 == null ? 0 : var4.offX()
         );
   }

   @Override
   public Component m_7626_(ItemStack var1) {
      int var2 = Detail.codeOf(var1);
      if (var2 >= 0) {
         return Component.m_237113_(Detail.name(var2));
      } else {
         int var3 = ShapeItems.shapeOf(var1);
         String var4 = ShapeItems.title(var3);
         if (var3 == 202) {
            String var5 = DetailNames.describe(var1);
            if (var5 != null) {
               return Component.m_237113_(var4 + " (" + var5 + ")");
            }
         }

         return Component.m_264568_("shape.gtnh_arch." + var3, var4);
      }
   }

   @Override
   public void m_7373_(ItemStack var1, Level var2, List<Component> var3, TooltipFlag var4) {
      BlockState var5 = ShapeItems.baseOf(var1);
      var3.add(var5.m_60734_().m_49954_().m_130940_(ChatFormatting.GRAY));
      BlockState var6 = ShapeItems.secondaryOf(var1);
      if (var6 != null) {
         var3.add(Component.m_237113_("+ ").m_7220_(var6.m_60734_().m_49954_()).m_130940_(ChatFormatting.DARK_GRAY));
      }

      if (ShapeItems.glowOf(var1)) {
         var3.add(Component.m_237113_("Glow").m_130940_(ChatFormatting.YELLOW));
      }
   }
}
