package dev.afkfishing.config;

import dev.afkfishing.core.Controller;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
	private final Screen parent;
	private final ModConfig config;
	private final Controller controller;
	private EditBox minReaction, maxReaction, minRecast, maxRecast, yaw, message;
	private boolean startRequested;

	public ConfigScreen(Screen parent, ModConfig config, Controller controller) {
		super(Component.literal("AFK Fishing"));
		this.parent = parent;
		this.config = config;
		this.controller = controller;
		this.startRequested = controller.enabled();
	}

	@Override
	protected void init() {
		int left = width / 2 - 155, y = 8;
		addRenderableWidget(new StringWidget(left, y, 310, 12, title, font));
		y += 16;
		addRenderableWidget(Button.builder(label("AFK Fishing", startRequested), b -> {
			startRequested = !startRequested;
			b.setMessage(label("AFK Fishing", startRequested));
		}).bounds(left, y, 150, 20).build());
		addRenderableWidget(Button.builder(label("Notifications", config.notifications), b -> {
			config.notifications = !config.notifications;
			b.setMessage(label("Notifications", config.notifications));
		}).bounds(left + 160, y, 150, 20).build());
		y += 24;
		minReaction = field("Min fishing delay (ms)", config.minReactionMs, y);
		maxReaction = field("Max fishing delay (ms)", config.maxReactionMs, y += 22);
		minRecast = field("Min recast delay (ms)", config.minRecastMs, y += 22);
		maxRecast = field("Max recast delay (ms)", config.maxRecastMs, y += 22);
		yaw = field("Direction variation (0-15 deg)", config.yawVariation, y += 22);
		y += 24;
		addRenderableWidget(Button.builder(label("Stop on move message", config.stopOnMoveMessage), b -> {
			config.stopOnMoveMessage = !config.stopOnMoveMessage;
			b.setMessage(label("Stop on move message", config.stopOnMoveMessage));
		}).bounds(left, y, 150, 20).build());
		message = new EditBox(font, left + 160, y, 150, 20, Component.literal("Movement message"));
		message.setMaxLength(100);
		message.setValue(config.moveMessage);
		addRenderableWidget(message);
		y += 26;
		addRenderableWidget(Button.builder(Component.literal("Keybinds..."), b -> {
			apply();
			minecraft.gui.setScreen(new KeyBindsScreen(this, minecraft.options));
		}).bounds(left, y, 100, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Reset defaults"), b -> {
			config.reset();
			rebuildWidgets();
		}).bounds(left + 105, y, 100, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(left + 210, y, 100, 20).build());
	}

	private EditBox field(String name, int value, int y) {
		addRenderableWidget(new StringWidget(width / 2 - 155, y + 5, 200, 10, Component.literal(name), font));
		EditBox box = new EditBox(font, width / 2 + 55, y, 100, 20, Component.literal(name));
		box.setMaxLength(6);
		box.setValue(Integer.toString(value));
		return addRenderableWidget(box);
	}

	private static Component label(String name, boolean on) {
		return Component.literal(name + ": " + (on ? "ON" : "OFF"));
	}

	private static int number(EditBox box, int fallback) {
		try {
			return Integer.parseInt(box.getValue().strip());
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	private void apply() {
		config.minReactionMs = number(minReaction, config.minReactionMs);
		config.maxReactionMs = number(maxReaction, config.maxReactionMs);
		config.minRecastMs = number(minRecast, config.minRecastMs);
		config.maxRecastMs = number(maxRecast, config.maxRecastMs);
		config.yawVariation = number(yaw, config.yawVariation);
		config.moveMessage = message.getValue();
		config.save();
	}

	@Override
	public void onClose() {
		apply();
		minecraft.gui.setScreen(parent);
		if (startRequested != controller.enabled()) controller.toggle(minecraft);
	}
}
