package dev.afkfishing.chat;

import dev.afkfishing.config.ModConfig;
import dev.afkfishing.core.Controller;
import java.util.Locale;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;

/** Stops fishing when the server says to move. It never moves the player. */
public final class MessageWatcher {
	private MessageWatcher() { }

	public static void register(ModConfig config, Controller controller) {
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			String wanted = config.moveMessage.strip().toLowerCase(Locale.ROOT);
			if (config.stopOnMoveMessage && !wanted.isEmpty()
					&& message.getString().toLowerCase(Locale.ROOT).contains(wanted)) {
				controller.stop(Minecraft.getInstance(), "server asked you to move");
			}
		});
	}
}
