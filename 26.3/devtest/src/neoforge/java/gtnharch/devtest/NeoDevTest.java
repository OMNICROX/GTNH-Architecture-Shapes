package gtnharch.devtest;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod("gtnh_arch_devtest")
public class NeoDevTest {
   public NeoDevTest(IEventBus bus) {
      if (FMLEnvironment.getDist().isClient() && DevTest.enabled()) {
         NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> DevTest.tick());
      }
   }
}
