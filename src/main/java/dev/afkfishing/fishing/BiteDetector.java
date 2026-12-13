package dev.afkfishing.fishing;

import dev.afkfishing.mixin.FishingHookAccessor;
import net.minecraft.world.entity.projectile.FishingHook;

public final class BiteDetector {
	private BiteDetector() { }

	/** Reads the bite flag the server syncs for this bobber. */
	public static boolean biting(FishingHook hook) {
		return ((FishingHookAccessor) hook).afkfishing$isBiting();
	}
}
