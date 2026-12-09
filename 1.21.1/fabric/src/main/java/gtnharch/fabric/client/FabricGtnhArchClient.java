package gtnharch.fabric.client;

import gtnharch.GtnhArch;
import gtnharch.SawbenchBlock;
import gtnharch.client.PlacementPreview;
import gtnharch.client.SawbenchModel;
import gtnharch.client.SawbenchScreen;
import gtnharch.client.ShapeItemModel;
import gtnharch.client.ShapeModels;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class FabricGtnhArchClient implements ClientModInitializer {
   @Override
   public void onInitializeClient() {
      MenuScreens.register(GtnhArch.SAWBENCH_MENU.get(), SawbenchScreen::new);
      ColorProviderRegistry.BLOCK.register(ShapeModels::blockColor, GtnhArch.SHAPE.get());

      // the glass blocks are translucent (Forge reads this from their model files); shape items draw in the
      // translucent sheet like on Forge, so glass shapes look like glass in the hand
      for (Supplier<Block> glass : GtnhArch.GLAXX) {
         BlockRenderLayerMap.INSTANCE.putBlock(glass.get(), RenderType.translucent());
      }
      BlockRenderLayerMap.INSTANCE.putItems(RenderType.translucent(), GtnhArch.SHAPE_ITEM.get(), GtnhArch.CLADDING.get());

      WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> PlacementPreview.render(ctx.matrixStack(), ctx.camera()));

      ModelLoadingPlugin.register(plugin -> {
         // a new model bake: the cached quads point at the old textures
         ShapeModels.clearCaches();
         ShapeItemModel.CACHE.clear();

         Set<ModelResourceLocation> shapeStates = new HashSet<>();
         for (BlockState state : GtnhArch.SHAPE.get().getStateDefinition().getPossibleStates()) {
            shapeStates.add(BlockModelShaper.stateToModelLocation(state));
         }
         Map<ModelResourceLocation, Integer> sawbenchStates = new HashMap<>();
         for (BlockState state : GtnhArch.SAWBENCH.get().getStateDefinition().getPossibleStates()) {
            sawbenchStates.put(BlockModelShaper.stateToModelLocation(state), SawbenchBlock.turn(state.getValue(SawbenchBlock.FACING)));
         }
         ModelResourceLocation shapeItem = ModelResourceLocation.inventory(ResourceLocation.fromNamespaceAndPath(GtnhArch.MODID, "shape"));
         ModelResourceLocation claddingItem = ModelResourceLocation.inventory(ResourceLocation.fromNamespaceAndPath(GtnhArch.MODID, "cladding"));
         ModelResourceLocation sawbenchItem = ModelResourceLocation.inventory(ResourceLocation.fromNamespaceAndPath(GtnhArch.MODID, "sawbench"));

         plugin.modifyModelAfterBake().register((model, context) -> {
            ModelResourceLocation id = context.topLevelId();
            if (model == null || id == null || !GtnhArch.MODID.equals(id.id().getNamespace())) {
               return model;
            }
            if (shapeStates.contains(id)) {
               return new FabricShapeModel(model);
            }
            Integer turn = sawbenchStates.get(id);
            if (turn != null) {
               return new SawbenchModel(turn, model);
            }
            if (id.equals(shapeItem)) {
               return new ShapeItemModel(model, false);
            }
            if (id.equals(claddingItem)) {
               return new ShapeItemModel(model, true);
            }
            if (id.equals(sawbenchItem)) {
               return new SawbenchModel(0, model);
            }
            return model;
         });
      });
   }
}
