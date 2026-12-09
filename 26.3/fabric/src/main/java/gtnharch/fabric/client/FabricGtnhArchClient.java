package gtnharch.fabric.client;

import gtnharch.GtnhArch;
import gtnharch.SawbenchBlock;
import gtnharch.client.PlacementPreview;
import gtnharch.client.SawbenchModel;
import gtnharch.client.SawbenchScreen;
import gtnharch.client.ShapeItemModel;
import gtnharch.client.ShapeModels;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.world.level.block.state.BlockState;

public class FabricGtnhArchClient implements ClientModInitializer {
   @Override
   public void onInitializeClient() {
      MenuScreens.register(GtnhArch.SAWBENCH_MENU.get(), SawbenchScreen::new);
      BlockColorRegistry.register(ShapeModels.tintSources(), GtnhArch.SHAPE.get());
      ItemModels.ID_MAPPER.put(ShapeItemModel.TYPE, ShapeItemModel.Unbaked.MAP_CODEC);

      LevelRenderEvents.COLLECT_SUBMITS.register(ctx -> PlacementPreview.render(ctx.poseStack(), ctx.submitNodeCollector()));

      ModelLoadingPlugin.register(plugin -> {
         // a new model bake: the cached quads point at the old textures
         ShapeModels.clearCaches();
         ShapeItemModel.clearCaches();

         plugin.modifyBlockModelAfterBake().register((model, context) -> {
            BlockState state = context.state();
            if (state.is(GtnhArch.SHAPE.get())) {
               return new FabricShapeModel(model);
            }
            if (state.is(GtnhArch.SAWBENCH.get())) {
               return new SawbenchModel(SawbenchBlock.turn(state.getValue(SawbenchBlock.FACING)));
            }
            return model;
         });
      });
   }
}
