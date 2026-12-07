package gtnharch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import gtnharch.Detail;
import gtnharch.SawbenchMenu;
import gtnharch.geom.ShapeTable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SawbenchScreen extends AbstractContainerScreen<SawbenchMenu> {
   static final ResourceLocation GUI = new ResourceLocation("gtnh_arch", "textures/gui/gui_sawbench.png");
   static final ResourceLocation BG = new ResourceLocation("gtnh_arch", "textures/gui/shapemenu_bg.png");
   static final ResourceLocation[] ICONS = new ResourceLocation[]{
      new ResourceLocation("gtnh_arch", "textures/gui/shapemenu_items_0.png"), new ResourceLocation("gtnh_arch", "textures/gui/shapemenu_items_1.png")
   };
   static final int PAGE_L = 176;
   static final int PAGE_T = 19;
   static final int PAGE_W = 58;
   static final int PAGE_ROW = 10;
   static final int MENU_L = 44;
   static final int MENU_T = 23;
   static final int MENU_M = 4;
   static final int CELL = 24;
   static final int ROWS = 4;
   static final int COLS = 5;
   static final int TEXT = 4210752;
   static final int SEL_BG = -10040065;

   public SawbenchScreen(SawbenchMenu var1, Inventory var2, Component var3) {
      super(var1, var2, var3);
      this.f_97726_ = 242;
      this.f_97727_ = 224;
   }

   @Override
   public void m_88315_(GuiGraphics var1, int var2, int var3, float var4) {
      this.m_280273_(var1);
      super.m_88315_(var1, var2, var3, var4);
      this.m_280072_(var1, var2, var3);
   }

   @Override
   protected void m_7286_(GuiGraphics var1, float var2, int var3, int var4) {
      int var5 = this.f_97735_;
      int var6 = this.f_97736_;
      var1.m_280163_(GUI, var5, var6, 0.0F, 0.0F, this.f_97726_, this.f_97727_, 256, 256);
      PoseStack var7 = var1.m_280168_();
      var7.m_85836_();
      var7.m_252880_((float)(var5 + 44 - 4), (float)(var6 + 23 - 4), 0.0F);
      var7.m_85841_(0.5F, 0.5F, 1.0F);
      short var8 = 128;
      byte var9 = 104;
      var1.m_280163_(BG, 0, 0, 0.0F, 0.0F, var8 * 2, var9 * 2, 256, 256);
      var7.m_85849_();
      int var10 = this.f_97732_.page();
      if (var10 == Detail.PAGE) {
         ItemStack var11 = this.f_97732_.m_38853_(0).m_7993_();
         BlockState var12 = var11.m_41720_() instanceof BlockItem var13 ? var13.m_40614_().m_49966_() : Blocks.f_50705_.m_49966_();

         for (int var25 = 0; var25 < Detail.ENTRIES.length; var25++) {
            int var29 = var25 / 5;
            int var15 = var25 % 5;
            var1.m_280480_(Detail.stack(Detail.ENTRIES[var25], var12, 1), var5 + 44 + var15 * 24 + 4, var6 + 23 + var29 * 24 + 4);
         }

         int var26 = this.f_97732_.slotInPage();
         int var30 = var26 / 5;
         int var33 = var26 % 5;
         var7.m_85836_();
         var7.m_252880_((float)(var5 + 44 + 24 * var33), (float)(var6 + 23 + 24 * var30), 200.0F);
         var7.m_85841_(0.5F, 0.5F, 1.0F);
         var1.m_280411_(GUI, 0, 0, 49, 49, 44.0F, 23.0F, 49, 49, 256, 256);
         var7.m_85849_();
      } else if (var10 >= 0 && var10 < ShapeTable.PAGES.length) {
         int[] var21 = ShapeTable.PAGES[var10];

         for (int var23 = 0; var23 < var21.length && var23 < 20; var23++) {
            int var27 = var21[var23];
            int var31 = var23 / 5;
            int var34 = var23 % 5;
            int var16 = var27 / 110;
            int var17 = var27 % 110 / 10;
            int var18 = var27 % 110 % 10;
            if (var16 <= 1) {
               var7.m_85836_();
               float var19 = (float)(var5 + 44) + ((float)var34 + 0.5F) * 24.0F - 10.0F;
               float var20 = (float)(var6 + 23) + ((float)var31 + 0.5F) * 24.0F - 11.25F;
               var7.m_252880_(var19, var20, 0.0F);
               var7.m_85841_(0.25F, 0.25F, 1.0F);
               var1.m_280163_(ICONS[var16], 0, 0, (float)(var18 * 80), (float)(var17 * 90), 80, 90, 1024, 1024);
               var7.m_85849_();
            }
         }

         int var24 = this.f_97732_.slotInPage();
         int var28 = var24 / 5;
         int var32 = var24 % 5;
         var7.m_85836_();
         var7.m_252880_((float)(var5 + 44 + 24 * var32), (float)(var6 + 23 + 24 * var28), 0.0F);
         var7.m_85841_(0.5F, 0.5F, 1.0F);
         var1.m_280411_(GUI, 0, 0, 49, 49, 44.0F, 23.0F, 49, 49, 256, 256);
         var7.m_85849_();
      }

      var1.m_280509_(var5 + 176, var6 + 19 + var10 * 10, var5 + 176 + 58, var6 + 19 + (var10 + 1) * 10, -10040065);

      for (int var22 = 0; var22 < ShapeTable.PAGE_NAMES.length; var22++) {
         var1.m_280056_(this.f_96547_, ShapeTable.PAGE_NAMES[var22], var5 + 176 + 1, var6 + 19 + var22 * 10 + 1, 4210752, false);
      }

      var1.m_280056_(this.f_96547_, "Detail", var5 + 176 + 1, var6 + 19 + Detail.PAGE * 10 + 1, 4210752, false);
   }

   @Override
   protected void m_280003_(GuiGraphics var1, int var2, int var3) {
      var1.m_280056_(this.f_96547_, "Sawbench", 7, 7, 4210752, false);
      int var4 = this.f_97732_.selectedShape();
      int var5 = this.f_97732_.detailCode();
      if (var4 >= 0 || var5 >= 0) {
         String var6 = var5 >= 0 ? Detail.name(var5) : ShapeTable.title(var4);
         int var7 = 40;
         int var8 = this.f_96547_.m_92895_(var6);
         if (var7 + var8 > 168) {
            var7 = 168 - var8;
         }

         var1.m_280056_(this.f_96547_, var6, var7, 128, 4210752, false);
         PoseStack var9 = var1.m_280168_();
         var9.m_85836_();
         var9.m_252880_(7.0F, 82.0F, 0.0F);
         var9.m_85841_(0.5F, 0.5F, 1.0F);
         var1.m_280056_(this.f_96547_, String.format("%s makes %s", this.f_97732_.materialMultiple(), this.f_97732_.resultMultiple()), 0, 0, 4210752, false);
         var9.m_85849_();
      }
   }

   @Override
   public boolean m_6375_(double var1, double var3, int var5) {
      int var6 = (int)var1 - this.f_97735_;
      int var7 = (int)var3 - this.f_97736_;
      if (var6 >= 176 && var7 >= 19 && var6 < 234) {
         int var11 = (var7 - 19) / 10;
         if (var11 >= 0 && var11 <= Detail.PAGE) {
            this.click(64 + var11);
            return true;
         }
      } else if (var6 >= 44 && var7 >= 23 && var6 < 164 && var7 < 119) {
         int var8 = (var7 - 23) / 24 * 5 + (var6 - 44) / 24;
         int var9 = this.f_97732_.page();
         int var10 = var9 == Detail.PAGE ? Detail.ENTRIES.length : (var9 >= 0 && var9 < ShapeTable.PAGES.length ? ShapeTable.PAGES[var9].length : 0);
         if (var8 < var10) {
            this.click(var8);
            return true;
         }
      }

      return super.m_6375_(var1, var3, var5);
   }

   void click(int var1) {
      if (this.f_97732_.m_6366_(Minecraft.m_91087_().f_91074_, var1) && this.f_96541_.f_91072_ != null) {
         this.f_96541_.f_91072_.m_105208_(this.f_97732_.f_38840_, var1);
      }
   }
}
