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
      net.minecraft.world.item.component.TypedEntityData<?> be = stack.get(DataComponents.BLOCK_ENTITY_DATA);
      if (be != null) {
         out.put("BlockEntityTag", be.copyTagWithoutId());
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
      if (rest.contains("BlockEntityTag")) {
         CompoundTag be = rest.getCompoundOrEmpty("BlockEntityTag").copy();
         be.remove("id");
         stack.set(DataComponents.BLOCK_ENTITY_DATA,
            net.minecraft.world.item.component.TypedEntityData.<net.minecraft.world.level.block.entity.BlockEntityType<?>>of(GtnhArch.SHAPE_BE.get(), be));
         rest.remove("BlockEntityTag");
      } else {
         stack.remove(DataComponents.BLOCK_ENTITY_DATA);
      }
      if (rest.contains("BlockStateTag")) {
         BlockItemStateProperties props = BlockItemStateProperties.EMPTY;
         CompoundTag st = rest.getCompoundOrEmpty("BlockStateTag");
         java.util.Map<String, String> map = new java.util.LinkedHashMap<>();
         for (String k : st.keySet()) {
            map.put(k, st.getStringOr(k, ""));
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
