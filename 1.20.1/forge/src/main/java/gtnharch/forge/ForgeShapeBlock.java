package gtnharch.forge;

import gtnharch.ShapeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/** The shape block with Forge's position-aware hooks. */
public class ForgeShapeBlock extends ShapeBlock {
   public ForgeShapeBlock(Properties properties) {
      super(properties);
   }

   @Override
   public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, BlockState queryState, BlockPos queryPos) {
      return ShapeBlock.appearance(state, level, pos);
   }

   @Override
   public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
      SoundType sound = ShapeBlock.soundOf(level, pos);
      return sound != null ? sound : super.getSoundType(state, level, pos, entity);
   }

   @Override
   public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
      return !ShapeBlock.breakDetailPiece(state, level, pos, player) && super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
   }
}
