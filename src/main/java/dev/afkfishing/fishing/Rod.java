package dev.afkfishing.fishing;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class Rod {
	private Rod() { }

	public static boolean held(LocalPlayer player) {
		return player.getMainHandItem().is(Items.FISHING_ROD);
	}

	public static int remaining(LocalPlayer player) {
		ItemStack stack = player.getMainHandItem();
		return stack.getMaxDamage() - stack.getDamageValue();
	}

	/** One right-click: casts if no line is out, otherwise reels in. */
	public static void use(Minecraft client) {
		client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
	}
}
