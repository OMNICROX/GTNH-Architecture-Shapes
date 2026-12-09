package gtnharch.neoforge.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import gtnharch.GtnhArch;
import gtnharch.client.ShapeAtModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** the cracks while breaking a shape follow the shape, not the stand-in full block */
@Mixin(LevelRenderer.class)
public abstract class BreakingCracksMixin {
   @WrapOperation(method = "submitBlockDestroyAnimation", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockStateModelSet;get(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;"))
   private BlockStateModel gtnharch$shapeCracks(BlockStateModelSet set, BlockState state, Operation<BlockStateModel> op,
      @Local BlockBreakingRenderState breaking) {
      if (state.is(GtnhArch.SHAPE.get())) {
         BlockStateModel shape = ShapeAtModel.at(Minecraft.getInstance().level, breaking.blockPos());
         if (shape != null) {
            return shape;
         }
      }
      return op.call(set, state);
   }
}
