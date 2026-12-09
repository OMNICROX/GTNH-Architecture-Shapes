package gtnharch.compat;

import gtnharch.GtnhArch;
import gtnharch.ShapeBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * Voxy builds its LODs from a chunk's block states alone. When a chunk section with shapes is handed to Voxy, it gets
 * a copy in which every shape is its material instead (the world itself is not touched).
 */
public final class VoxyCompat {
   /** shapes swapped for their material so far (dev checks) */
   public static final java.util.concurrent.atomic.AtomicInteger SWAPPED = new java.util.concurrent.atomic.AtomicInteger();

   private static final boolean OFF = System.getenv("GTNH_ARCH_NO_LODCOMPAT") != null; // dev comparison runs

   private VoxyCompat() {
   }

   public static LevelChunkSection withMaterials(LevelChunk chunk, LevelChunkSection section) {
      try {
         if (OFF || section == null || !section.maybeHas(s -> s.is(GtnhArch.SHAPE.get()))) {
            return section;
         }
         LevelChunkSection[] sections = chunk.getSections();
         int index = -1;
         for (int i = 0; i < sections.length; i++) {
            if (sections[i] == section) {
               index = i;
               break;
            }
         }
         if (index < 0) {
            return section;
         }
         int minY = SectionPos.sectionToBlockCoord(chunk.getMinSectionY() + index);
         LevelChunkSection copy = null;
         for (BlockEntity be : chunk.getBlockEntities().values()) {
            BlockPos pos = be.getBlockPos();
            if (be instanceof ShapeBE shape && pos.getY() >= minY && pos.getY() < minY + 16 && shape.data() != null && shape.data().base() != null) {
               if (copy == null) {
                  copy = section.copy();
               }
               BlockState material = shape.data().base();
               copy.setBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, material, false);
               SWAPPED.incrementAndGet();
            }
         }
         return copy != null ? copy : section;
      } catch (RuntimeException e) {
         return section;
      }
   }
}
