package gtnharch;

import gtnharch.geom.CarpGen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ShapeBE extends BlockEntity {
   private volatile ShapeData data = new ShapeData(0, 0, 0, 0, 0, Blocks.STONE.defaultBlockState(), null, "");

   public ShapeBE(BlockPos var1, BlockState var2) {
      this(GtnhArch.SHAPE_BE.get(), var1, var2);
   }

   /** for a loader's own subclass registered under the same type */
   protected ShapeBE(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos var1, BlockState var2) {
      super(type, var1, var2);
   }

   @Override
   public void setLevel(net.minecraft.world.level.Level level) {
      super.setLevel(level);
      LodMaterials.update(this);
   }

   @Override
   public void setRemoved() {
      LodMaterials.remove(this);
      super.setRemoved();
   }

   @Override
   public void clearRemoved() {
      super.clearRemoved();
      LodMaterials.update(this);
   }

   public ShapeData data() {
      return this.data;
   }

   public void setData(ShapeData var1) {
      this.data = var1;
      LodMaterials.update(this);
      this.setChanged();
      if (this.level != null) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }
   }

   @Override
   protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
      super.loadAdditional(input);
      CompoundTag var1 = ValueBridge.read(input, "i:Shape", "b:side", "b:turn", "b:offsetX", "i:Disconnected", "c:Base", "c:Secondary",
         "c:Panels", "a:Boxes", "i:Data");
      BlockState var2 = readState(var1, "Base");
      if (var2 == null) {
         var2 = Blocks.STONE.defaultBlockState();
      }

      BlockState var3 = readState(var1, "Secondary");
      String var4 = "";
      if (var1.contains("Boxes")) {
         int[] var5 = var1.getIntArray("Boxes").orElse(new int[0]);
         StringBuilder var6 = new StringBuilder();

         for (int var7 = 0; var7 < var5.length; var7++) {
            if (var7 > 0) {
               var6.append(',');
            }

            var6.append(var5[var7]);
         }

         var4 = var6.toString();
      } else if (var1.contains("Data")) {
         var4 = Integer.toString(var1.getIntOr("Data", 0));
      }

      this.data = new ShapeData(
         var1.getIntOr("Shape", 0), var1.getByteOr("side", (byte) 0), var1.getByteOr("turn", (byte) 0), var1.getByteOr("offsetX", (byte) 0), var1.getIntOr("Disconnected", 0), var2, var3, var4,
         Panels.read(var1)
      );
      if (this.level != null && this.level.isClientSide()) {
         gtnharch.platform.Platform.get().shapeDataChanged(this);
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 8);
      }

      LodMaterials.update(this);
   }

   private static BlockState readState(CompoundTag var0, String var1) {
      if (!var0.contains(var1)) {
         return null;
      } else {
         BlockState var2 = StateNbt.read(var0.getCompoundOrEmpty(var1));
         return var2.isAir() ? null : var2;
      }
   }

   @Override
   protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
      super.saveAdditional(output);
      CompoundTag var1 = new CompoundTag();
      ShapeData var2 = this.data;
      var1.putInt("Shape", var2.shape());
      var1.putByte("side", (byte)var2.side());
      var1.putByte("turn", (byte)var2.turn());
      if (var2.offX() != 0) {
         var1.putByte("offsetX", (byte)var2.offX());
      }

      if (var2.disc() != 0) {
         var1.putInt("Disconnected", var2.disc());
      }

      var1.put("Base", NbtUtils.writeBlockState(var2.base()));
      if (var2.sec() != null) {
         var1.put("Secondary", NbtUtils.writeBlockState(var2.sec()));
      }

      var2.panels().write(var1);
      if (var2.shape() == 202) {
         var1.putIntArray("Boxes", CarpGen.parse(var2.extra()));
      } else if (var2.shape() >= 200 && !var2.extra().isEmpty()) {
         var1.putInt("Data", CarpGen.parse(var2.extra())[0]);
      }
      ValueBridge.write(output, var1);
   }

   @Override
   public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   // BlockEntity.getUpdatePacket: this source uses SRG names, so it must be spelled getUpdatePacket or the server never sends
   // a shape's data to clients after a change (new shapes then show as stone until the chunk reloads)
   @Override
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
