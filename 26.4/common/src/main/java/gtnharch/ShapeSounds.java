package gtnharch;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

/** Shape sounds follow the material. NeoForge asks the block; on Fabric small mixins call this. */
public final class ShapeSounds {
   private ShapeSounds() {
   }

   public static BlockSoundSet of(BlockState state, LevelReader level, BlockPos pos, BlockSoundSet original) {
      if (level == null || pos == null || !state.is(GtnhArch.SHAPE.get())) {
         return original;
      }
      try {
         if (level.getBlockEntity(pos) instanceof ShapeBE be && be.data() != null && be.data().base() != null) {
            return be.data().base().getSounds(level);
         }
      } catch (RuntimeException e) {
         // fall back to the block's own sound
      }
      return original;
   }
}
