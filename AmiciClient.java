package com.amici.client;

import com.amici.AmiciMod;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;

public class AmiciClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(AmiciMod.id("principale"));

	private static KeyMapping openKey;
	private static KeyMapping acceptKey;
	private static KeyMapping declineKey;

	@Override
	public void onInitializeClient() {
		FriendStore.load();

		openKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.amici.apri", InputConstants.Type.KEYBOARD, InputConstants.KEY_O, CATEGORY));
		acceptKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.amici.accetta", InputConstants.Type.KEYBOARD, InputConstants.KEY_Y, CATEGORY));
		declineKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.amici.rifiuta", InputConstants.Type.KEYBOARD, InputConstants.KEY_N, CATEGORY));

		// Tasti: aprire la schermata Amici e rispondere agli inviti mentre si gioca.
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openKey.consumeClick()) {
				if (client.player != null && client.gui.screen() == null) {
					client.gui.setScreen(new AmiciScreen(null));
				}
			}
			while (acceptKey.consumeClick()) {
				InviteManager.accept();
			}
			while (declineKey.consumeClick()) {
				InviteManager.decline();
			}
		});

		// Riquadro di invito durante il gioco (nessuna schermata aperta).
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, AmiciMod.id("invito"), (graphics, tickCounter) -> {
			if (Minecraft.getInstance().gui.screen() == null) {
				InviteOverlay.draw(graphics);
			}
		});

		// Riquadro di invito sopra qualsiasi schermata (anche il menu principale) e clic su ✓ / ✗.
		ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			ScreenEvents.afterExtract(screen).register((s, graphics) -> InviteOverlay.draw(graphics));
			ScreenMouseEvents.allowMouseClick(screen).register((s, event) -> !InviteOverlay.handleClick(event.x(), event.y()));
		});
	}
}
