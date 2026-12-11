package com.amici.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Schermata Amici: lista, invita, rimuovi, aggiungi. Usa solo widget vanilla. */
public class AmiciScreen extends Screen {
	private static final int MAX_ROWS = 6;

	private final Screen parent;
	private EditBox nameBox;
	private EditBox codeBox;
	private String message = "";

	public AmiciScreen(Screen parent) {
		super(Component.translatable("screen.amici.titolo"));
		this.parent = parent;
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		List<FriendStore.Friend> friends = FriendStore.all();
		int shown = Math.min(friends.size(), MAX_ROWS);

		for (int i = 0; i < shown; i++) {
			FriendStore.Friend friend = friends.get(i);
			int rowY = 40 + i * 24;
			this.addRenderableWidget(Button.builder(Component.translatable("screen.amici.invita"), b -> invite(friend))
				.bounds(cx + 20, rowY, 70, 20).build());
			this.addRenderableWidget(Button.builder(Component.translatable("screen.amici.rimuovi"), b -> {
				FriendStore.remove(friend);
				this.rebuildWidgets();
			}).bounds(cx + 94, rowY, 70, 20).build());
		}

		int formY = this.height - 80;
		this.nameBox = new EditBox(this.font, cx - 164, formY, 100, 20, Component.translatable("screen.amici.nome"));
		this.nameBox.setHint(Component.translatable("screen.amici.nome"));
		this.addRenderableWidget(this.nameBox);

		this.codeBox = new EditBox(this.font, cx - 60, formY, 150, 20, Component.translatable("screen.amici.codice"));
		this.codeBox.setHint(Component.translatable("screen.amici.codice"));
		this.codeBox.setMaxLength(128);
		this.addRenderableWidget(this.codeBox);

		this.addRenderableWidget(Button.builder(Component.translatable("screen.amici.aggiungi"), b -> addFriend())
			.bounds(cx + 94, formY, 70, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("screen.amici.test"), b -> simulateInvite())
			.bounds(cx - 164, formY + 28, 160, 20).build());
		this.addRenderableWidget(Button.builder(Component.translatable("screen.amici.fine"), b -> this.onClose())
			.bounds(cx + 4, formY + 28, 160, 20).build());
	}

	private void addFriend() {
		String name = this.nameBox.getValue().trim();
		String code = this.codeBox.getValue().trim();
		if (name.isEmpty() || code.isEmpty()) {
			this.message = Component.translatable("screen.amici.compila").getString();
			return;
		}
		FriendStore.add(name, code);
		this.message = "";
		this.rebuildWidgets();
	}

	private void invite(FriendStore.Friend friend) {
		// Fase 2: qui parte l'invito vero.
		this.minecraft.gui.toastManager().addToast(new SystemToast(
			SystemToast.SystemToastId.NARRATOR_TOGGLE,
			Component.translatable("toast.amici.titolo"),
			Component.translatable("screen.amici.rete")
		));
	}

	private void simulateInvite() {
		List<FriendStore.Friend> friends = FriendStore.all();
		String from = friends.isEmpty() ? "Amico" : friends.get(0).name;
		String address = friends.isEmpty() ? "" : friends.get(0).address;
		InviteManager.receive(from, address);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		int cx = this.width / 2;
		String title = this.getTitle().getString();
		graphics.text(this.font, title, cx - this.font.width(title) / 2, 16, 0xFFFFFFFF, true);

		List<FriendStore.Friend> friends = FriendStore.all();
		if (friends.isEmpty()) {
			String empty = Component.translatable("screen.amici.vuoto").getString();
			graphics.text(this.font, empty, cx - this.font.width(empty) / 2, 60, 0xFFAAAAAA, true);
		}
		int shown = Math.min(friends.size(), MAX_ROWS);
		for (int i = 0; i < shown; i++) {
			graphics.text(this.font, friends.get(i).name, cx - 164, 40 + i * 24 + 6, 0xFFFFFFFF, true);
		}

		if (!this.message.isEmpty()) {
			graphics.text(this.font, this.message, cx - this.font.width(this.message) / 2, this.height - 94, 0xFFFF5555, true);
		}
	}
}
