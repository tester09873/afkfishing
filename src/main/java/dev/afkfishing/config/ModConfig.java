package dev.afkfishing.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class ModConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public int minReactionMs = 300, maxReactionMs = 900;
	public int minRecastMs = 800, maxRecastMs = 2000;
	public int yawVariation = 0;
	public boolean notifications = true;
	public boolean stopOnMoveMessage = true;
	public String moveMessage = "blocks away";

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("afkfishing.json");
	}

	public static ModConfig load() {
		try {
			if (Files.exists(file())) {
				ModConfig loaded = GSON.fromJson(Files.readString(file()), ModConfig.class);
				if (loaded != null) {
					loaded.clamp();
					return loaded;
				}
			}
		} catch (IOException | RuntimeException e) {
			System.err.println("[AFK Fishing] Could not read config, using defaults: " + e);
		}
		return new ModConfig();
	}

	public void save() {
		clamp();
		try {
			Files.writeString(file(), GSON.toJson(this));
		} catch (IOException e) {
			System.err.println("[AFK Fishing] Could not save config: " + e);
		}
	}

	public void reset() {
		ModConfig d = new ModConfig();
		minReactionMs = d.minReactionMs;
		maxReactionMs = d.maxReactionMs;
		minRecastMs = d.minRecastMs;
		maxRecastMs = d.maxRecastMs;
		yawVariation = d.yawVariation;
		notifications = d.notifications;
		stopOnMoveMessage = d.stopOnMoveMessage;
		moveMessage = d.moveMessage;
	}

	private void clamp() {
		// Reaction is capped at 1 s so the fish does not get away.
		minReactionMs = Math.clamp(minReactionMs, 50, 1000);
		maxReactionMs = Math.clamp(maxReactionMs, minReactionMs, 1000);
		minRecastMs = Math.clamp(minRecastMs, 250, 60000);
		maxRecastMs = Math.clamp(maxRecastMs, minRecastMs, 60000);
		yawVariation = Math.clamp(yawVariation, 0, 15);
		if (moveMessage == null) moveMessage = "";
	}
}
