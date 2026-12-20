package com.totemchooser;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;

/** The list of available totems (assets/totemchooser/totems.txt) and the player's saved choice. */
public final class TotemSelection {
	public static final String MOD_ID = "totemchooser";

	private static final List<String> TOTEMS = new ArrayList<>();
	private static final Map<String, Integer> SIZES = new HashMap<>();
	private static String selected = null; // null = vanilla totem

	private TotemSelection() {}

	public static void load() {
		TOTEMS.clear();
		SIZES.clear();
		FabricLoader.getInstance().getModContainer(MOD_ID)
			.flatMap(c -> c.findPath("assets/" + MOD_ID + "/totems.txt"))
			.ifPresent(path -> {
				try {
					for (String line : Files.readAllLines(path)) {
						String l = line.trim();
						if (l.isEmpty() || l.startsWith("#")) continue;
						String[] parts = l.split("\\s+");   // "id size"
						TOTEMS.add(parts[0]);
						SIZES.put(parts[0], parts.length > 1 ? Integer.parseInt(parts[1]) : 16);
					}
				} catch (IOException e) {
					TotemChooserClient.LOGGER.error("Cannot read totems.txt", e);
				}
			});

		Path file = configFile();
		try {
			if (Files.exists(file)) {
				String id = Files.readString(file).trim();
				selected = TOTEMS.contains(id) ? id : null;
			}
		} catch (IOException e) {
			TotemChooserClient.LOGGER.error("Cannot read config", e);
		}
	}

	public static List<String> all() {
		return TOTEMS;
	}

	/** Texture side in pixels (16 for normal totems, larger for HD ones). */
	public static int size(String id) {
		return SIZES.getOrDefault(id, 16);
	}

	public static String selected() {
		return selected;
	}

	/** Pass null to go back to the vanilla totem. */
	public static void select(String id) {
		selected = id;
		try {
			Files.writeString(configFile(), id == null ? "" : id);
		} catch (IOException e) {
			TotemChooserClient.LOGGER.error("Cannot save config", e);
		}
	}

	public static Identifier currentModel() {
		return selected == null ? null : Identifier.of(MOD_ID, selected);
	}

	public static Identifier texture(String id) {
		return Identifier.of(MOD_ID, "textures/item/totem/" + id + ".png");
	}

	public static String displayName(String id) {
		StringBuilder sb = new StringBuilder();
		for (String part : id.split("_")) {
			if (part.isEmpty()) continue;
			if (sb.length() > 0) sb.append(' ');
			sb.append(part.substring(0, 1).toUpperCase(Locale.ROOT)).append(part.substring(1));
		}
		return sb.toString();
	}

	private static Path configFile() {
		return FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".txt");
	}
}
