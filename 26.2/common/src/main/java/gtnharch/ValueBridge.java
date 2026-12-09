package gtnharch;

import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 26.x block entities save through ValueInput / ValueOutput instead of a CompoundTag. The shared code keeps building
 * and reading a flat CompoundTag (ints, bytes, int arrays, strings, compounds); this moves it across.
 */
public final class ValueBridge {
   private ValueBridge() {
   }

   public static void write(ValueOutput out, CompoundTag tag) {
      for (String key : tag.keySet()) {
         Tag t = tag.get(key);
         if (t instanceof IntTag i) {
            out.putInt(key, i.value());
         } else if (t instanceof ByteTag b) {
            out.putByte(key, b.value());
         } else if (t instanceof IntArrayTag a) {
            out.putIntArray(key, a.getAsIntArray());
         } else if (t instanceof StringTag s) {
            out.putString(key, s.value());
         } else if (t instanceof CompoundTag c) {
            out.store(key, CompoundTag.CODEC, c);
         }
      }
   }

   /** the listed keys, each read as the given kind: 'i' int, 'b' byte, 'a' int array, 's' string, 'c' compound */
   public static CompoundTag read(ValueInput in, String... keysAndKinds) {
      CompoundTag tag = new CompoundTag();
      for (String spec : keysAndKinds) {
         char kind = spec.charAt(0);
         String key = spec.substring(2);
         switch (kind) {
            case 'i' -> in.getInt(key).ifPresent(v -> tag.putInt(key, v));
            case 'b' -> {
               byte v = in.getByteOr(key, Byte.MIN_VALUE);
               if (v != Byte.MIN_VALUE) {
                  tag.putByte(key, v);
               }
            }
            case 'a' -> in.getIntArray(key).ifPresent(v -> tag.putIntArray(key, v));
            case 's' -> in.getString(key).ifPresent(v -> tag.putString(key, v));
            case 'c' -> in.read(key, CompoundTag.CODEC).ifPresent(v -> tag.put(key, v));
            default -> throw new IllegalArgumentException(spec);
         }
      }
      return tag;
   }
}
