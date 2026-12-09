package gtnharch.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gtnharch.ShapeSounds;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** placing a shape sounds like its material (sound, volume and pitch all come from the sound set) */
@Mixin(BlockItem.class)
public abstract class BlockItemSoundMixin {
   @WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
   private BlockSoundSet gtnharch$placeSound(BlockState state, LevelReader level, Operation<BlockSoundSet> op, BlockPlaceContext ctx) {
      return ShapeSounds.of(state, level, ctx.getClickedPos(), op.call(state, level));
   }
}
