package net.mcreator.whitherskull;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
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
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class KiFire {
	// TODO remover junto com JumpGesture e KiFireInput quando a ativacao antiga for descartada.
	public static final boolean LEGACY_JUMP_ACTIVATION_ENABLED = false;
	private static final Identifier ATTACHMENT_ID = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "ki_fire");
	private static final Identifier SPRINT_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "ki_fire_sprint_speed");
	private static final TagKey<Block> BLACKFIRE_PLANTS = BlockTags.create(
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "blackfire_plants"));
	private static final int PLANT_BREAK_RADIUS = 2;
	private static final AttachmentType<Boolean> FIRE = AttachmentType.builder(() -> false)
			.sync(ByteBufCodecs.BOOL).build();
	private static final Map<ServerPlayer, State> ACTIVE = new IdentityHashMap<>();
	private static final Map<ServerPlayer, ActionGesture> ACTION_GESTURES = new IdentityHashMap<>();
	private static final Map<ServerPlayer, Double> LAST_GROUND_SPRINT_SPEED = new IdentityHashMap<>();
	private static final Map<ServerPlayer, Integer> FIRE_SOUND_COOLDOWN = new IdentityHashMap<>();

	private KiFire() {
	}

	@SubscribeEvent
	public static void registerAttachment(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ATTACHMENT_ID, () -> FIRE);
	}

	@SubscribeEvent
	public static void registerPayload(RegisterPayloadHandlersEvent event) {
		event.registrar("1").playToServer(Input.TYPE, Input.STREAM_CODEC, (payload, context) -> {
			if (LEGACY_JUMP_ACTIVATION_ENABLED
					&& context.player() instanceof ServerPlayer player && player.isAlive() && !player.isSpectator()
					&& hasBlackCandleInOffhand(player) && BlackCandleAdvancements.isBlackfireUnlocked(player)) {
				if (payload.held()) {
					ACTIVE.put(player, new State(true, 0));
					player.setData(FIRE, true);
				} else if (ACTIVE.containsKey(player) && ACTIVE.get(player).held()) {
					ACTIVE.put(player, new State(false, KiFireConfig.get().fireDurationTicks()));
				}
			}
		});
	}

	@SubscribeEvent
	public static void unlockBlackfire(LivingEntityUseItemEvent.Finish event) {
		if (event.getEntity() instanceof ServerPlayer player
				&& event.getItem().is(Items.ROTTEN_FLESH) && BlackCandleConditions.isNight(player.level()))
			BlackCandleAdvancements.awardBlackfireUnlocked(player);
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post event) {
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
			} else if (!state.held() && state.remainingTicks() <= 1) {
				KiFireConfig.Settings settings = KiFireConfig.get();
				KiFireDebug.log(player, "Blackfire timer expired; checking rotten flesh, extension="
						+ settings.rottenFleshExtensionSeconds() + "s");
				if (tryExtendBlackfire(player, settings)) {
					state = new State(false, settings.rottenFleshExtensionSeconds() * 20);
					entry.setValue(state);
					BlackCandleAdvancements.awardBlackfireExtended(player);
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
				if (!state.held())
					entry.setValue(new State(false, state.remainingTicks() - 1));
			}
			breakNearbyPlants(player);
			playBlackfireSound(player);
		}

		for (var level : event.getServer().getAllLevels()) {
			for (ServerPlayer player : level.players())
				updateActionGesture(player);
		}
	}

	private static void breakNearbyPlants(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		BlockPos feet = player.blockPosition();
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

		AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
		if (movementSpeed == null)
			return;
		if (settings.sprintSpeedBonus() > 0.0 && player.getFoodData().getFoodLevel() >= 3) {
			if (!movementSpeed.hasModifier(SPRINT_SPEED_MODIFIER_ID))
				movementSpeed.addTransientModifier(new AttributeModifier(SPRINT_SPEED_MODIFIER_ID,
						settings.sprintSpeedBonus(), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		} else {
			movementSpeed.removeModifier(SPRINT_SPEED_MODIFIER_ID);
		}
	}

	private static void maintainSprintJumpSpeed(ServerPlayer player, KiFireConfig.Settings settings) {
		boolean blackfireSprint = player.isSprinting() && settings.sprintSpeedBonus() > 0.0;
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
		if (state != null && state.held()) {
			KiFireDebug.error(player, "Rotten flesh test failed: Blackfire has no running timer");
			return false;
		}
		KiFireConfig.Settings settings = KiFireConfig.get();
		if (!tryExtendBlackfire(player, settings))
			return false;
		int extensionTicks = settings.rottenFleshExtensionSeconds() * 20;
		if (state == null) {
			ACTIVE.put(player, new State(false, extensionTicks));
			KiFireDebug.log(player, "Test started temporary Blackfire for "
					+ settings.rottenFleshExtensionSeconds() + "s");
		} else {
			ACTIVE.put(player, new State(false, state.remainingTicks() + extensionTicks));
			KiFireDebug.log(player, "Rotten flesh test passed; added "
					+ settings.rottenFleshExtensionSeconds() + "s");
		}
		player.setData(FIRE, true);
		applySprintBuff(player, settings);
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
			ACTIVE.put(player, new State(false, 20));
			player.setData(FIRE, true);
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
		player.removeData(FIRE);
		removeSprintSpeedBonus(player);
		LAST_GROUND_SPRINT_SPEED.remove(player);
		FIRE_SOUND_COOLDOWN.remove(player);
	}

	private static void updateActionGesture(ServerPlayer player) {
		if (!player.isAlive() || player.isSpectator()) {
			ACTION_GESTURES.remove(player);
			return;
		}

		ActionGesture gesture = ACTION_GESTURES.computeIfAbsent(player, ignored -> new ActionGesture());
		var input = player.getLastClientInput();
		boolean jump = input.jump();
		boolean crouch = input.shift();
		if (!hasBlackCandleInOffhand(player)) {
			if (gesture.phase != GesturePhase.WAIT_FOR_AIRBORNE_JUMP)
				gesture.reset();
			gesture.lastJump = jump;
			gesture.lastCrouch = crouch;
			return;
		}
		boolean jumpStarted = jump && !gesture.lastJump;
		boolean crouchStarted = crouch && !gesture.lastCrouch;

		switch (gesture.phase) {
			case WAIT_FOR_AIRBORNE_JUMP -> {
				if (jumpStarted && !player.onGround())
					gesture.phase = GesturePhase.WAIT_FOR_CROUCH;
			}
			case WAIT_FOR_CROUCH -> {
				if (crouchStarted) {
					gesture.phase = GesturePhase.HOLD_CROUCH;
					gesture.crouchTicks = 1;
				}
			}
			case HOLD_CROUCH -> {
				if (!crouch) {
					gesture.reset();
				} else if (++gesture.crouchTicks >= KiFireConfig.get().crouchHoldTicks()) {
					gesture.phase = GesturePhase.WAIT_FOR_STAND;
				}
			}
			case WAIT_FOR_STAND -> {
				if (!crouch && !player.isCrouching()) {
					KiFireConfig.Settings settings = KiFireConfig.get();
					if (!BlackCandleAdvancements.isBlackfireUnlocked(player)) {
						KiFireDebug.log(player, "Blackfire activation refused: Blackfire is not unlocked");
					} else if (player.getFoodData().getFoodLevel() > 0) {
						player.causeFoodExhaustion((float) settings.activationExhaustion());
						ACTIVE.put(player, new State(false, settings.fireDurationTicks()));
						player.setData(FIRE, true);
						BlackCandleAdvancements.awardBlackfireActivated(player);
						BlackfireBosses.recordActivation(player);
						KiFireDebug.log(player, "Blackfire activated for " + settings.fireDurationSeconds() + "s");
					} else {
						KiFireDebug.log(player, "Blackfire activation refused: food level is 0");
					}
					gesture.reset();
				}
			}
		}

		gesture.lastJump = jump;
		gesture.lastCrouch = crouch;
	}

	private static boolean hasBlackCandleInOffhand(ServerPlayer player) {
		return player.getOffhandItem().is(Blocks.DYED_CANDLE.pick(DyeColor.BLACK).asItem());
	}

	@SubscribeEvent
	public static void preventKiFireDamage(LivingIncomingDamageEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player))
			return;
		if (!KiFire.isVisible(player)) {
			KiFireDebug.error(player, "Incoming damage ignored: Blackfire effect flag is not active");
			return;
		}
		if (event.getSource().is(DamageTypes.ON_FIRE)) {
			event.setCanceled(true);
			KiFireDebug.log(player, "Canceled fire damage while Blackfire is active");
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
			ACTION_GESTURES.remove(player);
			LAST_GROUND_SPRINT_SPEED.remove(player);
			FIRE_SOUND_COOLDOWN.remove(player);
			player.removeData(FIRE);
			removeSprintSpeedBonus(player);
		}
	}

	public static boolean isVisible(Player player) {
		return !player.isSpectator() && Boolean.TRUE.equals(player.getExistingDataOrNull(FIRE));
	}

	private record State(boolean held, int remainingTicks) {
	}

	private enum GesturePhase {
		WAIT_FOR_AIRBORNE_JUMP, WAIT_FOR_CROUCH, HOLD_CROUCH, WAIT_FOR_STAND
	}

	private static final class ActionGesture {
		private GesturePhase phase = GesturePhase.WAIT_FOR_AIRBORNE_JUMP;
		private boolean lastJump;
		private boolean lastCrouch;
		private int crouchTicks;

		private void reset() {
			phase = GesturePhase.WAIT_FOR_AIRBORNE_JUMP;
			crouchTicks = 0;
		}
	}

	public record Input(boolean held) implements CustomPacketPayload {
		public static final Type<Input> TYPE = new Type<>(Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "ki_fire_input"));
		public static final StreamCodec<? super RegistryFriendlyByteBuf, Input> STREAM_CODEC =
				ByteBufCodecs.BOOL.map(Input::new, Input::held);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
