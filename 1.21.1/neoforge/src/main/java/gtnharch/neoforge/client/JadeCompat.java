package gtnharch.neoforge.client;

import gtnharch.GtnhArch;
import gtnharch.ShapeBE;
import gtnharch.ShapeBlock;
import gtnharch.ShapeData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

@WailaPlugin
public class JadeCompat implements IWailaPlugin {
   static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("gtnh_arch", "materials");

   public void registerClient(IWailaClientRegistration var1) {
      var1.usePickedResult(GtnhArch.SHAPE.get());
      var1.registerBlockComponent(JadeCompat.Materials.INSTANCE, ShapeBlock.class);
   }

   public static enum Materials implements IBlockComponentProvider {
      INSTANCE;

      public void appendTooltip(ITooltip var1, BlockAccessor var2, IPluginConfig var3) {
         if (var2.getBlockEntity() instanceof ShapeBE var4) {
            ShapeData var6 = var4.data();
            if (var6 != null && var6.base() != null) {
               var1.add(
                  Component.literal("Imitating: ").withStyle(ChatFormatting.GRAY).append(var6.base().getBlock().getName().withStyle(ChatFormatting.WHITE))
               );
               if (!var6.panels().isEmpty()) {
                  int count = 0;
                  for (int pi = 0; pi < 6; pi++) {
                     count += var6.panels().get(pi) != null ? 1 : 0;
                  }
                  var1.add(Component.literal("+ " + count + (count == 1 ? " face panel" : " face panels")).withStyle(ChatFormatting.DARK_GRAY));
               }

               if (var6.sec() != null) {
                  var1.add(
                     Component.literal("+ ").withStyle(ChatFormatting.DARK_GRAY).append(var6.sec().getBlock().getName().withStyle(ChatFormatting.GRAY))
                  );
               }
            }
         }
      }

      public ResourceLocation getUid() {
         return JadeCompat.UID;
      }
   }
}
