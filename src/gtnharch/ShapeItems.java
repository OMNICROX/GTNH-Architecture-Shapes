package gtnharch;

import gtnharch.geom.CarpGen;
import gtnharch.geom.ShapeTable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class ShapeItems {
   public static ItemStack shape(int var0, BlockState var1, int var2, boolean var3) {
      ItemStack var4 = new ItemStack(GtnhArch.SHAPE_ITEM.get(), var2);
      CompoundTag var5 = new CompoundTag();
      var5.m_128405_("Shape", var0);
      var5.m_128365_("Base", NbtUtils.m_129202_(var1));
      var4.m_41784_().m_128365_("BlockEntityTag", var5);
      if (var3) {
         CompoundTag var6 = new CompoundTag();
         var6.m_128359_("glow", "true");
         var4.m_41784_().m_128365_("BlockStateTag", var6);
      }

      return var4;
   }

   public static ItemStack fromData(ShapeData var0, boolean var1) {
      ItemStack var2 = shape(var0.shape(), var0.base(), 1, var1);
      CompoundTag var3 = var2.m_41783_().m_128469_("BlockEntityTag");
      if (var0.sec() != null) {
         var3.m_128365_("Secondary", NbtUtils.m_129202_(var0.sec()));
      }

      var0.panels().write(var3);
      if (var0.shape() == 202) {
         var3.m_128385_("Boxes", CarpGen.parse(var0.extra()));
      } else if (var0.shape() >= 200 && !var0.extra().isEmpty()) {
         var3.m_128405_("Data", CarpGen.parse(var0.extra())[0]);
      }

      return var2;
   }

   public static ItemStack cladding(BlockState var0, int var1) {
      ItemStack var2 = new ItemStack(GtnhArch.CLADDING.get(), var1);
      var2.m_41784_().m_128365_("Material", NbtUtils.m_129202_(var0));
      return var2;
   }

   public static int shapeOf(ItemStack var0) {
      CompoundTag var1 = var0.m_41783_();
      return var1 != null && var1.m_128441_("BlockEntityTag") ? var1.m_128469_("BlockEntityTag").m_128451_("Shape") : 0;
   }

   public static BlockState baseOf(ItemStack var0) {
      CompoundTag var1 = var0.m_41783_();
      if (var1 != null && var1.m_128441_("BlockEntityTag")) {
         CompoundTag var2 = var1.m_128469_("BlockEntityTag");
         if (var2.m_128441_("Base")) {
            return NbtUtils.m_247651_(BuiltInRegistries.f_256975_.m_255303_(), var2.m_128469_("Base"));
         }
      }

      return Blocks.f_50705_.m_49966_();
   }

   public static BlockState secondaryOf(ItemStack var0) {
      CompoundTag var1 = var0.m_41783_();
      if (var1 != null && var1.m_128441_("BlockEntityTag")) {
         CompoundTag var2 = var1.m_128469_("BlockEntityTag");
         if (var2.m_128441_("Secondary")) {
            return NbtUtils.m_247651_(BuiltInRegistries.f_256975_.m_255303_(), var2.m_128469_("Secondary"));
         }
      }

      return null;
   }

   public static Panels panelsOf(ItemStack var0) {
      CompoundTag var1 = var0.m_41783_();
      return var1 != null && var1.m_128441_("BlockEntityTag") ? Panels.read(var1.m_128469_("BlockEntityTag")) : Panels.NONE;
   }

   public static String extraOf(ItemStack var0) {
      CompoundTag var1 = var0.m_41783_();
      if (var1 != null && var1.m_128441_("BlockEntityTag")) {
         CompoundTag var2 = var1.m_128469_("BlockEntityTag");
         if (var2.m_128441_("Boxes")) {
            int[] var3 = var2.m_128465_("Boxes");
            StringBuilder var4 = new StringBuilder();

            for (int var5 = 0; var5 < var3.length; var5++) {
               if (var5 > 0) {
                  var4.append(',');
               }

               var4.append(var3[var5]);
            }

            return var4.toString();
         } else {
            return var2.m_128441_("Data") ? Integer.toString(var2.m_128451_("Data")) : "";
         }
      } else {
         return "";
      }
   }

   public static BlockState claddingMaterial(ItemStack var0) {
      CompoundTag var1 = var0.m_41783_();
      return var1 != null && var1.m_128441_("Material")
         ? NbtUtils.m_247651_(BuiltInRegistries.f_256975_.m_255303_(), var1.m_128469_("Material"))
         : Blocks.f_50705_.m_49966_();
   }

   public static boolean glowOf(ItemStack var0) {
      CompoundTag var1 = var0.m_41783_();
      return var1 != null && var1.m_128441_("BlockStateTag") && "true".equals(var1.m_128469_("BlockStateTag").m_128461_("glow"));
   }

   public static String title(int var0) {
      if (var0 == 200) {
         return "Carpenter's Slope";
      } else if (var0 == 201) {
         return "Carpenter's Collapsible Block";
      } else {
         return var0 == 202 ? "Detail Block" : ShapeTable.title(var0);
      }
   }
}
