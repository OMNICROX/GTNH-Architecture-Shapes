package gtnharch.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

/** What the loaders do differently. Each loader sets {@link #INSTANCE} before anything else of the mod runs. */
public interface Platform {
   Holder HOLDER = new Holder();

   static Platform get() {
      return HOLDER.instance;
   }

   /** opens a menu whose client side is sent the block position (the sawbench) */
   void openMenu(ServerPlayer player, MenuProvider provider, BlockPos pos);

   /** a shape's data changed on the client: the loader refreshes whatever it keeps for the shape's model */
   void shapeDataChanged(BlockEntity be);

   boolean isModLoaded(String modId);

   /** how far the player reaches blocks */
   double blockReach(net.minecraft.world.entity.player.Player player);

   final class Holder {
      private volatile Platform instance;

      public void set(Platform p) {
         this.instance = p;
      }
   }
}
