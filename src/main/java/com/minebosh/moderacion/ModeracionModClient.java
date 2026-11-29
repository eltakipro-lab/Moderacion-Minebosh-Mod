package com.minebosh.moderacion;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_304;
import net.minecraft.class_3675.class_307;

public class ModeracionModClient implements ClientModInitializer {
   private static class_304 abrirPanelKey;

   public void onInitializeClient() {
      abrirPanelKey = KeyBindingHelper.registerKeyBinding(new class_304("key.moderacion-minebosh-tabs.abrir", class_307.field_1668, 93, "category.moderacion-minebosh-tabs"));
      ClientTickEvents.END_CLIENT_TICK.register((ClientTickEvents.EndTick)(client) -> {
         while(abrirPanelKey.method_1436()) {
            if (client.field_1724 != null && client.field_1755 == null) {
               if (Config.desbloqueado) {
                  client.method_1507(new ModeracionScreen());
               } else {
                  client.method_1507(new ClaveScreen());
               }
            }
         }

      });
   }
}
