package gtnharch;

import gtnharch.geom.ObjModel;
import gtnharch.geom.T3;
import gtnharch.geom.V3;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;

public class SawbenchBlock extends BaseEntityBlock {
   public static final DirectionProperty FACING = BlockStateProperties.f_61374_;
   private static final Map<Direction, VoxelShape> SHAPES = new ConcurrentHashMap<>();

   public SawbenchBlock(Properties var1) {
      super(var1);
      this.m_49959_(this.f_49792_.m_61090_().m_61124_(FACING, Direction.NORTH));
   }

   @Override
   protected void m_7926_(Builder<Block, BlockState> var1) {
      var1.m_61104_(FACING);
   }

   @Override
   public RenderShape m_7514_(BlockState var1) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity m_142194_(BlockPos var1, BlockState var2) {
      return new SawbenchBE(var1, var2);
   }

   @Override
   public BlockState m_5573_(BlockPlaceContext var1) {
      return this.m_49966_().m_61124_(FACING, var1.m_8125_().m_122424_());
   }

   public static int turn(Direction var0) {
      return switch (var0) {
         case WEST -> 1;
         case SOUTH -> 2;
         case EAST -> 3;
         default -> 0;
      };
   }

   @Override
   public VoxelShape m_5940_(BlockState var1, BlockGetter var2, BlockPos var3, CollisionContext var4) {
      return SHAPES.computeIfAbsent(
         var1.m_61143_(FACING),
         var0 -> {
            T3 var1x = T3.of(0, turn(var0), 0.0);
            VoxelShape var2x = Shapes.m_83040_();

            for (double[] var6 : ObjModel.get("sawbench").boxesOrBounds()) {
               V3 var7 = var1x.p(var6[0], var6[1], var6[2]);
               V3 var8 = var1x.p(var6[3], var6[4], var6[5]);
               var2x = Shapes.m_83110_(
                  var2x,
                  Shapes.m_83048_(
                     cl(Math.min(var7.x, var8.x)),
                     cl(Math.min(var7.y, var8.y)),
                     cl(Math.min(var7.z, var8.z)),
                     cl(Math.max(var7.x, var8.x)),
                     cl(Math.max(var7.y, var8.y)),
                     cl(Math.max(var7.z, var8.z))
                  )
               );
            }

            return var2x.m_83281_() ? Shapes.m_83144_() : var2x.m_83296_();
         }
      );
   }

   static double cl(double var0) {
      return Math.max(0.0, Math.min(1.0, var0));
   }

   @Override
   public InteractionResult m_6227_(BlockState var1, Level var2, BlockPos var3, Player var4, InteractionHand var5, BlockHitResult var6) {
      if (!var2.f_46443_ && var2.m_7702_(var3) instanceof SawbenchBE var7 && var4 instanceof ServerPlayer var8) {
         NetworkHooks.openScreen(var8, var7, var3);
      }

      return InteractionResult.m_19078_(var2.f_46443_);
   }

   @Override
   public void m_6810_(BlockState var1, Level var2, BlockPos var3, BlockState var4, boolean var5) {
      if (!var1.m_60713_(var4.m_60734_()) && var2.m_7702_(var3) instanceof SawbenchBE var6) {
         Containers.m_19002_(var2, var3, var6.material);
      }

      super.m_6810_(var1, var2, var3, var4, var5);
   }
}
