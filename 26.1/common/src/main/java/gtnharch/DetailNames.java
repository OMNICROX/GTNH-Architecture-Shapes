package gtnharch;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public final class DetailNames {
   private DetailNames() {
   }

   public static String describe(ItemStack var0) {
      CompoundTag var1 = StackTag.get(var0);
      if (var1 != null && var1.contains("BlockEntityTag")) {
         int[] var2 = var1.getCompoundOrEmpty("BlockEntityTag").getIntArray("Boxes").orElse(new int[0]);
         if (var2 != null && var2.length >= 6) {
            int var3 = var2.length % 7 == 0 ? 7 : 6;
            LinkedHashMap<String, Integer> var4 = new LinkedHashMap<>();

            for (int var5 = 0; var5 + 5 < var2.length; var5 += var3) {
               String var6 = piece(Math.abs(var2[var5 + 3] - var2[var5]), Math.abs(var2[var5 + 4] - var2[var5 + 1]), Math.abs(var2[var5 + 5] - var2[var5 + 2]));
               var4.merge(var6, 1, Integer::sum);
            }

            if (var4.isEmpty()) {
               return null;
            } else if (var4.size() == 1) {
               Entry<String, Integer> var9 = var4.entrySet().iterator().next();
               return var9.getValue() == 1 ? (String)var9.getKey() : var9.getValue() + " " + plural((String)var9.getKey());
            } else if (var4.size() == 2) {
               StringBuilder var8 = new StringBuilder();

               for (Entry<String, Integer> var7 : var4.entrySet()) {
                  if (var8.length() > 0) {
                     var8.append(" + ");
                  }

                  var8.append(var7.getValue() == 1 ? (String)var7.getKey() : var7.getValue() + " " + plural((String)var7.getKey()));
               }

               return var8.toString();
            } else {
               return "Mixed";
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   static String piece(int var0, int var1, int var2) {
      int[] var3 = new int[]{var0, var1, var2};
      Arrays.sort(var3);
      int var4 = var3[0];
      int var5 = var3[1];
      int var6 = var3[2];
      if (var4 >= 16) {
         return "Full";
      } else if (var5 >= 16) {
         return var4 <= 2 ? "Cover" : (var4 <= 4 ? "Panel" : (var4 <= 8 ? "Slab" : "Thick Slab"));
      } else if (var6 >= 16) {
         return var5 <= 2 ? "Strip" : (var5 <= 4 ? "Post" : (var5 <= 8 ? "Pillar" : "Beam"));
      } else if (var6 <= 2) {
         return "Nook";
      } else if (var6 <= 4) {
         return "Corner";
      } else {
         return var6 <= 8 ? "Notch" : "Block";
      }
   }

   static String plural(String var0) {
      return var0.endsWith("h") ? var0 + "es" : var0 + "s";
   }
}
