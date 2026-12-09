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
      var5.putInt("Shape", var0);
      var5.put("Base", NbtUtils.writeBlockState(var1));
      CompoundTag tag = new CompoundTag();
      tag.put("BlockEntityTag", var5);
      if (var3) {
         CompoundTag var6 = new CompoundTag();
         var6.putString("glow", "true");
         tag.put("BlockStateTag", var6);
      }
      StackTag.set(var4, tag);

      return var4;
   }

   public static ItemStack fromData(ShapeData var0, boolean var1) {
      ItemStack var2 = shape(var0.shape(), var0.base(), 1, var1);
      CompoundTag tag = StackTag.get(var2);
      CompoundTag var3 = tag.getCompound("BlockEntityTag");
      if (var0.sec() != null) {
         var3.put("Secondary", NbtUtils.writeBlockState(var0.sec()));
      }

      var0.panels().write(var3);
      if (var0.shape() == 202) {
         var3.putIntArray("Boxes", CarpGen.parse(var0.extra()));
      } else if (var0.shape() >= 200 && !var0.extra().isEmpty()) {
         var3.putInt("Data", CarpGen.parse(var0.extra())[0]);
      }

      StackTag.set(var2, tag);
      return var2;
   }

   public static ItemStack cladding(BlockState var0, int var1) {
      ItemStack var2 = new ItemStack(GtnhArch.CLADDING.get(), var1);
      CompoundTag tag = new CompoundTag();
      tag.put("Material", NbtUtils.writeBlockState(var0));
      StackTag.set(var2, tag);
      return var2;
   }

   public static int shapeOf(ItemStack var0) {
      CompoundTag var1 = StackTag.get(var0);
      return var1 != null && var1.contains("BlockEntityTag") ? var1.getCompound("BlockEntityTag").getInt("Shape") : 0;
   }

   public static BlockState baseOf(ItemStack var0) {
      CompoundTag var1 = StackTag.get(var0);
      if (var1 != null && var1.contains("BlockEntityTag")) {
         CompoundTag var2 = var1.getCompound("BlockEntityTag");
         if (var2.contains("Base")) {
            return NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), var2.getCompound("Base"));
         }
      }

      return Blocks.OAK_PLANKS.defaultBlockState();
   }

   public static BlockState secondaryOf(ItemStack var0) {
      CompoundTag var1 = StackTag.get(var0);
      if (var1 != null && var1.contains("BlockEntityTag")) {
         CompoundTag var2 = var1.getCompound("BlockEntityTag");
         if (var2.contains("Secondary")) {
            return NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), var2.getCompound("Secondary"));
         }
      }

      return null;
   }

   public static Panels panelsOf(ItemStack var0) {
      CompoundTag var1 = StackTag.get(var0);
      return var1 != null && var1.contains("BlockEntityTag") ? Panels.read(var1.getCompound("BlockEntityTag")) : Panels.NONE;
   }

   public static String extraOf(ItemStack var0) {
      CompoundTag var1 = StackTag.get(var0);
      if (var1 != null && var1.contains("BlockEntityTag")) {
         CompoundTag var2 = var1.getCompound("BlockEntityTag");
         if (var2.contains("Boxes")) {
            int[] var3 = var2.getIntArray("Boxes");
            StringBuilder var4 = new StringBuilder();

            for (int var5 = 0; var5 < var3.length; var5++) {
               if (var5 > 0) {
                  var4.append(',');
               }

               var4.append(var3[var5]);
            }

            return var4.toString();
         } else {
            return var2.contains("Data") ? Integer.toString(var2.getInt("Data")) : "";
         }
      } else {
         return "";
      }
   }

   public static BlockState claddingMaterial(ItemStack var0) {
      CompoundTag var1 = StackTag.get(var0);
      return var1 != null && var1.contains("Material")
         ? NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), var1.getCompound("Material"))
         : Blocks.OAK_PLANKS.defaultBlockState();
   }

   public static boolean glowOf(ItemStack var0) {
      CompoundTag var1 = StackTag.get(var0);
      return var1 != null && var1.contains("BlockStateTag") && "true".equals(var1.getCompound("BlockStateTag").getString("glow"));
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
