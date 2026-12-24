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
			}
		});
	}

	public static float flameBurstProgress(Player player) {
		float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
		return DeepImpact.flameBurstProgress(player, partialTick);
	}
}
