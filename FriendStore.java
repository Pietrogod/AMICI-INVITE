package com.amici.client;

import com.amici.AmiciMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Lista amici salvata in config/amici-friends.json. */
public final class FriendStore {
	public static class Friend {
		public String name;
		public String address;

		public Friend(String name, String address) {
			this.name = name;
			this.address = address;
		}
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final List<Friend> FRIENDS = new ArrayList<>();

	private FriendStore() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("amici-friends.json");
	}

	public static void load() {
		FRIENDS.clear();
		Path path = file();
		if (!Files.exists(path)) {
			return;
		}
		try {
			String json = Files.readString(path);
			List<Friend> loaded = GSON.fromJson(json, new TypeToken<List<Friend>>() { }.getType());
			if (loaded != null) {
				FRIENDS.addAll(loaded);
			}
		} catch (IOException | RuntimeException e) {
			AmiciMod.LOGGER.warn("Impossibile leggere la lista amici", e);
		}
	}

	private static void save() {
		try {
			Files.writeString(file(), GSON.toJson(FRIENDS));
		} catch (IOException e) {
			AmiciMod.LOGGER.warn("Impossibile salvare la lista amici", e);
		}
	}

	public static List<Friend> all() {
		return Collections.unmodifiableList(FRIENDS);
	}

	public static void add(String name, String address) {
		FRIENDS.add(new Friend(name.trim(), address.trim()));
		save();
	}

	public static void remove(Friend friend) {
		FRIENDS.remove(friend);
		save();
	}
}
