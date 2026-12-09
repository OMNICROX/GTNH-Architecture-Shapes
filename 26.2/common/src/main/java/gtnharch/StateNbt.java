package gtnharch;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.state.BlockState;

/** Block states in NBT. This version writes {Name, Properties}; 26.3 and later write {id, properties}. Both are read. */
public final class StateNbt {
   private StateNbt() {
   }

   public static BlockState read(CompoundTag tag) {
      if (!tag.contains("Name") && tag.contains("id")) {
         CompoundTag t = new CompoundTag();
         t.put("Name", tag.get("id").copy());
         if (tag.contains("properties")) {
            t.put("Properties", tag.get("properties").copy());
         }
         tag = t;
      }
      return NbtUtils.readBlockState(BuiltInRegistries.BLOCK, tag);
   }
}
