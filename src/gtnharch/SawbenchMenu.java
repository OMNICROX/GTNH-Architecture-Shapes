package gtnharch;

import gtnharch.geom.ShapeTable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.AbstractGlassBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;

public class SawbenchMenu extends AbstractContainerMenu {
   public static final int W = 242;
   public static final int H = 224;
   public static final int PAGE_BUTTON = 64;
   final Container material;
   final ResultContainer result = new ResultContainer();
   final ContainerData data;
   final SawbenchBE be;
   final Player player;

   public SawbenchMenu(int var1, Inventory var2, FriendlyByteBuf var3) {
      this(var1, var2, new SimpleContainer(1), new SimpleContainerData(2), null);
      var3.m_130135_();
   }

   public SawbenchMenu(int var1, Inventory var2, SawbenchBE var3) {
      this(var1, var2, var3.material, var3.data, var3);
   }

   SawbenchMenu(int var1, Inventory var2, final Container var3, ContainerData var4, SawbenchBE var5) {
      super(GtnhArch.SAWBENCH_MENU.get(), var1);
      this.material = var3;
      this.data = var4;
      this.be = var5;
      this.player = var2.f_35978_;
      this.m_38897_(new Slot(var3, 0, 12, 19) {
         @Override
         public void m_6654_() {
            super.m_6654_();
            SawbenchMenu.this.m_6199_(var3);
         }
      });
      this.m_38897_(new Slot(this.result, 0, 12, 57) {
         @Override
         public boolean m_5857_(ItemStack var1) {
            return false;
         }

         @Override
         public void m_142406_(Player var1, ItemStack var2) {
            var3.m_7407_(0, SawbenchMenu.this.materialMultiple());
            SawbenchMenu.this.updateResult();
            super.m_142406_(var1, var2);
         }

         @Override
         public boolean m_8010_(Player var1) {
            return !this.m_7993_().m_41619_();
         }
      });

      for (int var6 = 0; var6 < 3; var6++) {
         for (int var7 = 0; var7 < 9; var7++) {
            this.m_38897_(new Slot(var2, var7 + var6 * 9 + 9, 8 + var7 * 18, 143 + var6 * 18));
         }
      }

      for (int var8 = 0; var8 < 9; var8++) {
         this.m_38897_(new Slot(var2, var8, 8 + var8 * 18, 200));
      }

      this.m_38884_(var4);
      this.updateResult();
   }

   public int page() {
      return this.data.m_6413_(0);
   }

   public int slotInPage() {
      return this.data.m_6413_(1);
   }

   public boolean isDetail() {
      return this.page() == Detail.PAGE;
   }

   public int detailCode() {
      int var1 = this.slotInPage();
      return this.isDetail() && var1 >= 0 && var1 < Detail.ENTRIES.length ? Detail.ENTRIES[var1] : -1;
   }

   public int selectedShape() {
      int var1 = this.page();
      if (var1 >= 0 && var1 < ShapeTable.PAGES.length) {
         int var2 = this.slotInPage();
         return var2 >= 0 && var2 < ShapeTable.PAGES[var1].length ? ShapeTable.PAGES[var1][var2] : -1;
      } else {
         return -1;
      }
   }

   public static boolean acceptable(Block var0) {
      if (!(var0 instanceof AbstractGlassBlock) && !(var0 instanceof StainedGlassBlock) && !(var0 instanceof SlabBlock)) {
         BlockState var1 = var0.m_49966_();
         if (var1.m_155947_()) {
            return false;
         } else {
            try {
               return Block.m_49916_(var1.m_60808_(EmptyBlockGetter.INSTANCE, BlockPos.f_121853_));
            } catch (Exception var3) {
               return false;
            }
         }
      } else {
         return true;
      }
   }

   public static boolean emitsLight(BlockState var0) {
      try {
         return var0.m_60791_() > 0;
      } catch (Exception var2) {
         return false;
      }
   }

   boolean slabInput() {
      ItemStack var1 = this.material.m_8020_(0);
      if (var1.m_41720_() instanceof BlockItem var2 && var2.m_40614_() instanceof SlabBlock) {
         return true;
      }

      return false;
   }

   public int materialMultiple() {
      if (this.isDetail()) {
         return this.detailCode() >= 0 ? 1 : 0;
      } else {
         int var1 = this.selectedShape();
         if (var1 < 0) {
            return 0;
         } else {
            byte var10000;
            label22: {
               ItemStack var2 = this.material.m_8020_(0);
               if (var2.m_41720_() instanceof BlockItem var4 && var4.m_40614_() instanceof SlabBlock) {
                  var10000 = 2;
                  break label22;
               }

               var10000 = 1;
            }

            byte var3 = var10000;
            return var3 * ShapeTable.USED[var1];
         }
      }
   }

   public int resultMultiple() {
      if (this.isDetail()) {
         int var2 = this.detailCode();
         return var2 < 0 ? 0 : Math.max(1, Detail.made(var2) / (this.slabInput() ? 2 : 1));
      } else {
         int var1 = this.selectedShape();
         return var1 < 0 ? 0 : ShapeTable.MADE[var1];
      }
   }

   void updateResult() {
      ItemStack var1 = ItemStack.f_41583_;
      if (this.isDetail()) {
         ItemStack var6 = this.material.m_8020_(0);
         int var7 = this.detailCode();
         if (var7 >= 0 && !var6.m_41619_() && var6.m_41720_() instanceof BlockItem var8 && acceptable(var8.m_40614_())) {
            BlockState var11 = var8.m_40614_().m_49966_();
            var1 = Detail.stack(var7, var11, this.resultMultiple());
         }

         this.result.m_6836_(0, var1);
         this.m_38946_();
      } else {
         int var2 = this.selectedShape();
         ItemStack var3 = this.material.m_8020_(0);
         if (var2 >= 0
            && !var3.m_41619_()
            && var3.m_41720_() instanceof BlockItem var4
            && acceptable(var4.m_40614_())
            && var3.m_41613_() >= this.materialMultiple()) {
            BlockState var9 = var4.m_40614_().m_49966_();
            if (var2 == 60) {
               var1 = ShapeItems.cladding(var9, ShapeTable.MADE[var2]);
            } else {
               var1 = ShapeItems.shape(var2, var9, ShapeTable.MADE[var2], emitsLight(var9));
            }
         }

         this.result.m_6836_(0, var1);
         this.m_38946_();
      }
   }

   @Override
   public void m_6199_(Container var1) {
      super.m_6199_(var1);
      this.updateResult();
   }

   @Override
   public boolean m_6366_(Player var1, int var2) {
      if (var2 >= 64) {
         int var3 = var2 - 64;
         if (var3 < 0 || var3 > Detail.PAGE) {
            return false;
         }

         this.data.m_8050_(0, var3);
      } else {
         int var5 = this.page();
         if (var5 < 0 || var5 > Detail.PAGE) {
            return false;
         }

         int var4 = var5 == Detail.PAGE ? Detail.ENTRIES.length : ShapeTable.PAGES[var5].length;
         if (var2 < 0 || var2 >= var4) {
            return false;
         }

         this.data.m_8050_(1, var2);
      }

      if (this.be != null) {
         this.be.m_6596_();
      }

      this.updateResult();
      return true;
   }

   @Override
   public ItemStack m_7648_(Player var1, int var2) {
      Slot var3 = this.f_38839_.get(var2);
      if (!var3.m_6657_()) {
         return ItemStack.f_41583_;
      } else {
         ItemStack var4 = var3.m_7993_();
         ItemStack var5 = var4.m_41777_();
         if (var2 == 1) {
            if (!this.m_38903_(var4, 2, 38, true)) {
               return ItemStack.f_41583_;
            } else {
               var3.m_40234_(var4, var5);
               var3.m_142406_(var1, var4);
               return var5;
            }
         } else {
            if (var2 == 0) {
               if (!this.m_38903_(var4, 2, 38, false)) {
                  return ItemStack.f_41583_;
               }
            } else if (!this.m_38903_(var4, 0, 1, false)) {
               return ItemStack.f_41583_;
            }

            if (var4.m_41619_()) {
               var3.m_5852_(ItemStack.f_41583_);
            } else {
               var3.m_6654_();
            }

            return var5;
         }
      }
   }

   @Override
   public boolean m_6875_(Player var1) {
      return this.be == null || var1.m_20238_(this.be.m_58899_().m_252807_()) < 64.0;
   }
}
