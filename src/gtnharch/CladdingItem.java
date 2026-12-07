package gtnharch;

import gtnharch.geom.Placement;
import gtnharch.geom.V3;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Face Panel (registry name "cladding", its name until 1.5.6). Used on a face of a flat-faced shape it covers
 * that side of the shape with its material; each of the six sides can carry one. See {@link Panels}.
 */
public class CladdingItem extends Item {
   public CladdingItem(Properties var1) {
      super(var1);
   }

   @Override
   public InteractionResult m_6225_(UseOnContext ctx) {
      Level level = ctx.m_43725_();
      if (!(level.m_7702_(ctx.m_8083_()) instanceof ShapeBE be)) {
         return InteractionResult.PASS;
      }
      ShapeData data = be.data();
      Player player = ctx.m_43723_();
      if (!Panels.allowed(data.shape())) {
         if (level.f_46443_ && player != null) {
            player.m_5661_(Component.m_237113_("Face panels only go on shapes with flat faces").m_130940_(ChatFormatting.GRAY), true);
         }
         return InteractionResult.FAIL;
      }
      V3 h = ToolItems.hit(ctx);
      int side = Panels.sideAt(data, h.x + 0.5, h.y + 0.5, h.z + 0.5);
      BlockState material = ShapeItems.claddingMaterial(ctx.m_43722_());
      if (side < 0 || data.panels().get(side) == material) {
         return InteractionResult.PASS;
      }
      if (!level.f_46443_) {
         boolean creative = player != null && player.m_150110_().f_35937_;
         BlockState old = data.panels().get(side);
         if (old != null && !creative) {
            Block.m_49840_(level, ctx.m_8083_(), ShapeItems.cladding(old, 1));
         }
         be.setData(data.withPanels(data.panels().with(side, material)));
         if (!creative) {
            ctx.m_43722_().m_41774_(1);
         }
         // a panel made of a light lights up; the Glow Brush still turns the light off and on
         BlockState state = level.m_8055_(ctx.m_8083_());
         if (material.m_60791_() > 0 && state.m_61138_(ShapeBlock.GLOW) && !state.m_61143_(ShapeBlock.GLOW)) {
            level.m_7731_(ctx.m_8083_(), state.m_61124_(ShapeBlock.GLOW, Boolean.valueOf(true)), 3);
         } else if (old != null && old.m_60791_() > 0) {
            // a light panel was swapped for a plain one
            ShapeBlock.lightGone(level, ctx.m_8083_());
         }
         level.m_5594_(null, ctx.m_8083_(), material.m_60827_().m_56777_(), net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 1.1F);
      }
      return InteractionResult.m_19078_(level.f_46443_);
   }

   @Override
   public void m_7373_(ItemStack var1, Level var2, List<Component> var3, TooltipFlag var4) {
      var3.add(ShapeItems.claddingMaterial(var1).m_60734_().m_49954_().m_130940_(ChatFormatting.GRAY));
      var3.add(Component.m_237113_("Use on a face of a shape to cover that side").m_130940_(ChatFormatting.DARK_GRAY));
      var3.add(Component.m_237113_("Sneak + Chisel takes it off again").m_130940_(ChatFormatting.DARK_GRAY));
   }
}
