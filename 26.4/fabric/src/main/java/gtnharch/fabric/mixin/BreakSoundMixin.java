package gtnharch.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnharch.ShapeSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.renderer.LevelEventHandler;

/** the sound when a shape is broken (level event 2001) follows its material, while its block entity is still there */
@Mixin(LevelEventHandler.class)
public abstract class BreakSoundMixin {
   @WrapOperation(method = "levelEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
   private BlockSoundSet gtnharch$breakSound(BlockState state, LevelReader level, Operation<BlockSoundSet> op, int type, BlockPos pos, int data) {
      return ShapeSounds.of(state, level, pos, op.call(state, level));
   }
}
