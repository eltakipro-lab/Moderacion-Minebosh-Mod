package com.minebosh.moderacion;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public class ModeracionModClient implements ClientModInitializer {
   private static final String CATEGORIA = "category.moderacion-minebosh-tabs";
   private static KeyBinding abrirPanelKey;

   @Override
   public void onInitializeClient() {
      abrirPanelKey = KeyBindingHelper.registerKeyBinding(
         new KeyBinding("key.moderacion-minebosh-tabs.abrir", InputUtil.Type.KEYSYM, 93, CATEGORIA));

      ClientTickEvents.END_CLIENT_TICK.register(client -> {
         while (abrirPanelKey.wasPressed()) {
            if (client.player != null && client.currentScreen == null) {
               client.setScreen(Config.desbloqueado ? new ModeracionScreen() : new ClaveScreen());
            }
         }
      });
   }
}
