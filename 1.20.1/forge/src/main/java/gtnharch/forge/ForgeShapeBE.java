package gtnharch.forge;

import gtnharch.GtnhArch;
import gtnharch.ShapeBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/** The shape block entity on Forge: hands its data to the model through Forge's model data. */
public class ForgeShapeBE extends ShapeBE {
   /** the shape's data in Forge's model data (kept here, not in the client model class, so servers never load that) */
   public static final net.minecraftforge.client.model.data.ModelProperty<gtnharch.ShapeData> DATA = new net.minecraftforge.client.model.data.ModelProperty<>();

   public ForgeShapeBE(BlockPos pos, BlockState state) {
      super(GtnhArch.SHAPE_BE.get(), pos, state);
   }

   @Override
   public void onLoad() {
      super.onLoad();
      if (this.level != null && this.level.isClientSide) {
         this.requestModelDataUpdate();
      }
   }

   @Override
   public ModelData getModelData() {
      return ModelData.builder().with(DATA, this.data()).build();
   }
}
