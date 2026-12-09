package gtnharch.devtest;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("gtnh_arch_devtest")
public class ForgeDevTest {
   public ForgeDevTest() {
      if (DevTest.enabled()) {
         // network errors (e.g. a kick on join) are only logged with their stack trace at DEBUG
         org.apache.logging.log4j.core.config.Configurator.setLevel("net.minecraft.network.Connection", org.apache.logging.log4j.Level.DEBUG);
      }
      if (FMLEnvironment.dist.isClient() && DevTest.enabled()) {
         MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) {
               DevTest.tick();
            }
         });
      }
   }
}
