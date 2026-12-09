package gtnharch.neoforge;

import gtnharch.GtnhArch;
import gtnharch.ShapeBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The shape block entity on Forge: hands its data to the model through Forge's model data. */
public class NeoShapeBE extends ShapeBE {
   /** the shape's data in Forge's model data (kept here, not in the client model class, so servers never load that) */
   public static final net.neoforged.neoforge.client.model.data.ModelProperty<gtnharch.ShapeData> DATA = new net.neoforged.neoforge.client.model.data.ModelProperty<>();

   public NeoShapeBE(BlockPos pos, BlockState state) {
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
