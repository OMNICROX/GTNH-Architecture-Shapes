package gtnharch;

import gtnharch.geom.ShapeTable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SawbenchBE extends BlockEntity implements MenuProvider {
   public final SimpleContainer material = new SimpleContainer(1) {
      @Override
      public void setChanged() {
         super.setChanged();
         SawbenchBE.this.setChanged();
      }
   };
   public int page = 0;
   public final int[] slots = new int[ShapeTable.PAGES.length + 1];
   public final ContainerData data = new ContainerData() {
      @Override
      public int get(int var1) {
         return var1 == 0 ? SawbenchBE.this.page : SawbenchBE.this.slots[Math.max(0, Math.min(SawbenchBE.this.page, SawbenchBE.this.slots.length - 1))];
      }

      @Override
      public void set(int var1, int var2) {
         if (var1 == 0) {
            SawbenchBE.this.page = var2;
         } else {
            SawbenchBE.this.slots[Math.max(0, Math.min(SawbenchBE.this.page, SawbenchBE.this.slots.length - 1))] = var2;
         }
      }

      @Override
      public int getCount() {
         return 2;
      }
   };

   public SawbenchBE(BlockPos var1, BlockState var2) {
      super(GtnhArch.SAWBENCH_BE.get(), var1, var2);
   }

   @Override
   protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
      super.loadAdditional(input);
      NonNullList var2 = NonNullList.withSize(1, ItemStack.EMPTY);
      ContainerHelper.loadAllItems(input, var2);
      CompoundTag var1 = ValueBridge.read(input, "i:Page", "a:Slots");
      this.material.setItem(0, (ItemStack)var2.get(0));
      this.page = Math.max(0, Math.min(var1.getIntOr("Page", 0), ShapeTable.PAGES.length));
      int[] var3 = var1.getIntArray("Slots").orElse(new int[0]);

      for (int var4 = 0; var4 < this.slots.length; var4++) {
         this.slots[var4] = var4 < var3.length
               && var3[var4] >= 0
               && var3[var4] < (var4 < ShapeTable.PAGES.length ? ShapeTable.PAGES[var4].length : Detail.ENTRIES.length)
            ? var3[var4]
            : 0;
      }
   }

   @Override
   protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
      super.saveAdditional(output);
      NonNullList var2 = NonNullList.withSize(1, this.material.getItem(0));
      ContainerHelper.saveAllItems(output, var2);
      output.putInt("Page", this.page);
      output.putIntArray("Slots", this.slots);
   }

   @Override
   public Component getDisplayName() {
      return Component.translatable("block.gtnh_arch.sawbench");
   }

   @Override
   public AbstractContainerMenu createMenu(int var1, Inventory var2, Player var3) {
      return new SawbenchMenu(var1, var2, this);
   }

   /** the material in the input slot drops when the sawbench is broken */
   @Override
   public void preRemoveSideEffects(BlockPos pos, BlockState state) {
      if (this.level != null) {
         net.minecraft.world.Containers.dropContents(this.level, pos, this.material);
      }
   }
}
