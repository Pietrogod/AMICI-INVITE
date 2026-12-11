package com.amici.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Riquadro di invito in alto a destra, con ✓ per accettare e ✗ per rifiutare. */
public final class InviteOverlay {
	private static final int WIDTH = 170;
	private static final int HEIGHT = 32;
	private static final int MARGIN = 4;
	private static final int BTN = 20;

	private InviteOverlay() {
	}

	private static int left() {
		return Minecraft.getInstance().getWindow().getGuiScaledWidth() - WIDTH - MARGIN;
	}

	private static int acceptX() {
		return left() + WIDTH - BTN * 2 - 8;
	}

	private static int declineX() {
		return left() + WIDTH - BTN - 4;
	}

	private static int btnY() {
		return MARGIN + (HEIGHT - BTN) / 2;
	}

	public static void draw(GuiGraphicsExtractor g) {
		InviteManager.Invite invite = InviteManager.current();
		if (invite == null) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		int x = left();
		int y = MARGIN;

		// Sfondo scuro con bordo chiaro, simile ai toast di Minecraft.
		g.fill(x, y, x + WIDTH, y + HEIGHT, 0xFFC6C6C6);
		g.fill(x + 1, y + 1, x + WIDTH - 1, y + HEIGHT - 1, 0xFF1E1E1E);

		String title = Component.translatable("invito.da", invite.from()).getString();
		g.text(mc.font, title, x + 6, y + 6, 0xFFFFFF55, true);
		String hint = "Y / N";
		g.text(mc.font, hint, x + 6, y + 18, 0xFFAAAAAA, true);

		// Pulsanti ✓ e ✗
		g.fill(acceptX(), btnY(), acceptX() + BTN, btnY() + BTN, 0xFF3F8F3F);
		g.text(mc.font, "\u2713", acceptX() + 7, btnY() + 6, 0xFFFFFFFF, true);
		g.fill(declineX(), btnY(), declineX() + BTN, btnY() + BTN, 0xFF9F3F3F);
		g.text(mc.font, "\u2717", declineX() + 7, btnY() + 6, 0xFFFFFFFF, true);
	}

	/** Restituisce true se il clic era su ✓ o ✗ (e quindi va "mangiato"). */
	public static boolean handleClick(double mx, double my) {
		if (InviteManager.current() == null) {
			return false;
		}
		if (my >= btnY() && my < btnY() + BTN) {
			if (mx >= acceptX() && mx < acceptX() + BTN) {
				InviteManager.accept();
				return true;
			}
			if (mx >= declineX() && mx < declineX() + BTN) {
				InviteManager.decline();
				return true;
			}
		}
		return false;
	}
}
