package gtnharch;

import gtnharch.geom.CarpGen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

public class ShapeBE extends BlockEntity {
   private volatile ShapeData data = new ShapeData(0, 0, 0, 0, 0, Blocks.f_50069_.m_49966_(), null, "");

   public ShapeBE(BlockPos var1, BlockState var2) {
      super(GtnhArch.SHAPE_BE.get(), var1, var2);
   }

   public ShapeData data() {
      return this.data;
   }

   public void setData(ShapeData var1) {
      this.data = var1;
      this.m_6596_();
      if (this.f_58857_ != null) {
         this.f_58857_.m_7260_(this.f_58858_, this.m_58900_(), this.m_58900_(), 3);
      }
   }

   @Override
   public void m_142466_(CompoundTag var1) {
      super.m_142466_(var1);
      BlockState var2 = readState(var1, "Base");
      if (var2 == null) {
         var2 = Blocks.f_50069_.m_49966_();
      }

      BlockState var3 = readState(var1, "Secondary");
      String var4 = "";
      if (var1.m_128425_("Boxes", 11)) {
         int[] var5 = var1.m_128465_("Boxes");
         StringBuilder var6 = new StringBuilder();

         for (int var7 = 0; var7 < var5.length; var7++) {
            if (var7 > 0) {
               var6.append(',');
            }

            var6.append(var5[var7]);
         }

         var4 = var6.toString();
      } else if (var1.m_128441_("Data")) {
         var4 = Integer.toString(var1.m_128451_("Data"));
      }

      this.data = new ShapeData(
         var1.m_128451_("Shape"), var1.m_128445_("side"), var1.m_128445_("turn"), var1.m_128445_("offsetX"), var1.m_128451_("Disconnected"), var2, var3, var4,
         Panels.read(var1)
      );
      if (this.f_58857_ != null && this.f_58857_.f_46443_) {
         this.requestModelDataUpdate();
         this.f_58857_.m_7260_(this.f_58858_, this.m_58900_(), this.m_58900_(), 8);
      }

   }

   private static BlockState readState(CompoundTag var0, String var1) {
      if (!var0.m_128425_(var1, 10)) {
         return null;
      } else {
         BlockState var2 = NbtUtils.m_247651_(BuiltInRegistries.f_256975_.m_255303_(), var0.m_128469_(var1));
         return var2.m_60795_() ? null : var2;
      }
   }

   @Override
   protected void m_183515_(CompoundTag var1) {
      super.m_183515_(var1);
      ShapeData var2 = this.data;
      var1.m_128405_("Shape", var2.shape());
      var1.m_128344_("side", (byte)var2.side());
      var1.m_128344_("turn", (byte)var2.turn());
      if (var2.offX() != 0) {
         var1.m_128344_("offsetX", (byte)var2.offX());
      }

      if (var2.disc() != 0) {
         var1.m_128405_("Disconnected", var2.disc());
      }

      var1.m_128365_("Base", NbtUtils.m_129202_(var2.base()));
      if (var2.sec() != null) {
         var1.m_128365_("Secondary", NbtUtils.m_129202_(var2.sec()));
      }

      var2.panels().write(var1);
      if (var2.shape() == 202) {
         var1.m_128385_("Boxes", CarpGen.parse(var2.extra()));
      } else if (var2.shape() >= 200 && !var2.extra().isEmpty()) {
         var1.m_128405_("Data", CarpGen.parse(var2.extra())[0]);
      }
   }

   @Override
   public CompoundTag m_5995_() {
      return this.m_187482_();
   }

   // BlockEntity.getUpdatePacket: this source uses SRG names, so it must be spelled m_58483_ or the server never sends
   // a shape's data to clients after a change (new shapes then show as stone until the chunk reloads)
   @Override
   public ClientboundBlockEntityDataPacket m_58483_() {
      return ClientboundBlockEntityDataPacket.m_195640_(this);
   }


   @Override
   public void onDataPacket(Connection var1, ClientboundBlockEntityDataPacket var2) {
      if (var2.m_131708_() != null) {
         this.m_142466_(var2.m_131708_());
      }
   }

   @Override
   public void onLoad() {
      super.onLoad();
      if (this.f_58857_ != null && this.f_58857_.f_46443_) {
         this.requestModelDataUpdate();
      }
   }

   @Override
   public ModelData getModelData() {
      return ModelData.builder().with(ShapeData.PROP, this.data).build();
   }
}
