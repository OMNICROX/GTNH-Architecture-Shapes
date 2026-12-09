package gtnharch.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnharch.ShapeSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.Direction;

/** the ticking sound while mining a shape follows its material */
@Mixin(MultiPlayerGameMode.class)
public abstract class MiningSoundMixin {
   @WrapOperation(method = "continueDestroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
   private SoundType gtnharch$hitSound(BlockState state, Operation<SoundType> op, BlockPos pos, Direction side) {
      return ShapeSounds.of(state, net.minecraft.client.Minecraft.getInstance().level, pos, op.call(state));
   }
}
