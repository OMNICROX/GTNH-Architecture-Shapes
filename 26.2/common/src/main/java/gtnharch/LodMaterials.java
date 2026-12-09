package gtnharch;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The material of every loaded shape, by level and position, readable from any thread. Far-distance renderers
 * (Distant Horizons, Voxy...) only see the shape block itself; they ask here what to draw in its place.
 */
public final class LodMaterials {
   private static final Map<Level, Map<Long, BlockState>> BY_LEVEL = Collections.synchronizedMap(new WeakHashMap<>());

   private LodMaterials() {
   }

   /** call when a shape block entity is placed in a level, loaded or its data changes */
   public static void update(ShapeBE be) {
      Level level = be.getLevel();
      if (level == null) {
         return;
      }
      ShapeData d = be.data();
      if (d == null || d.base() == null) {
         remove(be);
         return;
      }
      BY_LEVEL.computeIfAbsent(level, l -> new ConcurrentHashMap<>()).put(be.getBlockPos().asLong(), d.base());
   }

   public static void remove(ShapeBE be) {
      Level level = be.getLevel();
      if (level != null) {
         Map<Long, BlockState> m = BY_LEVEL.get(level);
         if (m != null) {
            m.remove(be.getBlockPos().asLong());
         }
      }
   }

   /** the material a shape at this position shows, or null; level is the Minecraft level object */
   public static BlockState get(Object level, int x, int y, int z) {
      Map<Long, BlockState> m = BY_LEVEL.get(level);
      return m == null ? null : m.get(BlockPos.asLong(x, y, z));
   }
}
