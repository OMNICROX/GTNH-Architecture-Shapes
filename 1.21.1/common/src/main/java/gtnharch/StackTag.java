package gtnharch;

import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomData;

/**
 * The item NBT of 1.20 ("BlockEntityTag", "BlockStateTag", own keys), read from and written to 1.21's data components,
 * so the shared item code keeps working on one CompoundTag: {@link #get} gives a copy, {@link #set} stores it back.
 * BlockEntityTag = minecraft:block_entity_data (with the shape block entity's id), BlockStateTag =
 * minecraft:block_state, everything else = minecraft:custom_data.
 */
public final class StackTag {
   private StackTag() {
   }

   /** a copy of the stack's tag in the 1.20 layout, or null when it has none */
   public static CompoundTag get(ItemStack stack) {
      CompoundTag out = new CompoundTag();
      CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
      if (custom != null) {
         out.merge(custom.copyTag());
      }
      CustomData be = stack.get(DataComponents.BLOCK_ENTITY_DATA);
      if (be != null) {
         CompoundTag t = be.copyTag();
         t.remove("id");
         out.put("BlockEntityTag", t);
      }
      BlockItemStateProperties props = stack.get(DataComponents.BLOCK_STATE);
      if (props != null && !props.isEmpty()) {
         CompoundTag t = new CompoundTag();
         for (Map.Entry<String, String> e : props.properties().entrySet()) {
            t.putString(e.getKey(), e.getValue());
         }
         out.put("BlockStateTag", t);
      }
      return out.isEmpty() ? null : out;
   }

   /** the stack's tag, or a new empty one */
   public static CompoundTag getOrCreate(ItemStack stack) {
      CompoundTag t = get(stack);
      return t == null ? new CompoundTag() : t;
   }

   /** stores a tag in the 1.20 layout back into the stack's components */
   public static void set(ItemStack stack, CompoundTag tag) {
      CompoundTag rest = tag.copy();
      if (rest.contains("BlockEntityTag", Tag.TAG_COMPOUND)) {
         CompoundTag be = rest.getCompound("BlockEntityTag").copy();
         be.putString("id", GtnhArch.MODID + ":shape");
         stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(be));
         rest.remove("BlockEntityTag");
      } else {
         stack.remove(DataComponents.BLOCK_ENTITY_DATA);
      }
      if (rest.contains("BlockStateTag", Tag.TAG_COMPOUND)) {
         BlockItemStateProperties props = BlockItemStateProperties.EMPTY;
         CompoundTag st = rest.getCompound("BlockStateTag");
         java.util.Map<String, String> map = new java.util.LinkedHashMap<>();
         for (String k : st.getAllKeys()) {
            map.put(k, st.getString(k));
         }
         stack.set(DataComponents.BLOCK_STATE, new BlockItemStateProperties(map));
         rest.remove("BlockStateTag");
      } else {
         stack.remove(DataComponents.BLOCK_STATE);
      }
      if (rest.isEmpty()) {
         stack.remove(DataComponents.CUSTOM_DATA);
      } else {
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(rest));
      }
   }
}
