package dev.afkfishing;

import com.mojang.blaze3d.platform.InputConstants;
import dev.afkfishing.chat.MessageWatcher;
import dev.afkfishing.config.ConfigScreen;
import dev.afkfishing.config.ModConfig;
import dev.afkfishing.core.Controller;
import dev.afkfishing.ui.StatusHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class AfkFishingClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModConfig config = ModConfig.load();
		Controller controller = new Controller(config);
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("afkfishing", "main"));
		KeyMapping toggle = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.afkfishing.toggle", InputConstants.KEY_O, category));
		KeyMapping menu = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.afkfishing.menu", InputConstants.KEY_K, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggle.consumeClick()) controller.toggle(client);
			while (menu.consumeClick()) client.gui.setScreen(new ConfigScreen(null, config, controller));
			controller.tick(client);
		});
		MessageWatcher.register(config, controller);
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("afkfishing", "status"),
				new StatusHud(controller));
	}
}
