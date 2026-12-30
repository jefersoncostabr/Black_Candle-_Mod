package net.mcreator.whitherskull;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class DeepImpact {
	private static final int MAX_CROUCH_PRESS_INTERVAL_TICKS = 10;
	private static final int FLAME_BURST_TICKS = 40;
	private static final float IMPACT_EXPLOSION_POWER = 4.0F;
	private static final float IMPACT_TWO_EXPLOSION_POWER = 6.0F;
	private static final AttachmentType<Long> FLAME_BURST_UNTIL = AttachmentType.builder(() -> 0L)
			.sync(ByteBufCodecs.VAR_LONG).build();
	private static final TagKey<Block> BREAKABLE_BLOCKS = BlockTags.create(
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "deep_impact_breakable"));
	private static final TagKey<Block> IMPACT_TWO_SOILS = BlockTags.create(
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "deep_impact_two_soils"));
	private static final TagKey<Item> WEAPONS = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "deep_impact_weapons"));
	private static final Map<ServerPlayer, CrouchGesture> CROUCH_GESTURES = new IdentityHashMap<>();
	private static final ThreadLocal<Set<BlockPos>> IMPACT_COBWEBS = new ThreadLocal<>();
	private static final ExplosionDamageCalculator IMPACT_DAMAGE_CALCULATOR = damageCalculator(false);
	private static final ExplosionDamageCalculator IMPACT_TWO_DAMAGE_CALCULATOR = damageCalculator(true);

	private DeepImpact() {
	}

	private static ExplosionDamageCalculator damageCalculator(boolean impactTwo) {
		return new ExplosionDamageCalculator() {
			@Override
			public boolean shouldBlockExplode(Explosion explosion, BlockGetter level, BlockPos pos,
					BlockState state, float power) {
				boolean breakable = isBlockAllowedForImpact(state, impactTwo);
				Set<BlockPos> cobwebs = IMPACT_COBWEBS.get();
				if (breakable && state.is(Blocks.COBWEB) && cobwebs != null)
					cobwebs.add(pos.immutable());
				return breakable;
			}

			@Override
			public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
				return entity instanceof LivingEntity;
			}

			@Override
			public float getKnockbackMultiplier(Entity entity) {
				return super.getKnockbackMultiplier(entity) * (entity instanceof Mob ? 2.0F : 1.0F);
			}

			@Override
			public float getEntityDamageAmount(Explosion explosion, Entity entity, float exposure) {
				return impactTwo && entity instanceof Mob ? 1.0F : 0.5F;
			}
		};
	}

	public static boolean isBlockAllowedForImpact(BlockState state, boolean impactTwo) {
		boolean soil = state.is(IMPACT_TWO_SOILS) || state.is(Blocks.DIRT);
		return impactTwo && soil
				|| !soil && (state.is(BREAKABLE_BLOCKS) || state.is(Blocks.SAND) || state.is(Blocks.GRAVEL));
	}

	@SubscribeEvent
	public static void registerAttachment(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
				Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "deep_impact_flame_until"), () -> FLAME_BURST_UNTIL);
	}

	public static float flameBurstProgress(Player player, float partialTick) {
		Long until = player.getExistingDataOrNull(FLAME_BURST_UNTIL);
		if (until == null)
			return 0.0F;
		float remaining = Mth.clamp((until - player.level().getGameTime() - partialTick) / FLAME_BURST_TICKS, 0.0F, 1.0F);
		return remaining * remaining * (3.0F - 2.0F * remaining);
	}

	public static void onBlackfireActivated(ServerPlayer player) {
		CrouchGesture gesture = CROUCH_GESTURES.computeIfAbsent(player, ignored -> new CrouchGesture());
		gesture.resetSequence();
		gesture.crouchHeld = player.getLastClientInput().shift();
	}

	public static void tick(ServerPlayer player) {
		CrouchGesture gesture = CROUCH_GESTURES.computeIfAbsent(player, ignored -> new CrouchGesture());
		boolean crouchHeld = player.getLastClientInput().shift();
		boolean crouchPressed = crouchHeld && !gesture.crouchHeld;
		gesture.crouchHeld = crouchHeld;
		if (!player.isAlive() || player.isSpectator() || !KiFire.isVisible(player) || !hasValidMainHand(player)) {
			gesture.resetSequence();
			return;
		}
		if (!crouchPressed)
			return;

		long gameTime = player.level().getGameTime();
		if (gesture.crouchPresses > 0
				&& gameTime - gesture.lastCrouchPressTick > MAX_CROUCH_PRESS_INTERVAL_TICKS)
			gesture.resetSequence();
		gesture.crouchPresses++;
		gesture.lastCrouchPressTick = gameTime;
		if (gesture.crouchPresses >= 3) {
			trigger(player);
			gesture.resetSequence();
		}
	}

	private static boolean hasValidMainHand(ServerPlayer player) {
		ItemStack item = player.getMainHandItem();
		return item.isEmpty() || item.is(WEAPONS);
	}

	private static void trigger(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		boolean impactTwo = BlackfireTwo.isActive(player);
		Set<BlockPos> cobwebs = new HashSet<>();
		player.setData(FLAME_BURST_UNTIL, level.getGameTime() + FLAME_BURST_TICKS);
		IMPACT_COBWEBS.set(cobwebs);
		try {
			level.explode(player, null, impactTwo ? IMPACT_TWO_DAMAGE_CALCULATOR : IMPACT_DAMAGE_CALCULATOR,
					player.getX(), player.getY(), player.getZ(),
					impactTwo ? IMPACT_TWO_EXPLOSION_POWER : IMPACT_EXPLOSION_POWER,
					false, Level.ExplosionInteraction.TNT);
		} finally {
			IMPACT_COBWEBS.remove();
		}
	}

	@SubscribeEvent
	public static void dropCobwebAsBlock(BlockDropsEvent event) {
		Set<BlockPos> cobwebs = IMPACT_COBWEBS.get();
		if (cobwebs == null || !event.getState().is(Blocks.COBWEB) || !cobwebs.remove(event.getPos()))
			return;

		event.getDrops().clear();
		BlockPos pos = event.getPos();
		event.getDrops().add(new ItemEntity(event.getLevel(),
				pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
				new ItemStack(Blocks.COBWEB.asItem())));
	}

	@SubscribeEvent
	public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player)
			CROUCH_GESTURES.remove(player);
	}

	private static final class CrouchGesture {
		private boolean crouchHeld;
		private int crouchPresses;
		private long lastCrouchPressTick = Long.MIN_VALUE;

		private void resetSequence() {
			crouchPresses = 0;
			lastCrouchPressTick = Long.MIN_VALUE;
		}
	}
}
