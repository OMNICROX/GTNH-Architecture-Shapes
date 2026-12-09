package gtnharch;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.state.BlockState;

/** Block states in NBT. 26.x writes {id, properties}; older versions (and old worlds, items, commands) {Name, Properties}. */
public final class StateNbt {
   private StateNbt() {
   }

   public static BlockState read(CompoundTag tag) {
      if (!tag.contains("id") && tag.contains("Name")) {
         CompoundTag t = new CompoundTag();
         t.put("id", tag.get("Name").copy());
         if (tag.contains("Properties")) {
            t.put("properties", tag.get("Properties").copy());
         }
         tag = t;
      }
      return NbtUtils.readBlockState(BuiltInRegistries.BLOCK, tag);
   }
}
