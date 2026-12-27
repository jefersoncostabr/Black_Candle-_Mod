package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.DeepImpact;
import net.mcreator.whitherskull.KiFire;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class BlackfireVisuals {
	public static final float NORMAL_FLAME_SCALE = 1.3F;
	public static final ContextKey<Float> FLAME_SCALE = new ContextKey<>(
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "blackfire_flame_scale"));
	public static final ContextKey<Float> FLIGHT_BODY_TILT = new ContextKey<>(
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "blackfire_flight_body_tilt"));

	private BlackfireVisuals() {
	}

	@SubscribeEvent
	public static void registerRenderState(RegisterRenderStateModifiersEvent event) {
		event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
			@Override
			public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
				Float scale = avatar instanceof Player player && KiFire.isVisible(player)
						? NORMAL_FLAME_SCALE + 1.5F * flameBurstProgress(player) : null;
				state.setRenderData(FLAME_SCALE, scale);
				Float bodyTilt = null;
				if (avatar instanceof Player player && KiFire.isVisible(player) && !player.onGround()) {
					Vec3 movement = player.getDeltaMovement();
					var localPlayer = Minecraft.getInstance().player;
					boolean horizontalInput = localPlayer == player && (localPlayer.input.keyPresses.forward()
							|| localPlayer.input.keyPresses.backward() || localPlayer.input.keyPresses.left()
							|| localPlayer.input.keyPresses.right());
					if (horizontalInput || movement.horizontalDistanceSqr() > 0.000001)
						bodyTilt = (float) Math.PI / 4.0F;
				}
				state.setRenderData(FLIGHT_BODY_TILT, bodyTilt);
			}
		});
	}

	public static float flameBurstProgress(Player player) {
		float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
		return DeepImpact.flameBurstProgress(player, partialTick);
	}
}
