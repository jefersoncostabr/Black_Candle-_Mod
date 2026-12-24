package net.mcreator.whitherskull;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.Commands;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gamerules.GameRules;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class BlackCandleZombieSpawner {
	private static final int TICKS_PER_SECOND = 20;
	private static final int MAX_SCAN_INTERVAL_SECONDS = 60;
	private static final int MAX_SPAWN_INTERVAL_SECONDS = 86400;
	private static final int MAX_PLAYER_ACTIVATION_RADIUS = 64;
	private static final int MAX_SPAWN_SEARCH_RADIUS = 16;
	private static final int MAX_ZOMBIES_PER_ATTEMPT = 6;
	private static final int SPAWN_SEARCH_ATTEMPTS_PER_ZOMBIE = 128;
	private static final int DIAGNOSTIC_LOG_INTERVAL_TICKS = 200;
	private static final String SPAWN_MESSAGE = "Apareceu o zumbi: Black Candle";
	private static volatile boolean debugEnabled;
	private static final Map<ServerLevel, Map<BlockPos, Long>> NEXT_ATTEMPT_TICKS = new WeakHashMap<>();
	private static final Map<ServerLevel, Long> NEXT_SCAN_LOG_TICKS = new WeakHashMap<>();
	private static final Map<ServerLevel, Map<BlockPos, Long>> NEXT_CANDLE_LOG_TICKS = new WeakHashMap<>();
	private static SpawnSettings settings;
	private static boolean settingsLoadAttempted;

	private BlackCandleZombieSpawner() {
	}

	@SubscribeEvent
	public static void registerCommands(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("debug")
				.then(Commands.literal("zumbis").executes(context -> {
					debugEnabled = !debugEnabled;
					context.getSource().sendSuccess(() -> Component.literal(
							"Debug de zumbis " + (debugEnabled ? "ativado" : "desativado") + "."), true);
					return 1;
				})));
	}

	@SubscribeEvent
	public static void onServerTick(ServerTickEvent.Post event) {
		SpawnSettings currentSettings = getSettings();
		if (currentSettings == null
				|| event.getServer().getTickCount() % currentSettings.scanIntervalTicks() != 0)
			return;

		for (ServerLevel level : event.getServer().getAllLevels()) {
			if (!level.players().isEmpty())
				scanLevel(level, currentSettings);
		}
	}

	private static void scanLevel(ServerLevel level, SpawnSettings currentSettings) {
		long gameTime = level.getGameTime();
		Map<BlockPos, Long> nextAttemptTicks = NEXT_ATTEMPT_TICKS.computeIfAbsent(level, ignored -> new HashMap<>());
		nextAttemptTicks.entrySet().removeIf(entry -> entry.getValue() <= gameTime);
		logScannerStatus(level, gameTime);

		Block blackCandle = Blocks.DYED_CANDLE.pick(DyeColor.BLACK);
		Set<BlockPos> checkedCandles = new HashSet<>();
		for (ServerPlayer player : level.players()) {
			if (!player.isAlive() || player.isSpectator())
				continue;
			scanAroundPlayer(level, player, gameTime, checkedCandles, nextAttemptTicks, blackCandle, currentSettings);
		}
	}

	private static void scanAroundPlayer(ServerLevel level, ServerPlayer player, long gameTime,
			Set<BlockPos> checkedCandles, Map<BlockPos, Long> nextAttemptTicks, Block blackCandle,
			SpawnSettings currentSettings) {
		Map<BlockPos, Long> nextCandleLogTicks = NEXT_CANDLE_LOG_TICKS.computeIfAbsent(level, ignored -> new HashMap<>());
		nextCandleLogTicks.entrySet().removeIf(entry -> entry.getValue() <= gameTime);
		BlockPos playerPos = player.blockPosition();
		int radius = currentSettings.playerActivationRadius();
		int radiusSquared = radius * radius;
		BlockPos.MutableBlockPos scanPos = new BlockPos.MutableBlockPos();

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (dx * dx + dy * dy + dz * dz > radiusSquared)
						continue;

					int y = playerPos.getY() + dy;
					if (y < level.getMinY() || y >= level.getMaxY())
						continue;

					scanPos.set(playerPos.getX() + dx, y, playerPos.getZ() + dz);
					if (!level.hasChunkAt(scanPos))
						continue;

					BlockState state = level.getBlockState(scanPos);
					if (!state.is(blackCandle) || !state.getValue(BlockStateProperties.LIT))
						continue;

					BlockPos candlePos = scanPos.immutable();
					if (player.distanceToSqr(candlePos.getX() + 0.5, candlePos.getY() + 0.5, candlePos.getZ() + 0.5)
							> radiusSquared || !checkedCandles.add(candlePos))
						continue;

					boolean logCandle = shouldLogCandle(nextCandleLogTicks, candlePos, gameTime);
					if (logCandle && debugEnabled) {
						BlackCandleMod.LOGGER.info(
								"[ZombieSpawnDebug] lit black candle detected at {} near player {} in {}",
								candlePos.toShortString(), player.getName().getString(), level.dimension());
						sendDiagnosticMessage(level, candlePos, currentSettings,
								"[Teste Black Candle] Vela preta acesa detectada em " + candlePos.toShortString());
					}

					if (!level.getGameRules().get(GameRules.SPAWN_MOBS)) {
						if (logCandle && debugEnabled)
							BlackCandleMod.LOGGER.info("[ZombieSpawnDebug] mob spawning is disabled by gamerule");
						continue;
					}

					Long nextAttemptTick = nextAttemptTicks.get(candlePos);
					if (nextAttemptTick != null) {
						if (logCandle && debugEnabled) {
							BlackCandleMod.LOGGER.info("[ZombieSpawnDebug] candle {} is on cooldown for {} more ticks",
									candlePos.toShortString(), nextAttemptTick - gameTime);
						}
						continue;
					}

					nextAttemptTicks.put(candlePos, gameTime + currentSettings.spawnIntervalTicks());
					sendDiagnosticMessage(level, candlePos, currentSettings,
							"[Teste Black Candle] Contagem iniciada para a vela em " + candlePos.toShortString()
									+ ". Proxima tentativa em pelo menos "
									+ currentSettings.spawnIntervalTicks() / TICKS_PER_SECOND + " segundos.");
					spawnAroundCandle(level, candlePos, currentSettings);
				}
			}
		}
	}

	private static void sendDiagnosticMessage(ServerLevel level, BlockPos candlePos, SpawnSettings currentSettings, String text) {
		if (!debugEnabled)
			return;
		int radiusSquared = currentSettings.playerActivationRadius() * currentSettings.playerActivationRadius();
		Component message = Component.literal(text);
		for (ServerPlayer player : level.players()) {
			if (player.isAlive() && !player.isSpectator()
					&& player.distanceToSqr(candlePos.getX() + 0.5, candlePos.getY() + 0.5,
							candlePos.getZ() + 0.5) <= radiusSquared)
				player.sendSystemMessage(message);
		}
	}

	private static void spawnAroundCandle(ServerLevel level, BlockPos candlePos, SpawnSettings currentSettings) {
		SpawnSearchResult result = findValidSpawnPositions(level, candlePos, currentSettings);
		if (debugEnabled) BlackCandleMod.LOGGER.info(
				"[ZombieSpawnDebug] candle {} search: sampled={}, valid={}, tooBright={}, invalidPlacement={}, invalidMobRules={}, obstructed={}, unloaded={}",
				candlePos.toShortString(), result.sampledPositions(), result.validPositions().size(), result.tooBright(), result.invalidPlacement(),
				result.invalidMobRules(), result.obstructed(), result.unloaded());
		sendDiagnosticMessage(level, candlePos, currentSettings,
				"[Teste Black Candle] Tentativa em " + candlePos.toShortString()
						+ ": posicoes amostradas=" + result.sampledPositions()
						+ ", validas=" + result.validPositions().size()
						+ ", luz acima de " + currentSettings.maxLightLevel() + "=" + result.tooBright()
						+ ", solo ou espaco invalidos=" + result.invalidPlacement()
						+ ", regras=" + result.invalidMobRules()
						+ ", colisoes=" + result.obstructed()
						+ ", chunks descarregados=" + result.unloaded() + ".");

		List<BlockPos> validPositions = new ArrayList<>(result.validPositions());
		for (int spawned = 0; spawned < currentSettings.zombiesPerAttempt() && !validPositions.isEmpty(); spawned++) {
			int index = level.getRandom().nextInt(validPositions.size());
			BlockPos spawnPos = validPositions.remove(index);
			var zombie = EntityTypes.ZOMBIE.spawn(level, spawnPos, EntitySpawnReason.NATURAL);
			if (zombie != null && zombie.isAddedToLevel() && !zombie.isRemoved()) {
				if (debugEnabled) BlackCandleMod.LOGGER.info("[ZombieSpawnDebug] zombie spawned at {}", spawnPos.toShortString());
				sendSpawnMessage(level, candlePos, spawnPos, currentSettings);
			} else {
				if (debugEnabled) BlackCandleMod.LOGGER.warn("[ZombieSpawnDebug] zombie was not added to the world at {}", spawnPos.toShortString());
				sendDiagnosticMessage(level, candlePos, currentSettings,
						"[Teste Black Candle] Falha ao adicionar zumbi em " + spawnPos.toShortString() + ".");
			}
		}
	}

	private static void sendSpawnMessage(ServerLevel level, BlockPos candlePos, BlockPos spawnPos, SpawnSettings currentSettings) {
		if (!debugEnabled)
			return;
		double x = candlePos.getX() + 0.5;
		double y = candlePos.getY() + 0.5;
		double z = candlePos.getZ() + 0.5;
		double activationRadiusSquared = currentSettings.playerActivationRadius() * currentSettings.playerActivationRadius();
		Component diagnostic = Component.literal("[Teste Black Candle] Zumbi criado pelo mod em " + spawnPos.toShortString());

		for (ServerPlayer player : level.players()) {
			if (player.isAlive() && !player.isSpectator()
					&& player.distanceToSqr(x, y, z) <= activationRadiusSquared) {
				player.sendOverlayMessage(Component.literal(SPAWN_MESSAGE));
				player.sendSystemMessage(diagnostic);
			}
		}
	}

	private static SpawnSearchResult findValidSpawnPositions(ServerLevel level, BlockPos candlePos,
			SpawnSettings currentSettings) {
		List<BlockPos> positions = new ArrayList<>();
		Set<BlockPos> sampled = new HashSet<>();
		int tooBright = 0;
		int invalidPlacement = 0;
		int invalidMobRules = 0;
		int obstructed = 0;
		int unloaded = 0;
		int radius = currentSettings.spawnSearchRadius();
		int radiusSquared = radius * radius;
		int targetPositions = currentSettings.zombiesPerAttempt();
		int maxAttempts = targetPositions * SPAWN_SEARCH_ATTEMPTS_PER_ZOMBIE;

		for (int attempt = 0; attempt < maxAttempts && positions.size() < targetPositions; attempt++) {
			int dx = level.getRandom().nextInt(radius * 2 + 1) - radius;
			int dy = level.getRandom().nextInt(radius * 2 + 1) - radius;
			int dz = level.getRandom().nextInt(radius * 2 + 1) - radius;
			if (dx * dx + dy * dy + dz * dz > radiusSquared)
				continue;

			int y = candlePos.getY() + dy;
			if (y < level.getMinY() || y >= level.getMaxY())
				continue;

			BlockPos candidate = candlePos.offset(dx, dy, dz);
			if (!sampled.add(candidate))
				continue;
			if (!level.hasChunkAt(candidate)) {
				unloaded++;
				continue;
			}
			if (level.getMaxLocalRawBrightness(candidate) > currentSettings.maxLightLevel()) {
				tooBright++;
				continue;
			}
			if (!SpawnPlacements.isSpawnPositionOk(EntityTypes.ZOMBIE, level, candidate)) {
				invalidPlacement++;
				continue;
			}
			if (!Mob.checkMobSpawnRules(EntityTypes.ZOMBIE, level, EntitySpawnReason.NATURAL,
					candidate, level.getRandom())) {
				invalidMobRules++;
				continue;
			}
			if (!level.noCollision(EntityTypes.ZOMBIE.getSpawnAABB(candidate.getX() + 0.5,
					candidate.getY(), candidate.getZ() + 0.5))) {
				obstructed++;
				continue;
			}

			positions.add(candidate);
		}

		return new SpawnSearchResult(positions, sampled.size(), tooBright, invalidPlacement,
				invalidMobRules, obstructed, unloaded);
	}

	private static void logScannerStatus(ServerLevel level, long gameTime) {
		if (!debugEnabled)
			return;
		long nextLogTick = NEXT_SCAN_LOG_TICKS.getOrDefault(level, Long.MIN_VALUE);
		if (gameTime < nextLogTick)
			return;

		NEXT_SCAN_LOG_TICKS.put(level, gameTime + DIAGNOSTIC_LOG_INTERVAL_TICKS);
		BlackCandleMod.LOGGER.info("[ZombieSpawnDebug] scanning dimension={} players={} tick={}",
				level.dimension(), level.players().size(), gameTime);
	}

	private static boolean shouldLogCandle(Map<BlockPos, Long> nextCandleLogTicks, BlockPos candlePos, long gameTime) {
		if (!debugEnabled)
			return false;
		long nextLogTick = nextCandleLogTicks.getOrDefault(candlePos, Long.MIN_VALUE);
		if (gameTime < nextLogTick)
			return false;

		nextCandleLogTicks.put(candlePos, gameTime + DIAGNOSTIC_LOG_INTERVAL_TICKS);
		return true;
	}

	private static SpawnSettings getSettings() {
		if (settingsLoadAttempted)
			return settings;

		settingsLoadAttempted = true;
		try {
			settings = loadSettings();
			if (debugEnabled) BlackCandleMod.LOGGER.info(
					"[ZombieSpawnDebug] config loaded: scan={} ticks, cooldown={} ticks, playerRadius={}, searchRadius={}, maxLight={}, count={}",
					settings.scanIntervalTicks(), settings.spawnIntervalTicks(), settings.playerActivationRadius(),
					settings.spawnSearchRadius(), settings.maxLightLevel(), settings.zombiesPerAttempt());
		} catch (IOException | JsonParseException | IllegalArgumentException exception) {
			BlackCandleMod.LOGGER.error("Failed to load /zombie_spawn.json; zombie spawning is disabled", exception);
		}
		return settings;
	}

	private static SpawnSettings loadSettings() throws IOException {
		try (InputStream input = BlackCandleZombieSpawner.class.getResourceAsStream("/zombie_spawn.json")) {
			if (input == null)
				throw new IOException("Missing /zombie_spawn.json in the mod resources");

			try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
				JsonElement root = JsonParser.parseReader(reader);
				if (!root.isJsonObject())
					throw new IllegalArgumentException("The root value must be a JSON object");

				JsonObject json = root.getAsJsonObject();
				int scanIntervalSeconds = readInteger(json, "scan_interval_seconds", 1, MAX_SCAN_INTERVAL_SECONDS);
				int spawnIntervalSeconds = readInteger(json, "spawn_interval_seconds", 1, MAX_SPAWN_INTERVAL_SECONDS);
				int playerActivationRadius = readInteger(json, "player_activation_radius", 1, MAX_PLAYER_ACTIVATION_RADIUS);
				int spawnSearchRadius = readInteger(json, "spawn_search_radius", 1, MAX_SPAWN_SEARCH_RADIUS);
				int zombiesPerAttempt = readInteger(json, "zombies_per_attempt", 1, MAX_ZOMBIES_PER_ATTEMPT);
				int maxLightLevel = readInteger(json, "max_light_level", 0, 15);

				return new SpawnSettings(scanIntervalSeconds * TICKS_PER_SECOND,
						spawnIntervalSeconds * TICKS_PER_SECOND, playerActivationRadius, spawnSearchRadius,
						zombiesPerAttempt, maxLightLevel);
			}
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

	private record SpawnSettings(int scanIntervalTicks, int spawnIntervalTicks, int playerActivationRadius,
			int spawnSearchRadius, int zombiesPerAttempt, int maxLightLevel) {
	}

	private record SpawnSearchResult(List<BlockPos> validPositions, int sampledPositions, int tooBright,
			int invalidPlacement, int invalidMobRules, int obstructed, int unloaded) {
	}
}
