package net.mcreator.whitherskull;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class DeepImpact {
	private static final int HOLD_TICKS = 40;
	private static final int FLAME_BURST_TICKS = 40;
	private static final float EXPLOSION_RADIUS = 4.0F;
	private static final AttachmentType<Long> FLAME_BURST_UNTIL = AttachmentType.builder(() -> 0L)
			.sync(ByteBufCodecs.VAR_LONG).build();
	private static final TagKey<Block> BREAKABLE_BLOCKS = BlockTags.create(
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "deep_impact_breakable"));
	private static final TagKey<Item> WEAPONS = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "deep_impact_weapons"));
	private static final Map<ServerPlayer, AttackGesture> ATTACK_GESTURES = new IdentityHashMap<>();
	private static final ExplosionDamageCalculator DAMAGE_CALCULATOR = new ExplosionDamageCalculator() {
		@Override
		public boolean shouldBlockExplode(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, float power) {
			return state.is(BREAKABLE_BLOCKS);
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
			return 0.5F;
		}
	};

	private DeepImpact() {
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

	@SubscribeEvent
	public static void registerPayload(RegisterPayloadHandlersEvent event) {
		event.registrar("1").playToServer(AttackInput.TYPE, AttackInput.STREAM_CODEC, (payload, context) -> {
			if (context.player() instanceof ServerPlayer player)
				setAttackHeld(player, payload.held());
		});
	}

	private static void setAttackHeld(ServerPlayer player, boolean held) {
		if (!held) {
			ATTACK_GESTURES.remove(player);
		} else {
			ATTACK_GESTURES.computeIfAbsent(player, ignored -> new AttackGesture());
		}
	}

	public static void onBlackfireActivated(ServerPlayer player) {
		AttackGesture gesture = ATTACK_GESTURES.get(player);
		if (gesture != null && !gesture.triggered && hasValidMainHand(player)
				&& !BlackfireTwo.reservesAttack(player))
			trigger(player, gesture);
	}

	public static void tick(ServerPlayer player) {
		AttackGesture gesture = ATTACK_GESTURES.get(player);
		if (gesture == null || gesture.triggered)
			return;
		if (BlackfireTwo.reservesAttack(player)) {
			ATTACK_GESTURES.remove(player);
			return;
		}
		if (!player.isAlive() || player.isSpectator() || !KiFire.isVisible(player) || !hasValidMainHand(player)) {
			gesture.holdTicks = 0;
			return;
		}
		if (++gesture.holdTicks >= HOLD_TICKS)
			trigger(player, gesture);
	}

	private static boolean hasValidMainHand(ServerPlayer player) {
		ItemStack item = player.getMainHandItem();
		return item.isEmpty() || item.is(WEAPONS);
	}

	private static void trigger(ServerPlayer player, AttackGesture gesture) {
		gesture.triggered = true;
		ServerLevel level = (ServerLevel) player.level();
		player.setData(FLAME_BURST_UNTIL, level.getGameTime() + FLAME_BURST_TICKS);
		level.explode(player, null, DAMAGE_CALCULATOR, player.getX(), player.getY(), player.getZ(),
				EXPLOSION_RADIUS, false, Level.ExplosionInteraction.TNT);
	}

	@SubscribeEvent
	public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player)
			ATTACK_GESTURES.remove(player);
	}

	public record AttackInput(boolean held) implements CustomPacketPayload {
		public static final Type<AttackInput> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
				BlackCandleMod.MODID, "deep_impact_attack_input"));
		public static final StreamCodec<? super RegistryFriendlyByteBuf, AttackInput> STREAM_CODEC =
				ByteBufCodecs.BOOL.map(AttackInput::new, AttackInput::held);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	private static final class AttackGesture {
		private int holdTicks;
		private boolean triggered;
	}
}
