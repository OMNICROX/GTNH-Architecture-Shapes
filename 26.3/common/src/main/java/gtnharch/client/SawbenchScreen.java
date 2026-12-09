package gtnharch.client;

import gtnharch.Detail;
import gtnharch.SawbenchMenu;
import gtnharch.geom.ShapeTable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SawbenchScreen extends AbstractContainerScreen<SawbenchMenu> {
   static final Identifier GUI = Identifier.fromNamespaceAndPath("gtnh_arch", "textures/gui/gui_sawbench.png");
   static final Identifier BG = Identifier.fromNamespaceAndPath("gtnh_arch", "textures/gui/shapemenu_bg.png");
   static final Identifier[] ICONS = new Identifier[]{
      Identifier.fromNamespaceAndPath("gtnh_arch", "textures/gui/shapemenu_items_0.png"), Identifier.fromNamespaceAndPath("gtnh_arch", "textures/gui/shapemenu_items_1.png")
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
      super(var1, var2, var3, 242, 224);
   }

   @Override
   public void extractBackground(GuiGraphicsExtractor var1, int var3, int var4, float var2) {
      super.extractBackground(var1, var3, var4, var2);
      int var5 = this.leftPos;
      int var6 = this.topPos;
      var1.blit(RenderPipelines.GUI_TEXTURED, GUI, var5, var6, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
      org.joml.Matrix3x2fStack var7 = var1.pose();
      var7.pushMatrix();
      var7.translate((float)(var5 + 44 - 4), (float)(var6 + 23 - 4));
      var7.scale(0.5F, 0.5F);
      short var8 = 128;
      byte var9 = 104;
      var1.blit(RenderPipelines.GUI_TEXTURED, BG, 0, 0, 0.0F, 0.0F, var8 * 2, var9 * 2, 256, 256);
      var7.popMatrix();
      int var10 = this.menu.page();
      if (var10 == Detail.PAGE) {
         ItemStack var11 = this.menu.getSlot(0).getItem();
         BlockState var12 = var11.getItem() instanceof BlockItem var13 ? var13.getBlock().defaultBlockState() : Blocks.OAK_PLANKS.defaultBlockState();

         for (int var25 = 0; var25 < Detail.ENTRIES.length; var25++) {
            int var29 = var25 / 5;
            int var15 = var25 % 5;
            var1.item(Detail.stack(Detail.ENTRIES[var25], var12, 1), var5 + 44 + var15 * 24 + 4, var6 + 23 + var29 * 24 + 4);
         }

         int var26 = this.menu.slotInPage();
         int var30 = var26 / 5;
         int var33 = var26 % 5;
         var7.pushMatrix();
         var7.translate((float)(var5 + 44 + 24 * var33), (float)(var6 + 23 + 24 * var30));
         var7.scale(0.5F, 0.5F);
         var1.blit(RenderPipelines.GUI_TEXTURED, GUI, 0, 0, 44.0F, 23.0F, 49, 49, 49, 49, 256, 256);
         var7.popMatrix();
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
               var7.pushMatrix();
               float var19 = (float)(var5 + 44) + ((float)var34 + 0.5F) * 24.0F - 10.0F;
               float var20 = (float)(var6 + 23) + ((float)var31 + 0.5F) * 24.0F - 11.25F;
               var7.translate(var19, var20);
               var7.scale(0.25F, 0.25F);
               var1.blit(RenderPipelines.GUI_TEXTURED, ICONS[var16], 0, 0, (float)(var18 * 80), (float)(var17 * 90), 80, 90, 1024, 1024);
               var7.popMatrix();
            }
         }

         int var24 = this.menu.slotInPage();
         int var28 = var24 / 5;
         int var32 = var24 % 5;
         var7.pushMatrix();
         var7.translate((float)(var5 + 44 + 24 * var32), (float)(var6 + 23 + 24 * var28));
         var7.scale(0.5F, 0.5F);
         var1.blit(RenderPipelines.GUI_TEXTURED, GUI, 0, 0, 44.0F, 23.0F, 49, 49, 49, 49, 256, 256);
         var7.popMatrix();
      }

      var1.fill(var5 + 176, var6 + 19 + var10 * 10, var5 + 176 + 58, var6 + 19 + (var10 + 1) * 10, -10040065);

      for (int var22 = 0; var22 < ShapeTable.PAGE_NAMES.length; var22++) {
         var1.text(this.font, ShapeTable.PAGE_NAMES[var22], var5 + 176 + 1, var6 + 19 + var22 * 10 + 1, 0xFF404040, false);
      }

      var1.text(this.font, "Detail", var5 + 176 + 1, var6 + 19 + Detail.PAGE * 10 + 1, 0xFF404040, false);
   }

   @Override
   protected void extractLabels(GuiGraphicsExtractor var1, int var2, int var3) {
      var1.text(this.font, "Sawbench", 7, 7, 0xFF404040, false);
      int var4 = this.menu.selectedShape();
      int var5 = this.menu.detailCode();
      if (var4 >= 0 || var5 >= 0) {
         String var6 = var5 >= 0 ? Detail.name(var5) : ShapeTable.title(var4);
         int var7 = 40;
         int var8 = this.font.width(var6);
         if (var7 + var8 > 168) {
            var7 = 168 - var8;
         }

         var1.text(this.font, var6, var7, 128, 0xFF404040, false);
         org.joml.Matrix3x2fStack var9 = var1.pose();
         var9.pushMatrix();
         var9.translate(7.0F, 82.0F);
         var9.scale(0.5F, 0.5F);
         var1.text(this.font, String.format("%s makes %s", this.menu.materialMultiple(), this.menu.resultMultiple()), 0, 0, 0xFF404040, false);
         var9.popMatrix();
      }
   }

   @Override
   public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
      double var1 = event.x();
      double var3 = event.y();
      int var6 = (int)var1 - this.leftPos;
      int var7 = (int)var3 - this.topPos;
      if (var6 >= 176 && var7 >= 19 && var6 < 234) {
         int var11 = (var7 - 19) / 10;
         if (var11 >= 0 && var11 <= Detail.PAGE) {
            this.click(64 + var11);
            return true;
         }
      } else if (var6 >= 44 && var7 >= 23 && var6 < 164 && var7 < 119) {
         int var8 = (var7 - 23) / 24 * 5 + (var6 - 44) / 24;
         int var9 = this.menu.page();
         int var10 = var9 == Detail.PAGE ? Detail.ENTRIES.length : (var9 >= 0 && var9 < ShapeTable.PAGES.length ? ShapeTable.PAGES[var9].length : 0);
         if (var8 < var10) {
            this.click(var8);
            return true;
         }
      }

      return super.mouseClicked(event, doubleClick);
   }

   void click(int var1) {
      if (this.menu.clickMenuButton(Minecraft.getInstance().player, var1) && this.minecraft.gameMode != null) {
         this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, var1);
      }
   }
}
