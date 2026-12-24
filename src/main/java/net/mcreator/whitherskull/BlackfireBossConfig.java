package net.mcreator.whitherskull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

public final class BlackfireBossConfig {
	private static final String RESOURCE = "/blackfire_bosses.json";
	private static final Settings DEFAULTS = new Settings(5, 12, 20, 80.0, 8.0, 0.35, 1.0, 1);
	private static volatile Settings settings;

	private BlackfireBossConfig() {
	}

	public static Settings get() {
		Settings current = settings;
		if (current != null)
			return current;
		synchronized (BlackfireBossConfig.class) {
			if (settings == null)
				settings = load();
			return settings;
		}
	}

	private static Settings load() {
		try (InputStream input = BlackfireBossConfig.class.getResourceAsStream(RESOURCE)) {
			if (input == null)
				throw new IOException("Missing " + RESOURCE);
			try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
				JsonElement root = JsonParser.parseReader(reader);
				if (!root.isJsonObject())
					throw new IllegalArgumentException("The root value must be a JSON object");
				JsonObject json = root.getAsJsonObject();
				Settings loaded = new Settings(
						readInteger(json, "day_activations_required", 1, 100),
						readInteger(json, "spawn_min_distance_blocks", 1, 64),
						readInteger(json, "spawn_max_distance_blocks", 1, 96),
						readDecimal(json, "max_health", 1.0, 1000.0),
						readDecimal(json, "attack_damage", 0.0, 100.0),
						readDecimal(json, "movement_speed", 0.1, 2.0),
						readDecimal(json, "jump_height_bonus_blocks", 0.0, 10.0),
						readInteger(json, "knockback_bonus_levels", 0, 10));
				if (loaded.spawnMinDistanceBlocks() > loaded.spawnMaxDistanceBlocks())
					throw new IllegalArgumentException(
							"spawn_min_distance_blocks cannot exceed spawn_max_distance_blocks");
				BlackCandleMod.LOGGER.info(
						"Blackfire boss config loaded: activations={}, spawnDistance={}-{}, health={}, damage={}, speed={}, jumpBonus={} blocks, knockbackBonus={}",
						loaded.dayActivationsRequired(), loaded.spawnMinDistanceBlocks(),
						loaded.spawnMaxDistanceBlocks(), loaded.maxHealth(), loaded.attackDamage(),
						loaded.movementSpeed(), loaded.jumpHeightBonusBlocks(), loaded.knockbackBonusLevels());
				return loaded;
			}
		} catch (IOException | JsonParseException | IllegalArgumentException exception) {
			BlackCandleMod.LOGGER.error("Failed to load " + RESOURCE + "; using default Blackfire boss settings",
					exception);
			return DEFAULTS;
		}
	}

	private static int readInteger(JsonObject json, String key, int minimum, int maximum) {
		JsonElement element = json.get(key);
		if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber())
			throw new IllegalArgumentException("Expected integer setting '" + key + "'");
		double value = element.getAsDouble();
		if (!Double.isFinite(value) || value != Math.rint(value) || value < minimum || value > maximum)
			throw new IllegalArgumentException(
					"Setting '" + key + "' must be an integer from " + minimum + " to " + maximum);
		return (int) value;
	}

	private static double readDecimal(JsonObject json, String key, double minimum, double maximum) {
		JsonElement element = json.get(key);
		if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber())
			throw new IllegalArgumentException("Expected number setting '" + key + "'");
		double value = element.getAsDouble();
		if (!Double.isFinite(value) || value < minimum || value > maximum)
			throw new IllegalArgumentException(
					"Setting '" + key + "' must be a number from " + minimum + " to " + maximum);
		return value;
	}

	public record Settings(int dayActivationsRequired, int spawnMinDistanceBlocks, int spawnMaxDistanceBlocks,
			double maxHealth, double attackDamage, double movementSpeed, double jumpHeightBonusBlocks,
			int knockbackBonusLevels) {
	}
}
