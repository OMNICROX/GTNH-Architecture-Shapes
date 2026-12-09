package gtnharch;

import gtnharch.geom.Geometry;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ShapeBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty GLOW = BooleanProperty.create("glow");
   private static final Map<String, VoxelShape> SHAPES = new ConcurrentHashMap<>();

   public static final com.mojang.serialization.MapCodec<ShapeBlock> CODEC = simpleCodec(ShapeBlock::new);

   @Override
   protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   public ShapeBlock(Properties var1) {
      super(var1);
      this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, Boolean.valueOf(false)).setValue(GLOW, Boolean.valueOf(false)));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> var1) {
      var1.add(WATERLOGGED, GLOW);
   }

   @Override
   public RenderShape getRenderShape(BlockState var1) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos var1, BlockState var2) {
      return GtnhArch.SHAPE_BE.get().create(var1, var2);
   }

   private static java.lang.reflect.Constructor<?> cubeShape;
   private static boolean cubeShapeTried;

   /**
    * A shape straight from its 16 x 16 x 16 cells, the way vanilla keeps joined shapes. Joining a hundred small boxes
    * instead takes several milliseconds per shape. Null when that is not possible (the caller joins boxes then).
    */
   private static VoxelShape fromCells(gtnharch.geom.Voxels.Result r) {
      if (r == null || r.count == 0) {
         return null;
      }
      try {
         if (!cubeShapeTried) {
            cubeShapeTried = true;
            java.lang.reflect.Constructor<?> c = Class.forName("net.minecraft.world.phys.shapes.CubeVoxelShape")
               .getDeclaredConstructor(net.minecraft.world.phys.shapes.DiscreteVoxelShape.class);
            c.setAccessible(true);
            cubeShape = c;
            org.slf4j.LoggerFactory.getLogger("gtnh_arch").info("Shape outlines and collision follow the mesh in 1/16 cells");
         }
         if (cubeShape == null) {
            return null;
         }
         int n = gtnharch.geom.Voxels.N;
         net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape bits = new net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape(n, n, n);
         for (int x = 0; x < n; x++) {
            for (int y = 0; y < n; y++) {
               for (int z = 0; z < n; z++) {
                  if (r.at(x, y, z)) {
                     bits.fill(x, y, z);
                  }
               }
            }
         }
         return (VoxelShape)cubeShape.newInstance(bits);
      } catch (Throwable t) {
         cubeShape = null;
         org.slf4j.LoggerFactory.getLogger("gtnh_arch").warn("Shapes are built from joined boxes (slower): {}", t.toString());
         return null;
      }
   }

   public static VoxelShape shapeFor(ShapeData var0) {
      String var1 = var0.shape() + "/" + var0.side() + "/" + var0.turn() + "/" + var0.offX() + "/" + var0.extra();
      if (SHAPES.size() > 20000) {
         SHAPES.clear();
      }

      return SHAPES.computeIfAbsent(var1, var1x -> {
         VoxelShape cells = fromCells(gtnharch.geom.Geometry.cells(var0.shape(), var0.side(), var0.turn(), var0.offX(), var0.extra()));
         if (cells != null) {
            return cells;
         }

         VoxelShape var2 = Shapes.empty();

         for (double[] var6 : Geometry.boxes(var0.shape(), var0.side(), var0.turn(), var0.offX(), var0.extra())) {
            if (!(var6[3] - var6[0] < 1.0E-6) && !(var6[4] - var6[1] < 1.0E-6) && !(var6[5] - var6[2] < 1.0E-6)) {
               var2 = Shapes.or(var2, Shapes.box(var6[0], var6[1], var6[2], var6[3], var6[4], var6[5]));
            }
         }

         return var2.isEmpty() ? Shapes.block() : var2.optimize();
      });
   }

   @Override
   public VoxelShape getShape(BlockState var1, BlockGetter var2, BlockPos var3, CollisionContext var4) {
      return var2.getBlockEntity(var3) instanceof ShapeBE var6 ? shapeFor(var6.data()) : Shapes.block();
   }

   /** the block a shape looks like to other mods' connected textures (Forge getAppearance, Fabric FabricBlock) */
   public static BlockState appearance(BlockState var1, BlockAndTintGetter var2, BlockPos var3) {
      try {
         if (var2.getBlockEntity(var3) instanceof ShapeBE var7) {
            return var7.data().base();
         }
      } catch (RuntimeException var9) {
      }

      return var1;
   }

   @Override
   public VoxelShape getOcclusionShape(BlockState var1, BlockGetter var2, BlockPos var3) {
      return Shapes.empty();
   }

   @Override
   public boolean propagatesSkylightDown(BlockState var1, BlockGetter var2, BlockPos var3) {
      return !var1.getValue(WATERLOGGED);
   }

   @Override
   public int getLightBlock(BlockState var1, BlockGetter var2, BlockPos var3) {
      return 0;
   }

   @Override
   public boolean useShapeForLightOcclusion(BlockState var1) {
      return false;
   }

   @Override
   public float getShadeBrightness(BlockState var1, BlockGetter var2, BlockPos var3) {
      return 1.0F;
   }

   @Override
   public FluidState getFluidState(BlockState var1) {
      return var1.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(var1);
   }

   @Override
   public BlockState updateShape(BlockState var1, Direction var2, BlockState var3, LevelAccessor var4, BlockPos var5, BlockPos var6) {
      if (var1.getValue(WATERLOGGED)) {
         var4.scheduleTick(var5, Fluids.WATER, Fluids.WATER.getTickDelay(var4));
      }

      return super.updateShape(var1, var2, var3, var4, var5, var6);
   }

   /** whether any of a shape's materials (base, secondary, face panels) gives off light */
   public static boolean hasLight(ShapeData d) {
      return d.base() != null && d.base().getLightEmission() > 0 || d.sec() != null && d.sec().getLightEmission() > 0 || d.panels().light() != null;
   }

   /** after a light material left a shape: its light goes out when no light material is left on it */
   public static void lightGone(net.minecraft.world.level.Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (level.getBlockEntity(pos) instanceof ShapeBE be && state.hasProperty(GLOW) && state.getValue(GLOW) && !hasLight(be.data())) {
         level.setBlock(pos, state.setValue(GLOW, Boolean.valueOf(false)), 3);
      }
   }

   /** the material that glows, for shaders: the base, or the secondary when only that one gives off light */
   public static BlockState glowMaterial(BlockState base, BlockState sec) {
      return sec != null && (base == null || base.getLightEmission() == 0) && sec.getLightEmission() > 0 ? sec : base;
   }

   /** the material of the parts that do not glow: the base, or the secondary when the base is the light */
   public static BlockState plainMaterial(BlockState base, BlockState sec) {
      return sec != null && base != null && base.getLightEmission() > 0 && sec.getLightEmission() == 0 ? sec : base;
   }

   static boolean emitsAny(ItemStack var0) {
      if (SawbenchMenu.emitsLight(ShapeItems.baseOf(var0))) {
         return true;
      } else {
         CompoundTag var1 = StackTag.get(var0);
         if (var1 != null && var1.getCompound("BlockEntityTag").contains("Secondary", 10)) {
            BlockState var2 = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), var1.getCompound("BlockEntityTag").getCompound("Secondary"));
            return SawbenchMenu.emitsLight(var2);
         } else {
            return false;
         }
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext var1) {
      ItemStack var2 = var1.getItemInHand();
      boolean var3 = ShapeItems.glowOf(var2) && emitsAny(var2);
      return this.defaultBlockState()
         .setValue(WATERLOGGED, Boolean.valueOf(var1.getLevel().getFluidState(var1.getClickedPos()).getType() == Fluids.WATER))
         .setValue(GLOW, Boolean.valueOf(var3));
   }

   /** the sound of the shape's material (the loaders call it from their own sound hook), or null */
   public static SoundType soundOf(LevelReader var2, BlockPos var3) {
      return var2.getBlockEntity(var3) instanceof ShapeBE var6 ? var6.data().base().getSoundType() : null;
   }

   private ItemStack stackFor(ShapeBE var1) {
      return ShapeItems.fromData(var1.data(), var1.getBlockState().getValue(GLOW));
   }

   @Override
   public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader var3, BlockPos var4, BlockState var1) {
      return var3.getBlockEntity(var4) instanceof ShapeBE var7 ? this.stackFor(var7) : super.getCloneItemStack(var3, var4, var1);
   }

   /**
    * A player breaks a detail block: takes off the piece they look at instead of the whole block. Returns true when it
    * did (the block stays); the loaders call it from their break hook before the block is removed.
    */
   public static boolean breakDetailPiece(BlockState var1, Level var2, BlockPos var3, Player var4) {
      if (var2.getBlockEntity(var3) instanceof ShapeBE var7 && var7.data().shape() == 202) {
         ItemStack var9 = Detail.breakPiece(var2, var3, var7, var4);
         if (var9 != null) {
            if (!var2.isClientSide) {
               if (!var4.getAbilities().instabuild) {
                  Block.popResource(var2, var3, var9);
               }

               var2.levelEvent(2001, var3, Block.getId(var9.isEmpty() ? var1 : ShapeItems.baseOf(var9)));
               var2.getChunkSource().getLightEngine().checkBlock(var3);
            }

            return true;
         }
      }

      return false;
   }

   @Override
   public List<ItemStack> getDrops(BlockState var1, net.minecraft.world.level.storage.loot.LootParams.Builder var2) {
      BlockEntity var3 = var2.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
      return var3 instanceof ShapeBE var4 ? List.of(this.stackFor(var4)) : List.of();
   }
}
