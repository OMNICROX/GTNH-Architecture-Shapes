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
      public void m_6596_() {
         super.m_6596_();
         SawbenchBE.this.m_6596_();
      }
   };
   public int page = 0;
   public final int[] slots = new int[ShapeTable.PAGES.length + 1];
   public final ContainerData data = new ContainerData() {
      @Override
      public int m_6413_(int var1) {
         return var1 == 0 ? SawbenchBE.this.page : SawbenchBE.this.slots[Math.max(0, Math.min(SawbenchBE.this.page, SawbenchBE.this.slots.length - 1))];
      }

      @Override
      public void m_8050_(int var1, int var2) {
         if (var1 == 0) {
            SawbenchBE.this.page = var2;
         } else {
            SawbenchBE.this.slots[Math.max(0, Math.min(SawbenchBE.this.page, SawbenchBE.this.slots.length - 1))] = var2;
         }
      }

      @Override
      public int m_6499_() {
         return 2;
      }
   };

   public SawbenchBE(BlockPos var1, BlockState var2) {
      super(GtnhArch.SAWBENCH_BE.get(), var1, var2);
   }

   @Override
   public void m_142466_(CompoundTag var1) {
      super.m_142466_(var1);
      NonNullList var2 = NonNullList.m_122780_(1, ItemStack.f_41583_);
      ContainerHelper.m_18980_(var1, var2);
      this.material.m_6836_(0, (ItemStack)var2.get(0));
      this.page = Math.max(0, Math.min(var1.m_128451_("Page"), ShapeTable.PAGES.length));
      int[] var3 = var1.m_128465_("Slots");

      for (int var4 = 0; var4 < this.slots.length; var4++) {
         this.slots[var4] = var4 < var3.length
               && var3[var4] >= 0
               && var3[var4] < (var4 < ShapeTable.PAGES.length ? ShapeTable.PAGES[var4].length : Detail.ENTRIES.length)
            ? var3[var4]
            : 0;
      }
   }

   @Override
   protected void m_183515_(CompoundTag var1) {
      super.m_183515_(var1);
      NonNullList var2 = NonNullList.m_122780_(1, this.material.m_8020_(0));
      ContainerHelper.m_18973_(var1, var2);
      var1.m_128405_("Page", this.page);
      var1.m_128385_("Slots", this.slots);
   }

   @Override
   public Component m_5446_() {
      return Component.m_237115_("block.gtnh_arch.sawbench");
   }

   @Override
   public AbstractContainerMenu m_7208_(int var1, Inventory var2, Player var3) {
      return new SawbenchMenu(var1, var2, this);
   }
}
