package net.mcreator.whitherskull;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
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
	private static final AttachmentType<Boolean> FIRE = AttachmentType.builder(() -> false)
			.sync(ByteBufCodecs.BOOL).build();
	private static final Map<ServerPlayer, State> ACTIVE = new IdentityHashMap<>();
	private static final Map<ServerPlayer, ActionGesture> ACTION_GESTURES = new IdentityHashMap<>();
	private static final Map<ServerPlayer, Double> LAST_GROUND_SPRINT_SPEED = new IdentityHashMap<>();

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
					&& hasBlackCandleInOffhand(player)) {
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
					|| (wet && !player.isOnFire()) || (!state.held() && state.remainingTicks() <= 1)) {
				player.removeData(FIRE);
				player.setRemainingFireTicks(0);
				removeSprintSpeedBonus(player);
				LAST_GROUND_SPRINT_SPEED.remove(player);
				iterator.remove();
			} else {
				if (!wet)
					player.setRemainingFireTicks(20);
				KiFireConfig.Settings settings = KiFireConfig.get();
				applySprintBuff(player, settings);
				maintainSprintJumpSpeed(player, settings);
				applySprintExhaustion(player, settings);
				if (!state.held())
					entry.setValue(new State(false, state.remainingTicks() - 1));
			}
		}

		for (var level : event.getServer().getAllLevels()) {
			for (ServerPlayer player : level.players())
				updateActionGesture(player);
		}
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
		boolean specialSprint = player.isSprinting() && settings.sprintSpeedBonus() > 0.0
				&& player.getFoodData().getFoodLevel() >= 3;
		if (!specialSprint) {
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

	private static void applySprintExhaustion(ServerPlayer player, KiFireConfig.Settings settings) {
		if (!player.isSprinting() || settings.sprintSpeedBonus() <= 0.0
				|| player.getFoodData().getFoodLevel() < 3)
			return;
		double distanceMoved = player.getDeltaMovement().horizontalDistance();
		if (distanceMoved > 0.0)
			player.causeFoodExhaustion((float) (settings.sprintSpeedBonus() * distanceMoved));
	}

	private static void removeSprintSpeedBonus(ServerPlayer player) {
		AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
		if (movementSpeed != null)
			movementSpeed.removeModifier(SPRINT_SPEED_MODIFIER_ID);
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
					ACTIVE.put(player, new State(false, KiFireConfig.get().fireDurationTicks()));
					player.setData(FIRE, true);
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
		if (event.getEntity() instanceof ServerPlayer player && ACTIVE.containsKey(player)
				&& event.getSource().is(DamageTypes.ON_FIRE))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			ACTIVE.remove(player);
			ACTION_GESTURES.remove(player);
			LAST_GROUND_SPRINT_SPEED.remove(player);
			player.removeData(FIRE);
			player.setRemainingFireTicks(0);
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
