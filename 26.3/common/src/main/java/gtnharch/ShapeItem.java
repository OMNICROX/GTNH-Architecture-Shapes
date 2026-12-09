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
   public InteractionResult useOn(UseOnContext var1) {
      int var2 = Detail.codeOf(var1.getItemInHand());
      return var2 >= 0 ? Detail.use(var1, var2) : super.useOn(var1);
   }

   @Override
   public InteractionResult place(BlockPlaceContext var1) {
      BlockPos var6 = var1.getClickedPos();
      int var7 = var1.getClickedFace().get3DDataValue();
      Vec3 var8 = var1.getClickLocation();
      V3 var9 = new V3(
         var8.x - (double)var6.getX() - 0.5, var8.y - (double)var6.getY() - 0.5, var8.z - (double)var6.getZ() - 0.5
      );
      boolean var10 = var1.getPlayer() != null && var1.getPlayer().isShiftKeyDown();
      Level var11 = var1.getLevel();
      ShapeData var3;
      if (var11.getBlockEntity(var6.relative(var1.getClickedFace().getOpposite())) instanceof ShapeBE var4) {
         var3 = var4.data();
      } else {
         var3 = null;
      }

      ItemStack var14 = var1.getItemInHand();
      int var15 = ShapeItems.shapeOf(var14);
      InteractionResult var16 = super.place(var1);
      BlockEntity var2;
      if (var16.consumesAction() && !var11.isClientSide() && (var2 = var11.getBlockEntity(var6)) instanceof ShapeBE) {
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
   public Component getName(ItemStack var1) {
      int var2 = Detail.codeOf(var1);
      if (var2 >= 0) {
         return Component.literal(Detail.name(var2));
      } else {
         int var3 = ShapeItems.shapeOf(var1);
         String var4 = ShapeItems.title(var3);
         if (var3 == 202) {
            String var5 = DetailNames.describe(var1);
            if (var5 != null) {
               return Component.literal(var4 + " (" + var5 + ")");
            }
         }

         return Component.translatableWithFallback("shape.gtnh_arch." + var3, var4);
      }
   }

   @Override
   public void appendHoverText(ItemStack var1, net.minecraft.world.item.Item.TooltipContext var2, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> var3, TooltipFlag var4) {
      BlockState var5 = ShapeItems.baseOf(var1);
      var3.accept(var5.getBlock().getName().withStyle(ChatFormatting.GRAY));
      BlockState var6 = ShapeItems.secondaryOf(var1);
      if (var6 != null) {
         var3.accept(Component.literal("+ ").append(var6.getBlock().getName()).withStyle(ChatFormatting.DARK_GRAY));
      }

      if (ShapeItems.glowOf(var1)) {
         var3.accept(Component.literal("Glow").withStyle(ChatFormatting.YELLOW));
      }
   }
}
