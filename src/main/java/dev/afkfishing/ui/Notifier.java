package dev.afkfishing.ui;

import dev.afkfishing.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class Notifier {
	private final ModConfig config;

	public Notifier(ModConfig config) { this.config = config; }

	public void send(Minecraft client, String text) {
		if (config.notifications && client.player != null) {
			client.player.sendOverlayMessage(Component.literal(text));
		}
	}
}
