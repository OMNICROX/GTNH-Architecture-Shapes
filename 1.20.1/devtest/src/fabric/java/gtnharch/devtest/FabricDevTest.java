package gtnharch.devtest;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class FabricDevTest implements ClientModInitializer {
   @Override
   public void onInitializeClient() {
      if (DevTest.enabled()) {
         ClientTickEvents.END_CLIENT_TICK.register(mc -> DevTest.tick());
      }
   }
}
