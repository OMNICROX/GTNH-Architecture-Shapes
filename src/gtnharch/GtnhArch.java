package gtnharch;

import gtnharch.geom.ShapeTable;
import java.util.HashSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod("gtnh_arch")
public class GtnhArch {
   public static final String MODID = "gtnh_arch";
   public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "gtnh_arch");
   public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "gtnh_arch");
   public static final DeferredRegister<BlockEntityType<?>> BES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "gtnh_arch");
   public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, "gtnh_arch");
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.f_279569_, "gtnh_arch");
   public static final RegistryObject<ShapeBlock> SHAPE = BLOCKS.register(
      "shape",
      () -> new ShapeBlock(
            Properties.m_284310_()
               .m_60913_(1.5F, 6.0F)
               .m_60918_(SoundType.f_56742_)
               .m_60955_()
               .m_60988_()
               .m_280606_()
               .m_60953_(var0x -> var0x.m_61143_(ShapeBlock.GLOW) ? 15 : 0)
               .m_60971_((var0x, var1x, var2) -> false)
               .m_60960_((var0x, var1x, var2) -> false)
               .m_60924_((var0x, var1x, var2) -> false)
         )
   );
   public static final RegistryObject<SawbenchBlock> SAWBENCH = BLOCKS.register(
      "sawbench", () -> new SawbenchBlock(Properties.m_284310_().m_60978_(2.0F).m_60918_(SoundType.f_56736_).m_60955_())
   );
   public static final RegistryObject<Block>[] GLAXX = new RegistryObject[16];
   public static final RegistryObject<Item>[] GLAXX_ITEMS = new RegistryObject[16];
   public static final RegistryObject<Item> SHAPE_ITEM;
   public static final RegistryObject<Item> SAWBENCH_ITEM;
   public static final RegistryObject<Item> CLADDING;
   public static final RegistryObject<Item> HAMMER;
   public static final RegistryObject<Item> CHISEL;
   public static final RegistryObject<Item> GLOWBRUSH;
   public static final RegistryObject<Item> SAWBLADE;
   public static final RegistryObject<Item> PULLEY;
   public static final RegistryObject<BlockEntityType<ShapeBE>> SHAPE_BE;
   public static final RegistryObject<BlockEntityType<SawbenchBE>> SAWBENCH_BE;
   public static final RegistryObject<MenuType<SawbenchMenu>> SAWBENCH_MENU;
   public static final RegistryObject<CreativeModeTab> TAB;

   public GtnhArch() {
      IEventBus var1 = FMLJavaModLoadingContext.get().getModEventBus();
      BLOCKS.register(var1);
      ITEMS.register(var1);
      BES.register(var1);
      MENUS.register(var1);
      TABS.register(var1);
      net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.CLIENT, ArchConfig.SPEC);
   }

   static {
      for (int var0 = 0; var0 < 16; var0++) {
         int var1 = var0;
         GLAXX[var0] = BLOCKS.register("glaxx_" + var0, () -> new GlassBlock(Properties.m_60926_(Blocks.f_50058_)));
         GLAXX_ITEMS[var0] = ITEMS.register("glaxx_" + var0, () -> new BlockItem(GLAXX[var1].get(), new net.minecraft.world.item.Item.Properties()));
      }

      SHAPE_ITEM = ITEMS.register("shape", () -> new ShapeItem(new net.minecraft.world.item.Item.Properties()));
      SAWBENCH_ITEM = ITEMS.register("sawbench", () -> new BlockItem(SAWBENCH.get(), new net.minecraft.world.item.Item.Properties()));
      CLADDING = ITEMS.register("cladding", () -> new CladdingItem(new net.minecraft.world.item.Item.Properties()));
      HAMMER = ITEMS.register("hammer", () -> new ToolItems.Hammer(new net.minecraft.world.item.Item.Properties().m_41487_(1)));
      CHISEL = ITEMS.register("chisel", () -> new ToolItems.Chisel(new net.minecraft.world.item.Item.Properties().m_41487_(1)));
      GLOWBRUSH = ITEMS.register("glowbrush", () -> new ToolItems.GlowBrush(new net.minecraft.world.item.Item.Properties().m_41487_(1)));
      SAWBLADE = ITEMS.register("sawblade", () -> new Item(new net.minecraft.world.item.Item.Properties()));
      PULLEY = ITEMS.register("large_pulley", () -> new Item(new net.minecraft.world.item.Item.Properties()));
      SHAPE_BE = BES.register("shape", () -> Builder.<ShapeBE>m_155273_(ShapeBE::new, new net.minecraft.world.level.block.Block[]{SHAPE.get()}).m_58966_(null));
      SAWBENCH_BE = BES.register("sawbench", () -> Builder.<SawbenchBE>m_155273_(SawbenchBE::new, new net.minecraft.world.level.block.Block[]{SAWBENCH.get()}).m_58966_(null));
      SAWBENCH_MENU = MENUS.register("sawbench", () -> IForgeMenuType.create(SawbenchMenu::new));
      TAB = TABS.register(
         "main",
         () -> CreativeModeTab.builder()
               .m_257941_(Component.m_237113_("ArchitectureCraft"))
               .m_257737_(() -> new ItemStack(SAWBENCH_ITEM.get()))
               .m_257501_((var0x, var1x) -> {
                  var1x.m_246326_(SAWBENCH_ITEM.get());
                  var1x.m_246326_(HAMMER.get());
                  var1x.m_246326_(CHISEL.get());
                  var1x.m_246326_(GLOWBRUSH.get());
                  var1x.m_246326_(SAWBLADE.get());
                  var1x.m_246326_(PULLEY.get());
                  var1x.m_246342_(ShapeItems.cladding(Blocks.f_50705_.m_49966_(), 1));

                  for (RegistryObject var5 : GLAXX_ITEMS) {
                     var1x.m_246326_((ItemLike)var5.get());
                  }

                  HashSet var8 = new HashSet();

                  for (int var9 = 0; var9 < ShapeTable.PAGES.length; var9++) {
                     for (int var7 : ShapeTable.PAGES[var9]) {
                        if (var8.add(var7)) {
                           var1x.m_246342_(ShapeItems.shape(var7, Blocks.f_50705_.m_49966_(), 1, var9 == 6));
                        }
                     }
                  }

                  for (int var15 : Detail.ENTRIES) {
                     var1x.m_246342_(Detail.stack(var15, Blocks.f_50705_.m_49966_(), 1));
                  }
               })
               .m_257652_()
      );
   }
}
