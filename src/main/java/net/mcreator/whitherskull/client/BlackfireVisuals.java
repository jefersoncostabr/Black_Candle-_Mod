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
	public static final ContextKey<Float> FLAME_ROTATION_X = new ContextKey<>(
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "blackfire_flame_rotation_x"));
	public static final ContextKey<Float> FLAME_ROTATION_Y = new ContextKey<>(
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "blackfire_flame_rotation_y"));

	private BlackfireVisuals() {
	}

	@SubscribeEvent
	public static void registerRenderState(RegisterRenderStateModifiersEvent event) {
		event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
			@Override
			public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
				if (avatar instanceof Player player && KiFire.isBlackfireAuraConcentrating(player)) {
					double phase = (player.tickCount + state.partialTick) * 1.7;
					state.bodyRot += (float) Math.sin(phase) * 1.5F;
					state.xRot += (float) Math.sin(phase * 1.31) * 0.4F;
				}

				Float scale = null;
				if (avatar instanceof Player player && KiFire.isVisible(player)) {
					scale = NORMAL_FLAME_SCALE + 1.5F * flameBurstProgress(player);
				}
				state.setRenderData(FLAME_SCALE, scale);
				Float bodyTilt = null;
				if (avatar instanceof Player player && KiFire.isVisible(player)
						&& KiFire.isLevitating(player) && !player.onGround() && !player.isFallFlying()) {
					Vec3 movement = player.getDeltaMovement();
					var localPlayer = Minecraft.getInstance().player;
					boolean horizontalInput = localPlayer == player && (localPlayer.input.keyPresses.forward()
							|| localPlayer.input.keyPresses.backward() || localPlayer.input.keyPresses.left()
							|| localPlayer.input.keyPresses.right());
					if (horizontalInput || movement.horizontalDistanceSqr() > 0.000001) {
						double bodyYaw = Math.toRadians(player.yBodyRot);
						double forwardX = -Math.sin(bodyYaw);
						double forwardZ = Math.cos(bodyYaw);
						double forwardSpeed = movement.x * forwardX + movement.z * forwardZ;
						boolean flyingBackward = forwardSpeed < -0.0001;
						if (localPlayer == player && localPlayer.input.keyPresses.backward()
								&& !localPlayer.input.keyPresses.forward())
							flyingBackward = true;
						bodyTilt = (flyingBackward ? -1.0F : 1.0F) * (float) Math.PI / 4.0F;
					}
				}
				state.setRenderData(FLIGHT_BODY_TILT, bodyTilt);
				Float flameRotation = avatar instanceof Player player && KiFire.isVisible(player)
						&& KiFire.isLevitating(player)
						? (float) Math.PI - (bodyTilt == null ? 0.0F : bodyTilt) : null;
				state.setRenderData(FLAME_ROTATION_X, flameRotation);
				Float flameYaw = null;
				if (avatar instanceof Player player && KiFire.isVisible(player)) {
					float cameraYaw = Minecraft.getInstance().gameRenderer.mainCamera().yRot();
					flameYaw = (float) Math.toRadians(Math.IEEEremainder(cameraYaw - player.yBodyRot, 360.0));
				}
				state.setRenderData(FLAME_ROTATION_Y, flameYaw);
			}
		});
	}

	public static float flameBurstProgress(Player player) {
		float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
		return DeepImpact.flameBurstProgress(player, partialTick);
	}
}
