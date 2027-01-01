package net.mcreator.whitherskull;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.mcreator.whitherskull.init.BlackCandleModItems;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class KiFire {
	private static final Identifier ATTACHMENT_ID = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "ki_fire");
	private static final Identifier LEVITATION_ATTACHMENT_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "ki_fire_levitation");
	private static final Identifier LEVITATION_CONTROL_SUPPRESSED_UNTIL_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "ki_fire_levitation_suppressed_until");
	private static final Identifier SLOW_FALL_ATTACHMENT_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "ki_fire_slow_fall");
	private static final Identifier BLACKFIRE_AURA_ATTACHMENT_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "blackfire_aura_active");
	private static final Identifier BLACKFIRE_AURA_BONUS_STEPS_ATTACHMENT_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "blackfire_aura_bonus_steps");
	private static final Identifier BLACKFIRE_AURA_CONCENTRATING_ATTACHMENT_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "blackfire_aura_concentrating");
	private static final Identifier SPRINT_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "ki_fire_sprint_speed");
	private static final Identifier BLACKFIRE_AURA_ATTACK_DAMAGE_MODIFIER_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "blackfire_aura_attack_damage");
	private static final Identifier BLACKFIRE_AURA_ARMOR_MODIFIER_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "blackfire_aura_armor");
	private static final Identifier BLACKFIRE_TWO_ATTACK_DAMAGE_MODIFIER_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "blackfire_two_attack_damage");
	private static final Identifier BLACKFIRE_TWO_ARMOR_MODIFIER_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "blackfire_two_armor");
	private static final Identifier BLACKFIRE_TWO_GLIDING_FLIGHT_MODIFIER_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "blackfire_two_gliding_flight");
	private static final Identifier LEVITATION_FORWARD_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "levitation_forward_speed");
	private static final Identifier DEFENSE_MODIFIER_ID = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "ki_fire_defense");
	private static final TagKey<Block> BLACKFIRE_PLANTS = BlockTags.create(
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "blackfire_plants"));
	private static final int PLANT_BREAK_RADIUS = 2;
	private static final int PLANT_SCAN_INTERVAL_TICKS = 5;
	private static final int MAX_USE_PRESS_INTERVAL_TICKS = 10;
	private static final double LEVITATION_SPEED = 0.0;
	private static final double LEVITATION_BOOST_SPEED = 0.32;
	private static final double LEVITATION_HELD_JUMP_SPEED = 0.18;
	private static final double LEVITATION_DESCEND_SPEED = -0.12;
	private static final int LEVITATION_DOUBLE_PRESS_TICKS = 8;
	private static final int LEVITATION_ACTIVATION_GRACE_TICKS = 4;
	private static final int LEVITATION_BOOST_TICKS = 4;
	private static final double BLACKFIRE_EXHAUSTED_FALL_SPEED = -0.05;
	private static final int BLACKFIRE_EXHAUSTED_FALL_TICKS = 40;
	private static final int BLACKFIRE_TWO_DEMOTION_BONUS_TICKS = 10 * 20;
	private static final int BLACKFIRE_AURA_CHARGE_INTERVAL_TICKS = 30;
	private static final int BLACKFIRE_AURA_BASE_BONUS_STEPS = 2;
	private static final int BLACKFIRE_AURA_MAX_BONUS_STEPS = 6;
	// Regeneração obscura: comer carne podre concede 30 s, ou 60 s se o Blackfire estiver ativo.
	private static final int ROTTEN_FLESH_REGEN_TICKS = 600;
	private static final int BLACKFIRE_ROTTEN_FLESH_REGEN_TICKS = 1200;
	private static final AttachmentType<Boolean> FIRE = AttachmentType.builder(() -> false)
			.sync(ByteBufCodecs.BOOL).build();
	private static final AttachmentType<Boolean> LEVITATING = AttachmentType.builder(() -> false)
			.sync(ByteBufCodecs.BOOL).build();
	private static final AttachmentType<Long> LEVITATION_CONTROL_SUPPRESSED_UNTIL = AttachmentType.builder(() -> 0L)
			.sync(ByteBufCodecs.VAR_LONG).build();
	private static final AttachmentType<Boolean> SLOW_FALL = AttachmentType.builder(() -> false)
			.sync(ByteBufCodecs.BOOL).build();
	private static final AttachmentType<Boolean> BLACKFIRE_AURA_ACTIVE = AttachmentType.builder(() -> false)
			.sync(ByteBufCodecs.BOOL).build();
	private static final AttachmentType<Integer> BLACKFIRE_AURA_BONUS_STEPS = AttachmentType.builder(() -> 0)
			.sync(ByteBufCodecs.VAR_INT).build();
	private static final AttachmentType<Boolean> BLACKFIRE_AURA_CONCENTRATING = AttachmentType.builder(() -> false)
			.sync(ByteBufCodecs.BOOL).build();
	private static final Map<ServerPlayer, State> ACTIVE = new IdentityHashMap<>();
	private static final Map<ServerPlayer, Integer> SLOW_FALLING = new IdentityHashMap<>();
	private static final Map<ServerPlayer, CrouchToggleGesture> CROUCH_TOGGLE_GESTURES = new IdentityHashMap<>();
	private static final Map<ServerPlayer, UseClickGesture> USE_CLICK_GESTURES = new IdentityHashMap<>();
	private static final Map<ServerPlayer, Double> LAST_GROUND_SPRINT_SPEED = new IdentityHashMap<>();
	private static final Map<ServerPlayer, Integer> FIRE_SOUND_COOLDOWN = new IdentityHashMap<>();
	private static final Map<ServerPlayer, Integer> ROTTEN_FLESH_REGEN = new IdentityHashMap<>();
	private static final Map<ServerPlayer, Boolean> BLACKFIRE_AURA_HOLDING = new IdentityHashMap<>();
	private static final Map<ServerPlayer, Integer> BLACKFIRE_AURA_CHARGE_TICKS = new IdentityHashMap<>();

	private KiFire() {
	}

	public record UseClickInput(boolean pressed) implements CustomPacketPayload {
		public static final Type<UseClickInput> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
				BlackCandleMod.MODID, "blackfire_use_click_input"));
		public static final StreamCodec<? super RegistryFriendlyByteBuf, UseClickInput> STREAM_CODEC =
				ByteBufCodecs.BOOL.map(UseClickInput::new, UseClickInput::pressed);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record BlackfireAuraToggleInput(boolean requested) implements CustomPacketPayload {
		public static final Type<BlackfireAuraToggleInput> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
				BlackCandleMod.MODID, "blackfire_aura_toggle_input"));
		public static final StreamCodec<? super RegistryFriendlyByteBuf, BlackfireAuraToggleInput> STREAM_CODEC =
				ByteBufCodecs.BOOL.map(BlackfireAuraToggleInput::new, BlackfireAuraToggleInput::requested);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record BlackfireAuraHoldInput(boolean held) implements CustomPacketPayload {
		public static final Type<BlackfireAuraHoldInput> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
				BlackCandleMod.MODID, "blackfire_aura_hold_input"));
		public static final StreamCodec<? super RegistryFriendlyByteBuf, BlackfireAuraHoldInput> STREAM_CODEC =
				ByteBufCodecs.BOOL.map(BlackfireAuraHoldInput::new, BlackfireAuraHoldInput::held);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registerAttachment(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ATTACHMENT_ID, () -> FIRE);
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, LEVITATION_ATTACHMENT_ID, () -> LEVITATING);
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
				LEVITATION_CONTROL_SUPPRESSED_UNTIL_ID, () -> LEVITATION_CONTROL_SUPPRESSED_UNTIL);
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SLOW_FALL_ATTACHMENT_ID, () -> SLOW_FALL);
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
				BLACKFIRE_AURA_ATTACHMENT_ID, () -> BLACKFIRE_AURA_ACTIVE);
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
				BLACKFIRE_AURA_BONUS_STEPS_ATTACHMENT_ID, () -> BLACKFIRE_AURA_BONUS_STEPS);
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
				BLACKFIRE_AURA_CONCENTRATING_ATTACHMENT_ID, () -> BLACKFIRE_AURA_CONCENTRATING);
	}

	@SubscribeEvent
	public static void registerPayload(RegisterPayloadHandlersEvent event) {
		var registrar = event.registrar("1");
		registrar.playToServer(LevitationInput.TYPE, LevitationInput.STREAM_CODEC, (payload, context) -> {
			if (context.player() instanceof ServerPlayer player) {
				State state = ACTIVE.get(player);
				if (state != null) {
					boolean previouslyHeld = state.jumpHeld;
					state.jumpHeld = payload.held();
					if (state.jumpHeld && !previouslyHeld)
						onJumpPressed(player);
				}
			}
		});
		registrar.playToServer(UseClickInput.TYPE, UseClickInput.STREAM_CODEC, (payload, context) -> {
			if (payload.pressed() && context.player() instanceof ServerPlayer player)
				handleUseClickInput(player);
		});
		registrar.playToServer(BlackfireAuraToggleInput.TYPE, BlackfireAuraToggleInput.STREAM_CODEC,
				(payload, context) -> {
					if (payload.requested() && context.player() instanceof ServerPlayer player)
						toggleBlackfireAura(player);
				});
		registrar.playToServer(BlackfireAuraHoldInput.TYPE, BlackfireAuraHoldInput.STREAM_CODEC,
				(payload, context) -> {
					if (!(context.player() instanceof ServerPlayer player))
						return;
					if (payload.held()) {
						BLACKFIRE_AURA_HOLDING.put(player, true);
					} else {
						BLACKFIRE_AURA_HOLDING.remove(player);
						BLACKFIRE_AURA_CHARGE_TICKS.remove(player);
						setBlackfireAuraConcentrating(player, false);
					}
				});
	}

	@SubscribeEvent
	public static void unlockBlackfire(LivingEntityUseItemEvent.Finish event) {
		if (event.getEntity() instanceof ServerPlayer player && event.getItem().is(Items.ROTTEN_FLESH)) {
			int regenerationTicks = isVisible(player)
					? BLACKFIRE_ROTTEN_FLESH_REGEN_TICKS
					: ROTTEN_FLESH_REGEN_TICKS;
			ROTTEN_FLESH_REGEN.put(player, regenerationTicks);
			if (BlackCandleConditions.isNight(player.level()))
				BlackCandleAdvancements.awardBlackfireUnlocked(player);
		}
	}

	@SubscribeEvent
	public static void doubleExperienceWhileBlackfire(PlayerXpEvent.XpChange event) {
		if (event.getEntity() instanceof ServerPlayer player && isVisible(player) && event.getAmount() > 0)
			event.setAmount(event.getAmount() * 2);
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post event) {
		Iterator<Map.Entry<ServerPlayer, Integer>> slowFallIterator = SLOW_FALLING.entrySet().iterator();
		while (slowFallIterator.hasNext()) {
			Map.Entry<ServerPlayer, Integer> entry = slowFallIterator.next();
			ServerPlayer player = entry.getKey();
			int remainingTicks = entry.getValue();
			if (player.level().getServer() != event.getServer())
				continue;
			if (remainingTicks <= 1 || player.isRemoved() || !player.isAlive() || player.onGround()) {
				slowFallIterator.remove();
				player.removeData(SLOW_FALL);
				continue;
			}
			Vec3 movement = player.getDeltaMovement();
			if (movement.y < BLACKFIRE_EXHAUSTED_FALL_SPEED)
				player.setDeltaMovement(movement.x, BLACKFIRE_EXHAUSTED_FALL_SPEED, movement.z);
			entry.setValue(remainingTicks - 1);
		}

		Iterator<Map.Entry<ServerPlayer, State>> iterator = ACTIVE.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<ServerPlayer, State> entry = iterator.next();
			ServerPlayer player = entry.getKey();
			if (player.level().getServer() != event.getServer())
				continue;
			State state = entry.getValue();
			boolean wet = player.isInWaterOrRain();
			if (player.isRemoved() || !player.isAlive() || player.isSpectator()
					|| !hasBlackCandleInOffhand(player) || wet || !BlackCandleAdvancements.isBlackfireUnlocked(player)) {
				stopBlackfire(player);
				iterator.remove();
				continue;
			} else if (state.remainingTicks <= 1) {
				KiFireConfig.Settings settings = KiFireConfig.get();
				KiFireDebug.log(player, "Blackfire timer expired; checking rotten flesh, extension="
						+ settings.rottenFleshExtensionSeconds() + "s");
				if (tryExtendBlackfire(player, settings)) {
					state.remainingTicks = settings.rottenFleshExtensionSeconds() * 20;
					BlackCandleAdvancements.awardBlackfireExtended(player);
				} else if (BlackfireTwo.isActive(player)) {
					BlackfireTwo.downgradeToBlackfireOne(player);
					state.remainingTicks = BLACKFIRE_TWO_DEMOTION_BONUS_TICKS;
					KiFireDebug.log(player, "Blackfire 2 expired; downgraded to Blackfire 1 for 10s");
				} else {
					stopBlackfire(player);
					iterator.remove();
					continue;
				}
				applySprintBuff(player, settings);
				maintainSprintJumpSpeed(player, settings);
			} else {
				KiFireConfig.Settings settings = KiFireConfig.get();
				applySprintBuff(player, settings);
				maintainSprintJumpSpeed(player, settings);
				state.remainingTicks--;
			}
			updateBlackfireTwoFlight(player, state);
			updateLevitation(player, state);
			breakNearbyPlants(player, state);
			playBlackfireSound(player);
		}

		for (var level : event.getServer().getAllLevels()) {
			for (ServerPlayer player : level.players()) {
				tickBlackfireAuraCharge(player);
				tickRottenFleshRegeneration(player);
				updateCrouchToggle(player);
				DeepImpact.tick(player);
				BlackfireTwo.tick(player);
			}
		}
	}

	private static void tickRottenFleshRegeneration(ServerPlayer player) {
		Integer ticks = ROTTEN_FLESH_REGEN.get(player);
		if (ticks == null)
			return;
		if (ticks <= 1)
			ROTTEN_FLESH_REGEN.remove(player);
		else
			ROTTEN_FLESH_REGEN.put(player, ticks - 1);
	}

	public static boolean shouldDoubleNaturalRegeneration(Player player) {
		return player instanceof ServerPlayer serverPlayer
				&& isVisible(player)
				&& ROTTEN_FLESH_REGEN.getOrDefault(serverPlayer, 0) > 0;
	}

	private static void updateLevitation(ServerPlayer player, State state) {
		if (player.onGround()) {
			setLevitating(player, state, false);
			state.lastLevitationJumpTick = Long.MIN_VALUE;
			state.levitationBoostTicks = 0;
			state.leftGroundTick = Long.MIN_VALUE;
		} else if (state.leftGroundTick == Long.MIN_VALUE) {
			state.leftGroundTick = ((ServerLevel) player.level()).getGameTime();
		}
		if (state.levitating && player.isFallFlying()) {
			player.stopFallFlying();
			state.blackfireTwoGliding = false;
		}
		if (!state.levitating || isLevitationControlSuppressed(player))
			return;
		if (state.levitationBoostTicks > 0) {
			state.levitationBoostTicks--;
			return;
		}

		Vec3 movement = player.getDeltaMovement();
		double targetSpeed = player.getLastClientInput().shift()
				? levitationDescendSpeed(player)
				: state.jumpHeld ? levitationHeldJumpSpeed(player) : levitationSpeed(player);
		player.setDeltaMovement(movement.x, targetSpeed, movement.z);
	}

	private static void updateBlackfireTwoFlight(ServerPlayer player, State state) {
		boolean onGround = player.onGround();
		boolean inWater = player.isInWater();
		if (state.blackfireTwoGliding) {
			if (!BlackfireTwo.isActive(player) || onGround || inWater) {
				player.stopFallFlying();
				state.blackfireTwoGliding = false;
				if (onGround || inWater) {
					BlackfireTwo.clearFlightReady(player);
					state.blackfireTwoFlightAttempted = false;
					if (onGround) {
						setLevitating(player, state, false);
						state.levitationBoostTicks = 0;
						state.lastLevitationJumpTick = Long.MIN_VALUE;
						state.leftGroundTick = Long.MIN_VALUE;
					}
				}
			}
			return;
		}
		if (!BlackfireTwo.isActive(player)) {
			state.blackfireTwoFlightAttempted = false;
			return;
		}
		if (state.levitating && !BlackfireTwo.isFlightReady(player)) {
			BlackfireTwo.clearFlightReady(player);
			state.blackfireTwoFlightAttempted = false;
			return;
		}
		if (inWater) {
			BlackfireTwo.clearFlightReady(player);
			state.blackfireTwoFlightAttempted = false;
			return;
		}
		if (onGround) {
			if (state.blackfireTwoFlightAttempted) {
				BlackfireTwo.clearFlightReady(player);
				state.blackfireTwoFlightAttempted = false;
			}
			return;
		}
		if (!BlackfireTwo.isFlightReady(player)) {
			state.blackfireTwoFlightAttempted = false;
			return;
		}

		state.blackfireTwoFlightAttempted = true;
		setLevitating(player, state, false);
		if (!player.isFallFlying())
			player.startFallFlying();
		if (player.isFallFlying() && BlackfireTwo.consumeFlightReady(player)) {
			state.blackfireTwoGliding = true;
			state.blackfireTwoFlightAttempted = false;
		}
	}

	public static void onJumpPressed(ServerPlayer player) {
		State state = ACTIVE.get(player);
		if (state == null || player.isSpectator())
			return;
		long gameTime = ((ServerLevel) player.level()).getGameTime();
		if (!state.levitating && !player.isFallFlying() && !state.blackfireTwoGliding
				&& (player.onGround()
				|| state.leftGroundTick == Long.MIN_VALUE
				|| gameTime - state.leftGroundTick < LEVITATION_ACTIVATION_GRACE_TICKS))
			return;

		player.removeData(LEVITATION_CONTROL_SUPPRESSED_UNTIL);
		if (player.isFallFlying())
			player.stopFallFlying();
		state.blackfireTwoGliding = false;
		BlackfireTwo.clearFlightReady(player);
		if (!state.levitating) {
			setLevitating(player, state, true);
			state.lastLevitationJumpTick = Long.MIN_VALUE;
			state.levitationBoostTicks = 0;
			KiFireDebug.log(player, "Levitação ativada");
			return;
		}

		if (state.lastLevitationJumpTick != Long.MIN_VALUE
				&& gameTime - state.lastLevitationJumpTick <= LEVITATION_DOUBLE_PRESS_TICKS) {
			setLevitating(player, state, false);
			state.lastLevitationJumpTick = Long.MIN_VALUE;
			state.levitationBoostTicks = 0;
			KiFireDebug.log(player, "Levitação desativada por pulo duplo");
			return;
		}

		state.lastLevitationJumpTick = gameTime;
		state.levitationBoostTicks = LEVITATION_BOOST_TICKS;
		Vec3 movement = player.getDeltaMovement();
		player.setDeltaMovement(movement.x, levitationBoostSpeed(player), movement.z);
		KiFireDebug.log(player, "Impulso de levitação aplicado");
	}

	private static void breakNearbyPlants(ServerPlayer player, State playerState) {
		BlockPos feet = player.blockPosition();
		if (!playerState.shouldScanPlants(feet))
			return;
		ServerLevel level = (ServerLevel) player.level();
		for (int dx = -PLANT_BREAK_RADIUS; dx <= PLANT_BREAK_RADIUS; dx++) {
			for (int dz = -PLANT_BREAK_RADIUS; dz <= PLANT_BREAK_RADIUS; dz++) {
				if (dx * dx + dz * dz > PLANT_BREAK_RADIUS * PLANT_BREAK_RADIUS)
					continue;
				BlockPos pos = feet.offset(dx, 0, dz);
				if (!level.hasChunkAt(pos) || !level.mayInteract(player, pos))
					continue;
				BlockState state = level.getBlockState(pos);
				if (state.is(BLACKFIRE_PLANTS) && player.gameMode.destroyBlock(pos)
						&& !level.getBlockState(pos).equals(state)) {
					// Vanilla sends this effect to nearby players except the player breaking the block.
					player.connection.send(new ClientboundLevelEventPacket(
							LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, pos, Block.getId(state), false));
				}
			}
		}
	}

	@SubscribeEvent
	public static void increaseToolEfficiency(PlayerEvent.BreakSpeed event) {
		if (!(event.getEntity() instanceof Player player) || !isVisible(player))
			return;

		ItemStack tool = player.getMainHandItem();
		ItemEnchantments enchantments = tool.get(DataComponents.ENCHANTMENTS);
		int efficiencyLevel = 0;
		if (enchantments != null) {
			efficiencyLevel = enchantments.getLevel(player.level().registryAccess()
					.lookupOrThrow(Registries.ENCHANTMENT)
					.getOrThrow(Enchantments.EFFICIENCY));
		}

		int effectiveBonus = efficiencyLevel + 1;
		float efficiencyFactor = 1.0F + efficiencyLevel * efficiencyLevel;
		float enhancedEfficiencyFactor = 1.0F + effectiveBonus * effectiveBonus;
		event.setNewSpeed(event.getNewSpeed() * enhancedEfficiencyFactor / efficiencyFactor);
	}

	private static void applySprintBuff(ServerPlayer player, KiFireConfig.Settings settings) {
		if (settings.autoSprint())
			player.setSprinting(true);
		applyDefenses(player);
		boolean blackfireTwoActive = BlackfireTwo.isActive(player);
		double combatBonus = blackfireTwoActive ? 2.0 : 1.0;

		AttributeInstance attackDamage = player.getAttribute(Attributes.ATTACK_DAMAGE);
		if (attackDamage != null) {
			AttributeModifier currentBonus = attackDamage.getModifier(BLACKFIRE_TWO_ATTACK_DAMAGE_MODIFIER_ID);
			if (currentBonus == null || Double.compare(currentBonus.amount(), combatBonus) != 0) {
				attackDamage.removeModifier(BLACKFIRE_TWO_ATTACK_DAMAGE_MODIFIER_ID);
				attackDamage.addTransientModifier(new AttributeModifier(BLACKFIRE_TWO_ATTACK_DAMAGE_MODIFIER_ID,
						combatBonus, AttributeModifier.Operation.ADD_VALUE));
			}
		}
		AttributeInstance armor = player.getAttribute(Attributes.ARMOR);
		if (armor != null) {
			AttributeModifier currentBonus = armor.getModifier(BLACKFIRE_TWO_ARMOR_MODIFIER_ID);
			if (currentBonus == null || Double.compare(currentBonus.amount(), combatBonus) != 0) {
				armor.removeModifier(BLACKFIRE_TWO_ARMOR_MODIFIER_ID);
				armor.addTransientModifier(new AttributeModifier(BLACKFIRE_TWO_ARMOR_MODIFIER_ID,
						combatBonus, AttributeModifier.Operation.ADD_VALUE));
			}
		}
		AttributeInstance glidingFlight = player.getAttribute(NeoForgeMod.GLIDING_FLIGHT);
		if (glidingFlight != null) {
			if (blackfireTwoActive) {
				if (!glidingFlight.hasModifier(BLACKFIRE_TWO_GLIDING_FLIGHT_MODIFIER_ID))
					glidingFlight.addTransientModifier(new AttributeModifier(
							BLACKFIRE_TWO_GLIDING_FLIGHT_MODIFIER_ID, 1.0, AttributeModifier.Operation.ADD_VALUE));
			} else {
				glidingFlight.removeModifier(BLACKFIRE_TWO_GLIDING_FLIGHT_MODIFIER_ID);
			}
		}

		AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
		if (movementSpeed == null)
			return;
		boolean levitatingForward = isLevitating(player)
				&& player.getLastClientInput().forward()
				&& player.getFoodData().getFoodLevel() >= 3;
		if (levitatingForward) {
			double forwardBonus = BlackfireTwo.isActive(player) ? 0.4 : 0.2;
			AttributeModifier currentForwardModifier = movementSpeed.getModifier(LEVITATION_FORWARD_SPEED_MODIFIER_ID);
			if (currentForwardModifier == null || Double.compare(currentForwardModifier.amount(), forwardBonus) != 0) {
				movementSpeed.removeModifier(LEVITATION_FORWARD_SPEED_MODIFIER_ID);
				movementSpeed.addTransientModifier(new AttributeModifier(LEVITATION_FORWARD_SPEED_MODIFIER_ID,
						forwardBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			}
		} else {
			movementSpeed.removeModifier(LEVITATION_FORWARD_SPEED_MODIFIER_ID);
		}
		if ((settings.sprintSpeedBonus() > 0.0 || blackfireTwoActive)
				&& player.getFoodData().getFoodLevel() >= 3) {
			double speedBonus = blackfireTwoActive
					? 2.0 * settings.sprintSpeedBonus()
					: settings.sprintSpeedBonus();
			AttributeModifier currentModifier = movementSpeed.getModifier(SPRINT_SPEED_MODIFIER_ID);
			if (currentModifier == null || Double.compare(currentModifier.amount(), speedBonus) != 0) {
				movementSpeed.removeModifier(SPRINT_SPEED_MODIFIER_ID);
				movementSpeed.addTransientModifier(new AttributeModifier(SPRINT_SPEED_MODIFIER_ID,
						speedBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			}
		} else {
			movementSpeed.removeModifier(SPRINT_SPEED_MODIFIER_ID);
		}
	}

	private static void maintainSprintJumpSpeed(ServerPlayer player, KiFireConfig.Settings settings) {
		boolean blackfireSprint = player.isSprinting()
				&& (settings.sprintSpeedBonus() > 0.0 || BlackfireTwo.isActive(player));
		if (!blackfireSprint) {
			LAST_GROUND_SPRINT_SPEED.remove(player);
			return;
		}

		Vec3 movement = player.getDeltaMovement();
		double currentSpeed = movement.horizontalDistance();
		if (player.onGround()) {
			if (currentSpeed > 0.0)
				LAST_GROUND_SPRINT_SPEED.put(player, currentSpeed);
			return;
		}

		double groundSpeed = LAST_GROUND_SPRINT_SPEED.getOrDefault(player, 0.0);
		if (!player.horizontalCollision && currentSpeed > 0.0 && currentSpeed < groundSpeed) {
			double scale = groundSpeed / currentSpeed;
			player.setDeltaMovement(movement.x * scale, movement.y, movement.z * scale);
		}
	}

	private static void removeSprintSpeedBonus(ServerPlayer player) {
		AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
		if (movementSpeed != null)
			movementSpeed.removeModifier(SPRINT_SPEED_MODIFIER_ID);
		if (movementSpeed != null)
			movementSpeed.removeModifier(LEVITATION_FORWARD_SPEED_MODIFIER_ID);
		AttributeInstance attackDamage = player.getAttribute(Attributes.ATTACK_DAMAGE);
		if (attackDamage != null)
			attackDamage.removeModifier(BLACKFIRE_TWO_ATTACK_DAMAGE_MODIFIER_ID);
		AttributeInstance armor = player.getAttribute(Attributes.ARMOR);
		if (armor != null)
			armor.removeModifier(BLACKFIRE_TWO_ARMOR_MODIFIER_ID);
		AttributeInstance glidingFlight = player.getAttribute(NeoForgeMod.GLIDING_FLIGHT);
		if (glidingFlight != null)
			glidingFlight.removeModifier(BLACKFIRE_TWO_GLIDING_FLIGHT_MODIFIER_ID);
	}

	private static void applyDefenses(ServerPlayer player) {
		AttributeInstance knockbackResistance = Objects.requireNonNull(player.getAttribute(Attributes.KNOCKBACK_RESISTANCE));
		double resistanceBonus = BlackfireTwo.isActive(player) ? 0.2 : 0.1;
		AttributeModifier currentResistance = knockbackResistance.getModifier(DEFENSE_MODIFIER_ID);
		if (currentResistance == null || Double.compare(currentResistance.amount(), resistanceBonus) != 0) {
			knockbackResistance.removeModifier(DEFENSE_MODIFIER_ID);
			knockbackResistance.addTransientModifier(new AttributeModifier(DEFENSE_MODIFIER_ID, resistanceBonus,
					AttributeModifier.Operation.ADD_VALUE));
		}
		AttributeInstance burningTime = Objects.requireNonNull(player.getAttribute(Attributes.BURNING_TIME));
		if (!burningTime.hasModifier(DEFENSE_MODIFIER_ID))
			burningTime.addTransientModifier(new AttributeModifier(DEFENSE_MODIFIER_ID, -0.15,
					AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
	}

	private static void tickBlackfireAuraCharge(ServerPlayer player) {
		if (!isBlackfireAuraActive(player) || !BLACKFIRE_AURA_HOLDING.containsKey(player)) {
			BLACKFIRE_AURA_CHARGE_TICKS.remove(player);
			setBlackfireAuraConcentrating(player, false);
			return;
		}

		Integer storedSteps = player.getExistingDataOrNull(BLACKFIRE_AURA_BONUS_STEPS);
		int currentSteps = storedSteps == null ? BLACKFIRE_AURA_BASE_BONUS_STEPS : storedSteps;
		if (currentSteps >= BLACKFIRE_AURA_MAX_BONUS_STEPS) {
			BLACKFIRE_AURA_CHARGE_TICKS.remove(player);
			setBlackfireAuraConcentrating(player, false);
			return;
		}
		setBlackfireAuraConcentrating(player, true);

		int heldTicks = BLACKFIRE_AURA_CHARGE_TICKS.getOrDefault(player, 0) + 1;
		if (heldTicks < BLACKFIRE_AURA_CHARGE_INTERVAL_TICKS) {
			BLACKFIRE_AURA_CHARGE_TICKS.put(player, heldTicks);
			return;
		}
		BLACKFIRE_AURA_CHARGE_TICKS.remove(player);

		int nextSteps = currentSteps + 1;
		player.setData(BLACKFIRE_AURA_BONUS_STEPS, nextSteps);
		applyBlackfireAuraAttributes(player, nextSteps);
		if (nextSteps >= BLACKFIRE_AURA_MAX_BONUS_STEPS)
			setBlackfireAuraConcentrating(player, false);
	}

	private static void applyBlackfireAuraAttributes(ServerPlayer player, int bonusSteps) {
		double bonus = bonusSteps * 0.5;
		setAttributeModifier(player.getAttribute(Attributes.ATTACK_DAMAGE),
				BLACKFIRE_AURA_ATTACK_DAMAGE_MODIFIER_ID, bonus);
		setAttributeModifier(player.getAttribute(Attributes.ARMOR),
				BLACKFIRE_AURA_ARMOR_MODIFIER_ID, bonus);
	}

	private static void setAttributeModifier(AttributeInstance attribute, Identifier modifierId, double amount) {
		if (attribute == null)
			return;
		AttributeModifier currentModifier = attribute.getModifier(modifierId);
		if (currentModifier == null || Double.compare(currentModifier.amount(), amount) != 0) {
			attribute.removeModifier(modifierId);
			attribute.addTransientModifier(new AttributeModifier(modifierId, amount,
					AttributeModifier.Operation.ADD_VALUE));
		}
	}

	private static void removeBlackfireAuraAttributes(ServerPlayer player) {
		AttributeInstance attackDamage = player.getAttribute(Attributes.ATTACK_DAMAGE);
		if (attackDamage != null)
			attackDamage.removeModifier(BLACKFIRE_AURA_ATTACK_DAMAGE_MODIFIER_ID);
		AttributeInstance armor = player.getAttribute(Attributes.ARMOR);
		if (armor != null)
			armor.removeModifier(BLACKFIRE_AURA_ARMOR_MODIFIER_ID);
	}

	private static void setBlackfireAuraConcentrating(ServerPlayer player, boolean concentrating) {
		if (isBlackfireAuraConcentrating(player) != concentrating)
			player.setData(BLACKFIRE_AURA_CONCENTRATING, concentrating);
	}

	private static void removeDefenses(ServerPlayer player) {
		Objects.requireNonNull(player.getAttribute(Attributes.KNOCKBACK_RESISTANCE)).removeModifier(DEFENSE_MODIFIER_ID);
		Objects.requireNonNull(player.getAttribute(Attributes.BURNING_TIME)).removeModifier(DEFENSE_MODIFIER_ID);
	}

	private static void playBlackfireSound(ServerPlayer player) {
		int cooldown = FIRE_SOUND_COOLDOWN.getOrDefault(player, 0);
		if (cooldown > 0) {
			FIRE_SOUND_COOLDOWN.put(player, cooldown - 1);
			return;
		}

		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.65F,
				0.9F + player.getRandom().nextFloat() * 0.2F);
		FIRE_SOUND_COOLDOWN.put(player, 40);
	}

	private static boolean tryExtendBlackfire(ServerPlayer player, KiFireConfig.Settings settings) {
		int extensionTicks = settings.rottenFleshExtensionSeconds() * 20;
		if (extensionTicks <= 0) {
			KiFireDebug.error(player, "Extension skipped: rotten_flesh_extension_seconds is 0");
			return false;
		}
		int slot = findInventorySlot(player, Items.ROTTEN_FLESH);
		if (slot < 0) {
			KiFireDebug.error(player, "Extension failed: no rotten flesh in inventory");
			return false;
		}

		player.getInventory().removeItem(slot, 1);
		player.getInventory().setChanged();
		KiFireDebug.log(player, "Consumed 1 rotten flesh without eating; Blackfire extended by "
				+ settings.rottenFleshExtensionSeconds() + "s");
		return true;
	}

	public static boolean debugTestRottenFlesh(ServerPlayer player) {
		if (!BlackCandleAdvancements.isBlackfireUnlocked(player)) {
			KiFireDebug.error(player, "Rotten flesh test failed: Blackfire is not unlocked");
			return false;
		}
		State state = ACTIVE.get(player);
		KiFireConfig.Settings settings = KiFireConfig.get();
		if (!tryExtendBlackfire(player, settings))
			return false;
		int extensionTicks = settings.rottenFleshExtensionSeconds() * 20;
		if (state == null) {
			ACTIVE.put(player, new State(extensionTicks));
			SLOW_FALLING.remove(player);
			player.removeData(SLOW_FALL);
			KiFireDebug.log(player, "Test started temporary Blackfire for "
					+ settings.rottenFleshExtensionSeconds() + "s");
		} else {
			state.remainingTicks += extensionTicks;
			KiFireDebug.log(player, "Rotten flesh test passed; added "
					+ settings.rottenFleshExtensionSeconds() + "s");
		}
		player.setData(FIRE, true);
		applySprintBuff(player, settings);
		applyDefenses(player);
		return true;
	}

	public static boolean debugTestEnderPearl(ServerPlayer player) {
		if (!BlackCandleAdvancements.isBlackfireUnlocked(player)) {
			KiFireDebug.error(player, "Ender pearl test failed: Blackfire is not unlocked");
			return false;
		}
		if (!KiFireConfig.get().enderPearlEscapeEnabled()) {
			KiFireDebug.error(player, "Ender pearl test failed: escape is disabled in blackfire.json");
			return false;
		}
		if (findInventorySlot(player, Items.ENDER_PEARL) < 0) {
			KiFireDebug.error(player, "Ender pearl test failed: no ender pearl in inventory");
			return false;
		}

		LivingEntity attacker = player.level().getEntitiesOfClass(LivingEntity.class,
				player.getBoundingBox().inflate(8.0), candidate -> candidate != player && candidate.isAlive())
				.stream().min(java.util.Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
		if (attacker == null) {
			KiFireDebug.error(player, "Ender pearl test failed: no living entity within 8 blocks");
			return false;
		}

		boolean temporaryBlackfire = !ACTIVE.containsKey(player);
		if (temporaryBlackfire) {
			ACTIVE.put(player, new State(20));
			player.setData(FIRE, true);
			applyDefenses(player);
		}
		KiFireDebug.log(player, "Starting synthetic 1-point hit from nearby " + attacker.getType()
				+ " to verify teleport and damage cancellation");
		float healthBefore = player.getHealth();
		try {
			player.hurt(player.damageSources().mobAttack(attacker), 1.0F);
		} finally {
			if (temporaryBlackfire) {
				ACTIVE.remove(player);
				stopBlackfire(player);
			}
		}
		KiFireDebug.log(player, "Synthetic hit finished; health before=" + healthBefore
				+ ", after=" + player.getHealth());
		return true;
	}

	private static int findInventorySlot(Player player, Item item) {
		var inventory = player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			if (inventory.getItem(slot).is(item))
				return slot;
		}
		return -1;
	}

	private static void stopBlackfire(ServerPlayer player) {
		State state = ACTIVE.get(player);
		if (state != null && state.blackfireTwoGliding) {
			player.stopFallFlying();
			state.blackfireTwoGliding = false;
		}
		if (state != null)
			state.blackfireTwoFlightAttempted = false;
		BlackfireTwo.clearFlightReady(player);
		setLevitating(player, state, false);
		if (state != null && !player.onGround()) {
			SLOW_FALLING.put(player, BLACKFIRE_EXHAUSTED_FALL_TICKS);
			player.setData(SLOW_FALL, true);
			Vec3 movement = player.getDeltaMovement();
			player.setDeltaMovement(movement.x, BLACKFIRE_EXHAUSTED_FALL_SPEED, movement.z);
		}
		player.removeData(FIRE);
		player.removeData(LEVITATION_CONTROL_SUPPRESSED_UNTIL);
		removeSprintSpeedBonus(player);
		removeDefenses(player);
		LAST_GROUND_SPRINT_SPEED.remove(player);
		FIRE_SOUND_COOLDOWN.remove(player);
		USE_CLICK_GESTURES.remove(player);
	}

	private static void updateCrouchToggle(ServerPlayer player) {
		if (!player.isAlive() || player.isSpectator() || !hasBlackCandleInOffhand(player)) {
			CROUCH_TOGGLE_GESTURES.remove(player);
			USE_CLICK_GESTURES.remove(player);
			return;
		}

		CrouchToggleGesture gesture = CROUCH_TOGGLE_GESTURES.computeIfAbsent(
				player, ignored -> new CrouchToggleGesture());
		boolean crouchHeld = player.getLastClientInput().shift();

		if (!crouchHeld) {
			gesture.crouchTicks = 0;
			gesture.toggled = false;
			return;
		}
		if (!isVisible(player)) {
			gesture.crouchTicks = 0;
			gesture.toggled = false;
			return;
		}
		if (!player.onGround()) {
			gesture.crouchTicks = 0;
			gesture.toggled = false;
			return;
		}
		if (gesture.toggled)
			return;

		gesture.crouchTicks++;
		if (gesture.crouchTicks < KiFireConfig.get().crouchHoldTicks())
			return;

		gesture.toggled = true;
		stopBlackfire(player);
		ACTIVE.remove(player);
		KiFireDebug.log(player, "Blackfire deactivated by crouch toggle");
	}

	private static void handleUseClickInput(ServerPlayer player) {
		if (!player.isAlive() || player.isSpectator() || !hasBlackCandleInOffhand(player)
				|| !BlackCandleAdvancements.isBlackfireUnlocked(player)) {
			USE_CLICK_GESTURES.remove(player);
			return;
		}

		long gameTime = player.level().getGameTime();
		UseClickGesture gesture = USE_CLICK_GESTURES.computeIfAbsent(
				player, ignored -> new UseClickGesture());
		if (gesture.clicks > 0
				&& gameTime - gesture.lastClickTick > MAX_USE_PRESS_INTERVAL_TICKS)
			gesture.reset();
		gesture.clicks++;
		gesture.lastClickTick = gameTime;
		if (gesture.clicks < 3)
			return;

		gesture.reset();
		if (!isVisible(player))
			activateBlackfire(player, "three quick use clicks");
		else if (!BlackfireTwo.isActive(player))
			BlackfireTwo.activate(player);
	}

	private static void activateBlackfire(ServerPlayer player, String activationMethod) {
		KiFireConfig.Settings settings = KiFireConfig.get();
		if (!BlackCandleAdvancements.isBlackfireUnlocked(player)) {
			KiFireDebug.log(player, "Blackfire activation refused: Blackfire is not unlocked");
		} else if (player.getFoodData().getFoodLevel() > 0) {
			player.causeFoodExhaustion((float) settings.activationExhaustion());
			transformBlackCandle(player);
			ACTIVE.put(player, new State(settings.fireDurationTicks()));
			SLOW_FALLING.remove(player);
			player.removeData(SLOW_FALL);
			player.setData(FIRE, true);
			player.setShiftKeyDown(false);
			player.setPose(Pose.STANDING);
			applyDefenses(player);
			player.level().playSound(null, player, BlackCandleModSounds.POWERUP_SFX, SoundSource.PLAYERS, 1.0F, 1.0F);
			BlackCandleAdvancements.awardBlackfireActivated(player);
			BlackfireBosses.recordActivation(player);
			DeepImpact.onBlackfireActivated(player);
			KiFireDebug.log(player, "Blackfire activated by " + activationMethod + " for "
					+ settings.fireDurationSeconds() + "s");
		} else {
			KiFireDebug.log(player, "Blackfire activation refused: food level is 0");
		}
	}

	public static boolean hasBlackCandleInOffhand(Player player) {
		ItemStack offhand = player.getOffhandItem();
		return offhand.is(Blocks.DYED_CANDLE.pick(DyeColor.BLACK).asItem())
				|| offhand.is(BlackCandleModItems.CURSED_BLACK_CANDLE.get());
	}

	private static void transformBlackCandle(Player player) {
		ItemStack offhand = player.getOffhandItem();
		if (!offhand.is(Blocks.DYED_CANDLE.pick(DyeColor.BLACK).asItem()))
			return;

		ItemStack remainingCandles = offhand.copyWithCount(offhand.getCount() - 1);
		player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,
				new ItemStack(BlackCandleModItems.CURSED_BLACK_CANDLE.get()));
		if (!remainingCandles.isEmpty() && !player.getInventory().add(remainingCandles))
			player.drop(remainingCandles, false, Prediction.PREDICTED);
	}

	@SubscribeEvent
	public static void preventKiFireDamage(LivingIncomingDamageEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player))
			return;
		if (!KiFire.isVisible(player)) {
			KiFireDebug.error(player, "Incoming damage ignored: Blackfire effect flag is not active");
			return;
		}
		KiFireConfig.Settings settings = KiFireConfig.get();
		if (!settings.enderPearlEscapeEnabled()) {
			KiFireDebug.error(player, "Pearl escape skipped: ender_pearl_escape_enabled is false");
			return;
		}
		if (event.getAmount() <= 0.0F) {
			KiFireDebug.error(player, "Pearl escape skipped: incoming damage is not positive");
			return;
		}
		if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
			KiFireDebug.error(player, "Pearl escape skipped: damage source has no living attacker (source entity="
					+ event.getSource().getEntity() + ")");
			return;
		}
		KiFireDebug.log(player, "Incoming damage from living attacker " + attacker.getType()
				+ "; amount=" + event.getAmount());

		int pearlSlot = findInventorySlot(player, Items.ENDER_PEARL);
		if (pearlSlot < 0) {
			KiFireDebug.error(player, "Pearl escape failed: no ender pearl in inventory");
			return;
		}

		Vec3 look = attacker.getLookAngle();
		Vec3 horizontalLook = new Vec3(look.x, 0.0, look.z);
		if (horizontalLook.lengthSqr() < 1.0E-6) {
			float yawRadians = attacker.getYRot() * ((float) Math.PI / 180.0F);
			horizontalLook = new Vec3(-Math.sin(yawRadians), 0.0, Math.cos(yawRadians));
		} else {
			horizontalLook = horizontalLook.normalize();
		}
		double distance = (attacker.getBbWidth() + player.getBbWidth()) * 0.5
				+ settings.enderPearlEscapeExtraDistanceBlocks();
		Vec3 destination = attacker.position().subtract(horizontalLook.scale(distance));
		ServerLevel level = (ServerLevel) player.level();
		Vec3 origin = player.position();
		double dxToAttacker = attacker.getX() - destination.x;
		double dzToAttacker = attacker.getZ() - destination.z;
		float facingYaw = (float) Math.toDegrees(Math.atan2(-dxToAttacker, dzToAttacker));
		boolean teleported = player.teleportTo((ServerLevel) player.level(), destination.x, attacker.getY(), destination.z,
				Set.of(), facingYaw, player.getXRot(), false);
		if (teleported) {
			level.playSound(null, origin.x, origin.y, origin.z,
					SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
			level.playSound(null, destination.x, attacker.getY(), destination.z,
					SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
			player.getInventory().removeItem(pearlSlot, 1);
			player.getInventory().setChanged();
			event.setCanceled(true);
			BlackCandleAdvancements.awardBlackfireEscape(player);
			KiFireDebug.log(player, "Pearl escape succeeded; teleported behind attacker to "
					+ destination.x + ", " + attacker.getY() + ", " + destination.z
					+ "; consumed 1 pearl and canceled incoming damage");
		} else {
			KiFireDebug.error(player, "Pearl escape failed: teleportTo returned false; pearl not consumed");
		}
	}

	@SubscribeEvent
	public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			ACTIVE.remove(player);
			ROTTEN_FLESH_REGEN.remove(player);
			SLOW_FALLING.remove(player);
			USE_CLICK_GESTURES.remove(player);
			player.removeData(LEVITATING);
			player.removeData(SLOW_FALL);
			CROUCH_TOGGLE_GESTURES.remove(player);
			stopBlackfire(player);
			clearBlackfireAura(player);
		}
	}

	public static boolean isVisible(Player player) {
		return !player.isSpectator() && Boolean.TRUE.equals(player.getExistingDataOrNull(FIRE));
	}

	public static boolean isBlackfireAuraActive(Player player) {
		return Boolean.TRUE.equals(player.getExistingDataOrNull(BLACKFIRE_AURA_ACTIVE));
	}

	public static int blackfireAuraBonusSteps(Player player) {
		if (!isBlackfireAuraActive(player))
			return 0;
		Integer steps = player.getExistingDataOrNull(BLACKFIRE_AURA_BONUS_STEPS);
		return steps == null ? BLACKFIRE_AURA_BASE_BONUS_STEPS : steps;
	}

	public static boolean canIncreaseBlackfireAuraBonus(Player player) {
		return isBlackfireAuraActive(player)
				&& blackfireAuraBonusSteps(player) < BLACKFIRE_AURA_MAX_BONUS_STEPS;
	}

	public static boolean isBlackfireAuraConcentrating(Player player) {
		return Boolean.TRUE.equals(player.getExistingDataOrNull(BLACKFIRE_AURA_CONCENTRATING));
	}

	private static void toggleBlackfireAura(ServerPlayer player) {
		boolean active = !isBlackfireAuraActive(player);
		if (active) {
			if (player.getFoodData().getFoodLevel() <= 0)
				return;
			player.setData(BLACKFIRE_AURA_ACTIVE, true);
			player.setData(BLACKFIRE_AURA_BONUS_STEPS, BLACKFIRE_AURA_BASE_BONUS_STEPS);
			applyBlackfireAuraAttributes(player, BLACKFIRE_AURA_BASE_BONUS_STEPS);
			if (BLACKFIRE_AURA_HOLDING.containsKey(player))
				setBlackfireAuraConcentrating(player, true);
		} else {
			clearBlackfireAura(player);
		}
	}

	private static void clearBlackfireAura(ServerPlayer player) {
		player.removeData(BLACKFIRE_AURA_ACTIVE);
		player.removeData(BLACKFIRE_AURA_BONUS_STEPS);
		setBlackfireAuraConcentrating(player, false);
		BLACKFIRE_AURA_HOLDING.remove(player);
		BLACKFIRE_AURA_CHARGE_TICKS.remove(player);
		removeBlackfireAuraAttributes(player);
	}

	public static boolean isLevitating(Player player) {
		return Boolean.TRUE.equals(player.getExistingDataOrNull(LEVITATING));
	}

	public static void suspendLevitationControl(Player player, int ticks) {
		if (ticks > 0)
			player.setData(LEVITATION_CONTROL_SUPPRESSED_UNTIL,
					player.level().getGameTime() + ticks);
	}

	public static boolean isLevitationControlSuppressed(Player player) {
		Long until = player.getExistingDataOrNull(LEVITATION_CONTROL_SUPPRESSED_UNTIL);
		return until != null && player.level().getGameTime() < until;
	}

	public static boolean isSlowFalling(Player player) {
		return Boolean.TRUE.equals(player.getExistingDataOrNull(SLOW_FALL));
	}

	private static double levitationMultiplier(Player player) {
		return BlackfireTwo.isActive(player) ? 2.0 : 1.0;
	}

	public static double levitationSpeed(Player player) {
		return LEVITATION_SPEED * levitationMultiplier(player);
	}

	public static double levitationBoostSpeed(Player player) {
		return LEVITATION_BOOST_SPEED * levitationMultiplier(player);
	}

	public static double levitationHeldJumpSpeed(Player player) {
		return LEVITATION_HELD_JUMP_SPEED * levitationMultiplier(player);
	}

	public static double levitationDescendSpeed(Player player) {
		return LEVITATION_DESCEND_SPEED * levitationMultiplier(player);
	}

	public static double exhaustedFallSpeed() {
		return BLACKFIRE_EXHAUSTED_FALL_SPEED;
	}

	private static void setLevitating(ServerPlayer player, State state, boolean levitating) {
		if (state != null)
			state.levitating = levitating;
		if (levitating)
			player.setData(LEVITATING, true);
		else
			player.removeData(LEVITATING);
	}

	public record LevitationInput(boolean held) implements CustomPacketPayload {
		public static final Type<LevitationInput> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
				BlackCandleMod.MODID, "blackfire_levitation_input"));
		public static final StreamCodec<? super RegistryFriendlyByteBuf, LevitationInput> STREAM_CODEC =
				ByteBufCodecs.BOOL.map(LevitationInput::new, LevitationInput::held);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	private static final class State {
		private int remainingTicks;
		private int plantScanTicks;
		private BlockPos lastPlantScanPosition;
		private boolean levitating;
		private boolean blackfireTwoGliding;
		private boolean blackfireTwoFlightAttempted;
		private boolean jumpHeld;
		private int levitationBoostTicks;
		private long leftGroundTick = Long.MIN_VALUE;
		private long lastLevitationJumpTick = Long.MIN_VALUE;

		private State(int remainingTicks) {
			this.remainingTicks = remainingTicks;
		}

		private boolean shouldScanPlants(BlockPos position) {
			boolean moved = !position.equals(lastPlantScanPosition);
			lastPlantScanPosition = position.immutable();
			if (moved) {
				plantScanTicks = 0;
				return true;
			}
			if (++plantScanTicks < PLANT_SCAN_INTERVAL_TICKS)
				return false;
			plantScanTicks = 0;
			return true;
		}
	}

	private static final class CrouchToggleGesture {
		private int crouchTicks;
		private boolean toggled;

		private void reset() {
			crouchTicks = 0;
			toggled = false;
		}
	}

	private static final class UseClickGesture {
		private int clicks;
		private long lastClickTick;

		private void reset() {
			clicks = 0;
			lastClickTick = 0L;
		}
	}
}
