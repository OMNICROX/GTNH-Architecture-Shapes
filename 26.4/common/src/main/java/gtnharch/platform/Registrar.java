package gtnharch.platform;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Registers the mod's objects the way the loader wants it; the returned suppliers work once registration is done. */
public interface Registrar {
   <T extends Block> Supplier<T> block(String id, Supplier<T> factory);

   <T extends Item> Supplier<T> item(String id, Supplier<T> factory);

   <T extends BlockEntity> Supplier<BlockEntityType<T>> blockEntity(String id, BEFactory<T> factory, Supplier<? extends Block> block);

   <T extends AbstractContainerMenu> Supplier<MenuType<T>> menu(String id, MenuFactory<T> factory);

   Supplier<CreativeModeTab> tab(String id, Supplier<CreativeModeTab> factory);

   /** a creative tab builder the loader knows how to place */
   CreativeModeTab.Builder tabBuilder();

   @FunctionalInterface
   interface BEFactory<T extends BlockEntity> {
      T create(BlockPos pos, BlockState state);
   }

   @FunctionalInterface
   interface MenuFactory<T extends AbstractContainerMenu> {
      /** client side: pos = the block the menu was opened on */
      T create(int id, Inventory inv, BlockPos pos);
   }
}
