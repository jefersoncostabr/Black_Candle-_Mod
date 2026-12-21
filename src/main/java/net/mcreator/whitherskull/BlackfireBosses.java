package net.mcreator.whitherskull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class BlackfireBosses {
	private static final long TICKS_PER_DAY = 24000L;
	private static final int SPAWN_ATTEMPTS = 24;
	private static final int BOSS_SCAN_RADIUS = 128;
	private static final String ACTIVATION_DAY_PREFIX = "black_candle_bf_activation_day:";
	private static final String ACTIVATION_COUNT_PREFIX = "black_candle_bf_activation_count:";
	private static final String SPAWNED_DAY_PREFIX = "black_candle_bf_boss_spawned_day:";
	private static final String BOSS_TAG = "black_candle_blackfire_boss";
	private static final String REACTIVATION_USED_TAG = "black_candle_blackfire_reactivation_used";

	private BlackfireBosses() {
	}

	public static void recordActivation(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		if (BlackCandleConditions.isNight(level))
			return;

		long day = currentDay(level);
		long recordedDay = taggedNumber(player, ACTIVATION_DAY_PREFIX, Long.MIN_VALUE);
		int count = 0;
		if (recordedDay == day)
			count = taggedNumber(player, ACTIVATION_COUNT_PREFIX, 0);
		else
			removeNumberTags(player, ACTIVATION_DAY_PREFIX, ACTIVATION_COUNT_PREFIX);

		int required = BlackfireBossConfig.get().dayActivationsRequired();
		boolean newlyQualified = count < required && count + 1 >= required;
		count = Math.min(required, count + 1);
		replaceNumberTag(player, ACTIVATION_DAY_PREFIX, day);
		replaceNumberTag(player, ACTIVATION_COUNT_PREFIX, count);
		if (newlyQualified)
			player.sendOverlayMessage(Component.literal("O Blackfire chamou algo na noite..."));
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post event) {
		if (event.getServer().getTickCount() % 10 != 0)
			return;

		Set<Mob> inspectedBosses = new HashSet<>();
		for (ServerLevel level : event.getServer().getAllLevels()) {
			for (ServerPlayer player : level.players()) {
				if (player.isAlive() && !player.isSpectator() && BlackCandleConditions.isNight(level))
					trySpawnBoss(player, level);

				for (Mob mob : level.getEntitiesOfClass(Mob.class,
						player.getBoundingBox().inflate(BOSS_SCAN_RADIUS),
						BlackfireBosses::isBlackfireBoss)) {
					if (inspectedBosses.add(mob))
						maintainBoss(mob, level);
				}
			}
		}
	}

	@SubscribeEvent
	public static void preventFireDamage(LivingIncomingDamageEvent event) {
		if (isTaggedBlackfireBoss(event.getEntity()) && event.getSource().is(DamageTypes.ON_FIRE))
			event.setCanceled(true);
	}

	public static boolean isBlackfireBoss(Object entity) {
		return isTaggedBlackfireBoss(entity);
	}

	public static boolean isClientBlackfireBoss(Object entity) {
		if (isTaggedBlackfireBoss(entity))
			return true;
		if (!(entity instanceof Mob mob))
			return false;
		Component customName = mob.getCustomName();
		return customName != null
				&& ("Lord Zumbi".equals(customName.getString())
						|| "Lord Esqueleto".equals(customName.getString())
						|| "Zumbi de Blackfire".equals(customName.getString())
						|| "Esqueleto de Blackfire".equals(customName.getString()));
	}

	private static boolean isTaggedBlackfireBoss(Object entity) {
		return entity instanceof Mob mob && mob.entityTags().contains(BOSS_TAG);
	}

	private static void trySpawnBoss(ServerPlayer player, ServerLevel level) {
		BlackfireBossConfig.Settings settings = BlackfireBossConfig.get();
		long day = currentDay(level);
		if (taggedNumber(player, ACTIVATION_DAY_PREFIX, Long.MIN_VALUE) != day
				|| taggedNumber(player, ACTIVATION_COUNT_PREFIX, 0) < settings.dayActivationsRequired()
				|| hasNumberTag(player, SPAWNED_DAY_PREFIX, day)
				|| !level.getGameRules().get(GameRules.SPAWN_MOBS))
			return;

		EntityType<? extends Mob> bossType = level.getRandom().nextBoolean()
				? EntityTypes.ZOMBIE
				: EntityTypes.SKELETON;
		BlockPos position = findSpawnPosition(level, player, bossType, settings);
		if (position == null)
			return;

		Mob boss = bossType.spawn(level, position, EntitySpawnReason.EVENT);
		if (boss == null) {
			BlackCandleMod.LOGGER.warn("Failed to spawn qualified Blackfire boss for {}", player.getName().getString());
			return;
		}

		configureBoss(boss, player, settings);
		replaceNumberTag(player, SPAWNED_DAY_PREFIX, day);
		player.sendSystemMessage(Component.literal("Um "
				+ (bossType == EntityTypes.ZOMBIE ? "Lord Zumbi" : "Lord Esqueleto")
				+ " surgiu durante a noite!"));
		BlackCandleMod.LOGGER.info("Spawned Blackfire {} boss for player {} at {}",
				bossType == EntityTypes.ZOMBIE ? "zombie" : "skeleton", player.getName().getString(),
				position.toShortString());
	}

	private static void configureBoss(Mob boss, ServerPlayer owner, BlackfireBossConfig.Settings settings) {
		boss.addTag(BOSS_TAG);
		boss.setPersistenceRequired();
		boss.setCustomName(Component.literal(boss.getType() == EntityTypes.ZOMBIE
				? "Lord Zumbi"
				: "Lord Esqueleto"));
		boss.setCustomNameVisible(true);
		boss.setGlowingTag(true);

		setBaseValue(boss, Attributes.MAX_HEALTH, settings.maxHealth());
		setBaseValue(boss, Attributes.ATTACK_DAMAGE, settings.attackDamage());
		setBaseValue(boss, Attributes.MOVEMENT_SPEED, settings.movementSpeed());
		boss.setHealth(boss.getMaxHealth());
		boss.setTarget(owner);
		activateBlackfire(boss);
	}

	private static void setBaseValue(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
			double value) {
		AttributeInstance instance = mob.getAttribute(attribute);
		if (instance != null)
			instance.setBaseValue(value);
	}

	private static BlockPos findSpawnPosition(ServerLevel level, ServerPlayer player,
			EntityType<? extends Mob> bossType, BlackfireBossConfig.Settings settings) {
		for (int attempt = 0; attempt < SPAWN_ATTEMPTS; attempt++) {
			double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
			double range = settings.spawnMinDistanceBlocks()
					+ level.getRandom().nextDouble()
							* (settings.spawnMaxDistanceBlocks() - settings.spawnMinDistanceBlocks());
			int x = (int) Math.floor(player.getX() + Math.cos(angle) * range);
			int z = (int) Math.floor(player.getZ() + Math.sin(angle) * range);
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			BlockPos position = new BlockPos(x, y, z);
			if (!level.hasChunkAt(position)
					|| !level.noCollision(bossType.getSpawnAABB(x + 0.5, y, z + 0.5)))
				continue;
			return position;
		}
		return null;
	}

	private static void maintainBoss(Mob boss, ServerLevel level) {
		if (!boss.isAlive() || boss.isRemoved())
			return;

		if (!boss.isOnFire()) {
			if (!boss.entityTags().contains(REACTIVATION_USED_TAG)) {
				boss.addTag(REACTIVATION_USED_TAG);
				activateBlackfire(boss);
				level.sendParticles(ParticleTypes.LARGE_SMOKE, boss.getX(), boss.getY() + 1.0,
						boss.getZ(), 12, 0.4, 0.6, 0.4, 0.02);
				BlackCandleMod.LOGGER.info("Blackfire boss {} used its single reactivation", boss.getUUID());
			}
		} else if (boss.getRemainingFireTicks() < 100) {
			activateBlackfire(boss);
		}

		if (boss.getRemainingFireTicks() > 0 && level.getGameTime() % 20L == 0L)
			level.sendParticles(ParticleTypes.SMOKE, boss.getX(), boss.getY() + boss.getBbHeight() * 0.6,
					boss.getZ(), 2, 0.3, 0.3, 0.3, 0.01);
	}

	private static void activateBlackfire(Mob boss) {
		boss.setRemainingFireTicks(Integer.MAX_VALUE);
	}

	private static long currentDay(ServerLevel level) {
		return Math.floorDiv(level.getOverworldClockTime(), TICKS_PER_DAY);
	}

	private static boolean hasNumberTag(ServerPlayer player, String prefix, long value) {
		return player.entityTags().contains(prefix + value);
	}

	private static void replaceNumberTag(ServerPlayer player, String prefix, long value) {
		removeNumberTags(player, prefix);
		player.addTag(prefix + value);
	}

	private static void removeNumberTags(ServerPlayer player, String... prefixes) {
		List<String> tags = new ArrayList<>(player.entityTags());
		for (String tag : tags) {
			for (String prefix : prefixes) {
				if (tag.startsWith(prefix)) {
					player.removeTag(tag);
					break;
				}
			}
		}
	}

	private static int taggedNumber(ServerPlayer player, String prefix, int defaultValue) {
		Long value = taggedNumberValue(player, prefix);
		if (value == null || value > Integer.MAX_VALUE)
			return defaultValue;
		return value.intValue();
	}

	private static long taggedNumber(ServerPlayer player, String prefix, long defaultValue) {
		Long value = taggedNumberValue(player, prefix);
		return value == null ? defaultValue : value;
	}

	private static Long taggedNumberValue(ServerPlayer player, String prefix) {
		for (String tag : new ArrayList<>(player.entityTags())) {
			if (!tag.startsWith(prefix))
				continue;
			try {
				return Long.parseLong(tag.substring(prefix.length()));
			} catch (NumberFormatException exception) {
				BlackCandleMod.LOGGER.error("Invalid numeric Blackfire boss tag '{}'; removing it", tag);
				player.removeTag(tag);
			}
		}
		return null;
	}
}
