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
import net.minecraft.client.multiplayer.ClientLevel;

/** the ticking sound while mining a shape follows its material */
@Mixin(ClientLevel.class)
public abstract class MiningSoundMixin {
   @WrapOperation(method = "playBreakingSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
   private BlockSoundSet gtnharch$hitSound(BlockState state, LevelReader level, Operation<BlockSoundSet> op, BlockPos pos, BlockState stateArg) {
      return ShapeSounds.of(state, level, pos, op.call(state, level));
   }
}
