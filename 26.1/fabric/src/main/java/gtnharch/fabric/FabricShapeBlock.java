package gtnharch.fabric;

import gtnharch.ShapeBlock;
import net.fabricmc.fabric.api.block.v1.FabricBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.block.state.BlockState;

/** The shape block with Fabric's appearance hook (other mods' connected textures see the shape's material). */
public class FabricShapeBlock extends ShapeBlock implements FabricBlock {
   public FabricShapeBlock(Properties properties) {
      super(properties);
   }

   @Override
   public BlockState getAppearance(BlockState state, BlockAndLightGetter level, BlockPos pos, Direction side, BlockState sourceState, BlockPos sourcePos) {
      return ShapeBlock.appearance(state, level, pos);
   }
}
