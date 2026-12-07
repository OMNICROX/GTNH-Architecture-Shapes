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
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.f_61362_;
   public static final BooleanProperty GLOW = BooleanProperty.m_61465_("glow");
   private static final Map<String, VoxelShape> SHAPES = new ConcurrentHashMap<>();

   public ShapeBlock(Properties var1) {
      super(var1);
      this.m_49959_(this.f_49792_.m_61090_().m_61124_(WATERLOGGED, Boolean.valueOf(false)).m_61124_(GLOW, Boolean.valueOf(false)));
   }

   @Override
   protected void m_7926_(Builder<Block, BlockState> var1) {
      var1.m_61104_(WATERLOGGED, GLOW);
   }

   @Override
   public RenderShape m_7514_(BlockState var1) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity m_142194_(BlockPos var1, BlockState var2) {
      return new ShapeBE(var1, var2);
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
                     bits.m_142703_(x, y, z);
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

         VoxelShape var2 = Shapes.m_83040_();

         for (double[] var6 : Geometry.boxes(var0.shape(), var0.side(), var0.turn(), var0.offX(), var0.extra())) {
            if (!(var6[3] - var6[0] < 1.0E-6) && !(var6[4] - var6[1] < 1.0E-6) && !(var6[5] - var6[2] < 1.0E-6)) {
               var2 = Shapes.m_83110_(var2, Shapes.m_83048_(var6[0], var6[1], var6[2], var6[3], var6[4], var6[5]));
            }
         }

         return var2.m_83281_() ? Shapes.m_83144_() : var2.m_83296_();
      });
   }

   @Override
   public VoxelShape m_5940_(BlockState var1, BlockGetter var2, BlockPos var3, CollisionContext var4) {
      return var2.m_7702_(var3) instanceof ShapeBE var6 ? shapeFor(var6.data()) : Shapes.m_83144_();
   }

   @Override
   public BlockState getAppearance(BlockState var1, BlockAndTintGetter var2, BlockPos var3, Direction var4, BlockState var5, BlockPos var6) {
      try {
         if (var2.m_7702_(var3) instanceof ShapeBE var7) {
            return var7.data().base();
         }
      } catch (RuntimeException var9) {
      }

      return var1;
   }

   @Override
   public VoxelShape m_7952_(BlockState var1, BlockGetter var2, BlockPos var3) {
      return Shapes.m_83040_();
   }

   @Override
   public boolean m_7420_(BlockState var1, BlockGetter var2, BlockPos var3) {
      return !var1.m_61143_(WATERLOGGED);
   }

   @Override
   public int m_7753_(BlockState var1, BlockGetter var2, BlockPos var3) {
      return 0;
   }

   @Override
   public boolean m_7923_(BlockState var1) {
      return false;
   }

   @Override
   public float m_7749_(BlockState var1, BlockGetter var2, BlockPos var3) {
      return 1.0F;
   }

   @Override
   public FluidState m_5888_(BlockState var1) {
      return var1.m_61143_(WATERLOGGED) ? Fluids.f_76193_.m_76068_(false) : super.m_5888_(var1);
   }

   @Override
   public BlockState m_7417_(BlockState var1, Direction var2, BlockState var3, LevelAccessor var4, BlockPos var5, BlockPos var6) {
      if (var1.m_61143_(WATERLOGGED)) {
         var4.m_186469_(var5, Fluids.f_76193_, Fluids.f_76193_.m_6718_(var4));
      }

      return super.m_7417_(var1, var2, var3, var4, var5, var6);
   }

   /** whether any of a shape's materials (base, secondary, face panels) gives off light */
   public static boolean hasLight(ShapeData d) {
      return d.base() != null && d.base().m_60791_() > 0 || d.sec() != null && d.sec().m_60791_() > 0 || d.panels().light() != null;
   }

   /** after a light material left a shape: its light goes out when no light material is left on it */
   public static void lightGone(net.minecraft.world.level.Level level, BlockPos pos) {
      BlockState state = level.m_8055_(pos);
      if (level.m_7702_(pos) instanceof ShapeBE be && state.m_61138_(GLOW) && state.m_61143_(GLOW) && !hasLight(be.data())) {
         level.m_7731_(pos, state.m_61124_(GLOW, Boolean.valueOf(false)), 3);
      }
   }

   /** the material that glows, for shaders: the base, or the secondary when only that one gives off light */
   public static BlockState glowMaterial(BlockState base, BlockState sec) {
      return sec != null && (base == null || base.m_60791_() == 0) && sec.m_60791_() > 0 ? sec : base;
   }

   /** the material of the parts that do not glow: the base, or the secondary when the base is the light */
   public static BlockState plainMaterial(BlockState base, BlockState sec) {
      return sec != null && base != null && base.m_60791_() > 0 && sec.m_60791_() == 0 ? sec : base;
   }

   static boolean emitsAny(ItemStack var0) {
      if (SawbenchMenu.emitsLight(ShapeItems.baseOf(var0))) {
         return true;
      } else {
         CompoundTag var1 = var0.m_41783_();
         if (var1 != null && var1.m_128469_("BlockEntityTag").m_128425_("Secondary", 10)) {
            BlockState var2 = NbtUtils.m_247651_(BuiltInRegistries.f_256975_.m_255303_(), var1.m_128469_("BlockEntityTag").m_128469_("Secondary"));
            return SawbenchMenu.emitsLight(var2);
         } else {
            return false;
         }
      }
   }

   @Override
   public BlockState m_5573_(BlockPlaceContext var1) {
      ItemStack var2 = var1.m_43722_();
      boolean var3 = ShapeItems.glowOf(var2) && emitsAny(var2);
      return this.m_49966_()
         .m_61124_(WATERLOGGED, Boolean.valueOf(var1.m_43725_().m_6425_(var1.m_8083_()).m_76152_() == Fluids.f_76193_))
         .m_61124_(GLOW, Boolean.valueOf(var3));
   }

   @Override
   public SoundType getSoundType(BlockState var1, LevelReader var2, BlockPos var3, Entity var4) {
      return var2.m_7702_(var3) instanceof ShapeBE var6 ? var6.data().base().m_60827_() : super.getSoundType(var1, var2, var3, var4);
   }

   private ItemStack stackFor(ShapeBE var1) {
      return ShapeItems.fromData(var1.data(), var1.m_58900_().m_61143_(GLOW));
   }

   @Override
   public ItemStack getCloneItemStack(BlockState var1, HitResult var2, BlockGetter var3, BlockPos var4, Player var5) {
      return var3.m_7702_(var4) instanceof ShapeBE var7 ? this.stackFor(var7) : super.getCloneItemStack(var1, var2, var3, var4, var5);
   }

   @Override
   public boolean onDestroyedByPlayer(BlockState var1, Level var2, BlockPos var3, Player var4, boolean var5, FluidState var6) {
      if (var2.m_7702_(var3) instanceof ShapeBE var7 && var7.data().shape() == 202) {
         ItemStack var9 = Detail.breakPiece(var2, var3, var7, var4);
         if (var9 != null) {
            if (!var2.f_46443_) {
               if (!var4.m_150110_().f_35937_) {
                  Block.m_49840_(var2, var3, var9);
               }

               var2.m_46796_(2001, var3, Block.m_49956_(var9.m_41619_() ? var1 : ShapeItems.baseOf(var9)));
               var2.m_7726_().m_7827_().m_7174_(var3);
            }

            return false;
         }
      }

      return super.onDestroyedByPlayer(var1, var2, var3, var4, var5, var6);
   }

   @Override
   public List<ItemStack> m_49635_(BlockState var1, net.minecraft.world.level.storage.loot.LootParams.Builder var2) {
      BlockEntity var3 = var2.m_287159_(LootContextParams.f_81462_);
      return var3 instanceof ShapeBE var4 ? List.of(this.stackFor(var4)) : List.of();
   }
}
