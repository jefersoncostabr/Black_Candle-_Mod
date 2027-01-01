package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.BlackfireTwo;
import net.mcreator.whitherskull.KiFire;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class BlackfireOutlineVisuals {
	private static final int BLACKFIRE_ONE_INTERVAL_TICKS = 60;
	private static final int BLACKFIRE_TWO_INTERVAL_TICKS = 24;
	private static final int BLACKFIRE_OUTLINE_MARKER = 0xFFFF00FF;

	private BlackfireOutlineVisuals() {
	}

	@SubscribeEvent
	public static void registerRenderState(RegisterRenderStateModifiersEvent event) {
		event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
			@Override
			public <T extends Avatar & ClientAvatarEntity> void accept(
					T avatar, AvatarRenderState state) {
				if (!(avatar instanceof Player player) || !KiFire.isBlackfireAuraActive(player))
					return;

				int pulseColor = getPulseColor(player);
				if (pulseColor != 0 && isVisibleAroundWholePlayer(player))
					state.outlineColor = pulseColor;
			}
		});
	}

	public static int getFirstPersonPulseColor(Player player) {
		return KiFire.isBlackfireAuraActive(player) ? getPulseColor(player) : 0;
	}

	private static int getPulseColor(Player player) {
		int interval = BlackfireTwo.isActive(player)
				? BLACKFIRE_TWO_INTERVAL_TICKS
				: BLACKFIRE_ONE_INTERVAL_TICKS;
		int phase = Math.floorMod(player.tickCount + player.getId(), interval);
		int pulseTicks = interval / 2;
		if (phase >= pulseTicks)
			return 0;

		double progress = phase / (double) (pulseTicks - 1);
		double fade = progress < 0.5
				? smoothStep(progress * 2.0)
				: smoothStep((1.0 - progress) * 2.0);
		int alpha = (int) Math.round(fade * 255.0);
		return alpha == 0 ? 0 : ARGB.color(alpha, BLACKFIRE_OUTLINE_MARKER);
	}

	private static double smoothStep(double value) {
		return value * value * (3.0 - 2.0 * value);
	}

	private static boolean isVisibleAroundWholePlayer(Player player) {
		Minecraft minecraft = Minecraft.getInstance();
		Vec3 cameraPosition = minecraft.gameRenderer.mainCamera().position();
		AABB bounds = player.getBoundingBox();
		double[] xs = { bounds.minX + 0.02, bounds.maxX - 0.02 };
		double[] ys = { bounds.minY + 0.02, bounds.maxY - 0.02 };
		double[] zs = { bounds.minZ + 0.02, bounds.maxZ - 0.02 };

		for (double x : xs) {
			for (double y : ys) {
				for (double z : zs) {
					if (!hasClearView(player, cameraPosition, new Vec3(x, y, z)))
						return false;
				}
			}
		}

		Vec3 center = bounds.getCenter();
		return hasClearView(player, cameraPosition, center);
	}

	private static boolean hasClearView(Player player, Vec3 from, Vec3 to) {
		return player.level().clipIncludingBorder(new ClipContext(
				from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player))
				.getType() == HitResult.Type.MISS;
	}
}
