package gtnharch.neoforge;

import gtnharch.GtnhArch;
import gtnharch.ShapeBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** The shape block entity on NeoForge (the model reads the block entity directly). */
public class NeoShapeBE extends ShapeBE {
   public NeoShapeBE(BlockPos pos, BlockState state) {
      super(GtnhArch.SHAPE_BE.get(), pos, state);
   }
}
