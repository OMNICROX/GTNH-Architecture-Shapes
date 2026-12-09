package gtnharch;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/** Shape sounds follow the material. Forge / NeoForge ask the block; on Fabric small mixins call this. */
public final class ShapeSounds {
   private ShapeSounds() {
   }

   public static SoundType of(BlockState state, LevelReader level, BlockPos pos, SoundType original) {
      if (level == null || pos == null || !state.is(GtnhArch.SHAPE.get())) {
         return original;
      }
      try {
         if (level.getBlockEntity(pos) instanceof ShapeBE be && be.data() != null && be.data().base() != null) {
            return be.data().base().getSoundType();
         }
      } catch (RuntimeException e) {
         // fall back to the block's own sound
      }
      return original;
   }
}
