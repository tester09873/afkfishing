package dev.afkfishing.core;

import dev.afkfishing.config.ModConfig;
import dev.afkfishing.fishing.BiteDetector;
import dev.afkfishing.fishing.Rod;
import dev.afkfishing.ui.Notifier;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.projectile.FishingHook;

/** Runs on the client tick and performs at most one action per tick. */
public class Controller {
	private static final int SETTLE_TICKS = 100;          // 5 s for the bobber to reach water
	private static final int BITE_TIMEOUT_TICKS = 20 * 90; // 90 s without a bite
	private static final int MAX_FAILURES = 3;
	private static final int LOW_DURABILITY = 5;

	private final ModConfig config;
	private final Notifier notifier;
	private State state = State.OFF;
	private String stopReason = "";
	private ClientLevel level;
	private LocalPlayer owner;
	private double startX, startY, startZ;
	private float baseYaw, lastHealth;
	private int timer, age, failures;

	public Controller(ModConfig config) {
		this.config = config;
		this.notifier = new Notifier(config);
	}

	public State state() { return state; }
	public boolean enabled() { return state != State.OFF; }
	public String stopReason() { return stopReason; }

	public void toggle(Minecraft client) {
		if (enabled()) {
			stop(client, "turned off");
		} else {
			start(client);
		}
	}

	private void start(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.level == null) return;
		if (!Rod.held(player)) {
			notifier.send(client, "Hold a fishing rod in your main hand first");
			return;
		}
		level = client.level;
		owner = player;
		startX = player.getX();
		startY = player.getY();
		startZ = player.getZ();
		baseYaw = player.getYRot();
		lastHealth = player.getHealth();
		failures = 0;
		age = 0;
		stopReason = "";
		// If a line is already out, watch it instead of casting again.
		state = player.fishing == null ? State.CASTING : State.WAITING;
		notifier.send(client, "AFK Fishing enabled");
	}

	/** Stops all automation immediately. Nothing else is clicked afterwards. */
	public void stop(Minecraft client, String reason) {
		if (!enabled()) return;
		state = State.OFF;
		stopReason = reason;
		level = null;
		owner = null;
		notifier.send(client, "AFK Fishing disabled: " + reason);
	}

	public void tick(Minecraft client) {
		if (!enabled()) return;
		try {
			step(client);
		} catch (RuntimeException e) {
			e.printStackTrace();
			stop(client, "unexpected error (see log)");
		}
	}

	private void step(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.gameMode == null) { stop(client, "disconnected"); return; }
		if (client.level != level || player != owner) { stop(client, "world changed or you respawned"); return; }
		if (player.getHealth() < lastHealth) { stop(client, "you took damage"); return; }
		lastHealth = player.getHealth();
		double dx = player.getX() - startX, dy = player.getY() - startY, dz = player.getZ() - startZ;
		if (dx * dx + dy * dy + dz * dz > 1.0) { stop(client, "you moved from your spot"); return; }

		boolean blocked = client.gui.screen() != null || !Rod.held(player);
		if (blocked) {
			if (state != State.PAUSED) {
				state = State.PAUSED;
				notifier.send(client, "AFK Fishing paused");
			}
			return;
		}
		if (state == State.PAUSED) {
			notifier.send(client, "AFK Fishing resumed");
			if (player.fishing == null) delayRecast(); else enter(State.WAITING);
			return;
		}
		if (Rod.remaining(player) <= LOW_DURABILITY) { stop(client, "rod is nearly broken"); return; }

		FishingHook hook = player.fishing;
		age++;
		switch (state) {
			case CASTING -> {
				if (hook != null) { enter(State.WAITING); return; }
				vary(player);
				Rod.use(client);
				notifier.send(client, "Rod cast");
				enter(State.WAITING);
			}
			case WAITING -> {
				if (hook == null) {
					// Give the server a moment to create the bobber.
					if (age > 40) fail(client, "no bobber appeared");
					return;
				}
				if (BiteDetector.biting(hook)) {
					notifier.send(client, "Fish detected");
					timer = ticks(config.minReactionMs, config.maxReactionMs);
					enter(State.REACTION_DELAY);
				} else if (age > SETTLE_TICKS && !hook.isInWater()) {
					Rod.use(client);
					fail(client, "bobber is not in water");
				} else if (age > BITE_TIMEOUT_TICKS) {
					Rod.use(client);
					fail(client, "no bite for 90 seconds");
				}
			}
			case REACTION_DELAY -> {
				if (hook == null) { fail(client, "line was lost"); return; }
				if (--timer <= 0) enter(State.REELING);
			}
			case REELING -> {
				if (hook != null) Rod.use(client);
				failures = 0;
				notifier.send(client, "Reeled in");
				delayRecast();
			}
			case RECAST_DELAY -> {
				if (--timer <= 0 && hook == null) enter(State.CASTING);
				else if (age > timer + 400) stop(client, "old bobber never disappeared");
			}
			default -> { }
		}
	}

	private void enter(State next) {
		state = next;
		age = 0;
	}

	private void delayRecast() {
		timer = ticks(config.minRecastMs, config.maxRecastMs);
		enter(State.RECAST_DELAY);
	}

	private void fail(Minecraft client, String why) {
		if (++failures >= MAX_FAILURES) {
			stop(client, why + " (3 times in a row)");
			return;
		}
		notifier.send(client, "Fishing interrupted: " + why);
		delayRecast();
	}

	private void vary(LocalPlayer player) {
		int v = config.yawVariation;
		if (v > 0) player.setYRot(baseYaw + ThreadLocalRandom.current().nextInt(-v, v + 1));
	}

	private static int ticks(int minMs, int maxMs) {
		return Math.max(1, ThreadLocalRandom.current().nextInt(minMs, maxMs + 1) / 50);
	}
}
