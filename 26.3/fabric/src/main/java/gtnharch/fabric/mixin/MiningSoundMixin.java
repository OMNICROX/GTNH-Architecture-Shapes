package gtnharch.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnharch.ShapeSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.multiplayer.ClientLevel;

/** the ticking sound while mining a shape follows its material */
@Mixin(ClientLevel.class)
public abstract class MiningSoundMixin {
   @WrapOperation(method = "playBreakingSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
   private SoundType gtnharch$hitSound(BlockState state, Operation<SoundType> op, BlockPos pos, BlockState stateArg) {
      return ShapeSounds.of(state, (ClientLevel)(Object)this, pos, op.call(state));
   }
}
