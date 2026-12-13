package dev.afkfishing.ui;

import dev.afkfishing.core.Controller;
import dev.afkfishing.fishing.Rod;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class StatusHud implements HudElement {
	private final Controller controller;

	public StatusHud(Controller controller) { this.controller = controller; }

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || !(controller.enabled() || Rod.held(client.player))) return;
		String text = controller.enabled()
				? "AFK Fishing: Enabled (" + controller.state() + ")"
				: "AFK Fishing: Disabled"
						+ (controller.stopReason().isEmpty() ? "" : " - " + controller.stopReason());
		graphics.text(client.font, text, 6, 6, controller.enabled() ? 0xFF55FF55 : 0xFFFF5555, true);
	}
}
