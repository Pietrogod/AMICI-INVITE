package com.amici.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

/** Tiene l'invito attualmente in attesa di risposta. */
public final class InviteManager {
	public record Invite(String from, String address, long expiresAt) {
	}

	/** Dopo quanto l'invito scompare da solo. */
	public static final long DURATION_MS = 30_000L;

	private static Invite current;

	private InviteManager() {
	}

	public static void receive(String from, String address) {
		current = new Invite(from, address, System.currentTimeMillis() + DURATION_MS);
	}

	public static Invite current() {
		if (current != null && System.currentTimeMillis() > current.expiresAt()) {
			current = null;
		}
		return current;
	}

	public static void accept() {
		if (current == null) {
			return;
		}
		// Fase 2: qui la mod si collegherà a current.address().
		current = null;
		Minecraft.getInstance().gui.toastManager().addToast(new SystemToast(
			SystemToast.SystemToastId.NARRATOR_TOGGLE,
			Component.translatable("toast.amici.titolo"),
			Component.translatable("toast.amici.accettato")
		));
	}

	public static void decline() {
		current = null;
	}
}
