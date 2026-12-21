package net.mcreator.whitherskull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

public final class KiFireConfig {
	private static final String RESOURCE = "/blackfire.json";
	private static final double DEFAULT_VISUAL_SCALE = 1.3;
	private static final double DEFAULT_FIRST_PERSON_SCALE = 0.8;
	private static final Settings DEFAULTS = new Settings(60, 1.0, 5, true, 0.5, 3, 20, 20, true, 0.2, 1.0, 1,
			DEFAULT_VISUAL_SCALE, DEFAULT_FIRST_PERSON_SCALE, 5, 12, 20, 80.0, 8.0, 0.35);
	private static volatile Settings settings;

	private KiFireConfig() {
	}

	public static Settings get() {
		Settings current = settings;
		if (current != null)
			return current;
		synchronized (KiFireConfig.class) {
			if (settings == null)
				settings = load();
			return settings;
		}
	}

	private static Settings load() {
		try (InputStream input = KiFireConfig.class.getResourceAsStream(RESOURCE)) {
			if (input == null)
				throw new IOException("Missing " + RESOURCE);
			try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
				JsonElement root = JsonParser.parseReader(reader);
				if (!root.isJsonObject())
					throw new IllegalArgumentException("The root value must be a JSON object");
				JsonObject json = root.getAsJsonObject();
				Settings loaded = new Settings(
						readInteger(json, "fire_duration_seconds", 1, 3600),
						readDecimal(json, "activation_exhaustion", 0.0, 40.0),
						readInteger(json, "rotten_flesh_extension_seconds", 0, 3600),
						readBoolean(json, "ender_pearl_escape_enabled"),
						readDecimal(json, "ender_pearl_escape_extra_distance_blocks", 0.0, 10.0),
						readInteger(json, "jump_presses_to_activate", 1, 10),
						readInteger(json, "jump_hold_ticks", 1, 1200),
						readInteger(json, "crouch_hold_ticks", 1, 1200),
						readBoolean(json, "auto_sprint"),
						readDecimal(json, "sprint_speed_bonus", 0.0, 2.0),
						readDecimal(json, "jump_height_bonus_blocks", 0.0, 10.0),
						readInteger(json, "knockback_bonus_levels", 0, 10),
						readVisualScale(json, "fire_visual_scale", DEFAULT_VISUAL_SCALE),
						readVisualScale(json, "fire_first_person_scale", DEFAULT_FIRST_PERSON_SCALE),
						readInteger(json, "boss_day_activations_required", 1, 100),
						readInteger(json, "boss_spawn_min_distance_blocks", 1, 64),
						readInteger(json, "boss_spawn_max_distance_blocks", 1, 96),
						readDecimal(json, "boss_max_health", 1.0, 1000.0),
						readDecimal(json, "boss_attack_damage", 0.0, 100.0),
						readDecimal(json, "boss_movement_speed", 0.1, 2.0));
				if (loaded.bossSpawnMinDistanceBlocks() > loaded.bossSpawnMaxDistanceBlocks())
					throw new IllegalArgumentException("boss_spawn_min_distance_blocks cannot exceed boss_spawn_max_distance_blocks");
				BlackCandleMod.LOGGER.info("Blackfire config loaded: duration={}s, crouchHold={} ticks, autoSprint={}, speedBonus={}, jumpHeightBonus={} blocks, knockbackBonus={}",
						loaded.fireDurationSeconds(), loaded.crouchHoldTicks(), loaded.autoSprint(),
						loaded.sprintSpeedBonus(), loaded.jumpHeightBonusBlocks(), loaded.knockbackBonusLevels());
				return loaded;
			}
		} catch (IOException | JsonParseException | IllegalArgumentException exception) {
			BlackCandleMod.LOGGER.error("Failed to load " + RESOURCE + "; using default Ki fire settings", exception);
			return DEFAULTS;
		}
	}

	private static int readInteger(JsonObject json, String key, int minimum, int maximum) {
		JsonElement element = json.get(key);
		if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber())
			throw new IllegalArgumentException("Expected integer setting '" + key + "'");
		double value = element.getAsDouble();
		if (!Double.isFinite(value) || value != Math.rint(value) || value < minimum || value > maximum)
			throw new IllegalArgumentException("Setting '" + key + "' must be an integer from " + minimum + " to " + maximum);
		return (int) value;
	}

	private static boolean readBoolean(JsonObject json, String key) {
		JsonElement element = json.get(key);
		if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean())
			throw new IllegalArgumentException("Expected boolean setting '" + key + "'");
		return element.getAsBoolean();
	}

	private static double readDecimal(JsonObject json, String key, double minimum, double maximum) {
		JsonElement element = json.get(key);
		if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber())
			throw new IllegalArgumentException("Expected number setting '" + key + "'");
		double value = element.getAsDouble();
		if (!Double.isFinite(value) || value < minimum || value > maximum)
			throw new IllegalArgumentException("Setting '" + key + "' must be a number from " + minimum + " to " + maximum);
		return value;
	}

	private static double readVisualScale(JsonObject json, String key, double defaultValue) {
		try {
			return readDecimal(json, key, 0.1, 3.0);
		} catch (IllegalArgumentException exception) {
			BlackCandleMod.LOGGER.warn("Invalid or missing {}; using {}", key, defaultValue, exception);
			return defaultValue;
		}
	}

	public record Settings(int fireDurationSeconds, double activationExhaustion, int rottenFleshExtensionSeconds,
			boolean enderPearlEscapeEnabled, double enderPearlEscapeExtraDistanceBlocks,
			int jumpPressesToActivate, int jumpHoldTicks,
			int crouchHoldTicks, boolean autoSprint, double sprintSpeedBonus, double jumpHeightBonusBlocks,
			int knockbackBonusLevels, double fireVisualScale, double fireFirstPersonScale,
			int bossDayActivationsRequired, int bossSpawnMinDistanceBlocks, int bossSpawnMaxDistanceBlocks,
			double bossMaxHealth, double bossAttackDamage, double bossMovementSpeed) {
		public int fireDurationTicks() {
			return fireDurationSeconds * 20;
		}
	}
}
