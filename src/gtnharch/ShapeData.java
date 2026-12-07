package gtnharch;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelProperty;

public record ShapeData(int shape, int side, int turn, int offX, int disc, BlockState base, BlockState sec, String extra, Panels panels) {
   public ShapeData(int shape, int side, int turn, int offX, int disc, BlockState base, BlockState sec, String extra) {
      this(shape, side, turn, offX, disc, base, sec, extra, Panels.NONE);
   }

   public ShapeData withPanels(Panels p) {
      return new ShapeData(this.shape, this.side, this.turn, this.offX, this.disc, this.base, this.sec, this.extra, p);
   }

   public static final ModelProperty<ShapeData> PROP = new ModelProperty<>();

   public boolean connectionEnabled(int var1) {
      return (this.disc & 1 << var1) == 0;
   }
}
