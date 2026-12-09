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
import net.minecraft.world.entity.Entity;

/** footsteps on a shape sound like its material */
@Mixin(Entity.class)
public abstract class EntitySoundMixin {
   @WrapOperation(method = "playStepSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
   private BlockSoundSet gtnharch$stepSound(BlockState state, LevelReader level, Operation<BlockSoundSet> op, BlockPos pos, BlockState stateArg) {
      return ShapeSounds.of(state, level, pos, op.call(state, level));
   }
}
