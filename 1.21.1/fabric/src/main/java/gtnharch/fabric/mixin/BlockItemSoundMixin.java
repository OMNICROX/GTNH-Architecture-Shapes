package gtnharch.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnharch.ShapeSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;

/** placing a shape sounds like its material */
@Mixin(BlockItem.class)
public abstract class BlockItemSoundMixin {
   @WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
   private SoundType gtnharch$placeVolume(BlockState state, Operation<SoundType> op, BlockPlaceContext ctx) {
      return ShapeSounds.of(state, ctx.getLevel(), ctx.getClickedPos(), op.call(state));
   }

   @WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BlockItem;getPlaceSound(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/sounds/SoundEvent;"))
   private SoundEvent gtnharch$placeSound(BlockItem item, BlockState state, Operation<SoundEvent> op, BlockPlaceContext ctx) {
      SoundEvent original = op.call(item, state);
      SoundType material = ShapeSounds.of(state, ctx.getLevel(), ctx.getClickedPos(), null);
      return material != null ? material.getPlaceSound() : original;
   }
}
