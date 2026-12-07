package gtnharch.client;

import gtnharch.GtnhArch;
import gtnharch.SawbenchBlock;
import gtnharch.ShapeBE;
import gtnharch.ShapeData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.ModelEvent.ModifyBakingResult;
import net.minecraftforge.client.event.RegisterColorHandlersEvent.Block;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(
   modid = "gtnh_arch",
   bus = Bus.MOD,
   value = {Dist.CLIENT}
)
public final class ClientSetup {
   @SubscribeEvent
   public static void onBake(ModifyBakingResult var0) {
      ShapeBakedModel.clearCaches();

      for (BlockState var2 : GtnhArch.SHAPE.get().m_49965_().m_61056_()) {
         ModelResourceLocation var3 = BlockModelShaper.m_110895_(var2);
         BakedModel var4 = var0.getModels().get(var3);
         if (var4 == null) {
            var4 = var0.getModels().get(ModelBakery.f_119230_);
         }

         var0.getModels().put(var3, new ShapeBakedModel(var4));
      }

      for (BlockState var7 : GtnhArch.SAWBENCH.get().m_49965_().m_61056_()) {
         ModelResourceLocation var9 = BlockModelShaper.m_110895_(var7);
         BakedModel var10 = var0.getModels().get(var9);
         if (var10 == null) {
            var10 = var0.getModels().get(ModelBakery.f_119230_);
         }

         var0.getModels().put(var9, new SawbenchModel(SawbenchBlock.turn(var7.m_61143_(SawbenchBlock.FACING)), var10));
      }

      ShapeItemModel.CACHE.clear();
      replaceItem(var0, "shape", false);
      replaceItem(var0, "cladding", true);
      ModelResourceLocation var6 = new ModelResourceLocation(new ResourceLocation("gtnh_arch", "sawbench"), "inventory");
      BakedModel var8 = var0.getModels().get(var6);
      if (var8 != null) {
         var0.getModels().put(var6, new SawbenchModel(0, var8));
      }
   }

   static void replaceItem(ModifyBakingResult var0, String var1, boolean var2) {
      ModelResourceLocation var3 = new ModelResourceLocation(new ResourceLocation("gtnh_arch", var1), "inventory");
      BakedModel var4 = var0.getModels().get(var3);
      if (var4 != null) {
         var0.getModels().put(var3, new ShapeItemModel(var4, var2));
      }
   }

   @SubscribeEvent
   public static void onReloadListeners(RegisterClientReloadListenersEvent var0) {
      var0.registerReloadListener((ResourceManagerReloadListener)var0x -> {
         ShapeBakedModel.clearCaches();
         ShapeItemModel.CACHE.clear();
      });
   }

   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent var0) {
      var0.enqueueWork(() -> MenuScreens.m_96206_(GtnhArch.SAWBENCH_MENU.get(), SawbenchScreen::new));
      if (ModList.get().isLoaded("embeddium")) {
         try {
            EmbeddiumHook.init();
         } catch (Throwable var2) {
            LoggerFactory.getLogger("gtnh_arch").warn("Embeddium hook unavailable", var2);
         }
      }
   }

   @SubscribeEvent
   public static void onColors(Block var0) {
      var0.register((var0x, var1, var2, var3) -> {
         if (var1 != null && var2 != null && var3 >= 0) {
            if (var1.m_7702_(var2) instanceof ShapeBE var4) {
               ShapeData var7 = var4.data();
               BlockState var6 = var3 == 1 ? ShapeBakedModel.effectiveSecondary(var7.base(), var7.sec()) : var7.base();
               if (var3 >= 2 && var3 < 8 && var7.panels().get(var3 - 2) != null) {
                  var6 = var7.panels().get(var3 - 2);
               }
               return Minecraft.m_91087_().m_91298_().m_92577_(var6, var1, var2, 0);
            } else {
               return -1;
            }
         } else {
            return -1;
         }
      }, GtnhArch.SHAPE.get());
   }
}
