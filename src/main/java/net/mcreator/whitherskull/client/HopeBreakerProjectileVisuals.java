package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.HopeBreakerProjectile;
import net.mcreator.whitherskull.KiFire;
import net.mcreator.whitherskull.init.BlackCandleModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownTridentRenderer;
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class HopeBreakerProjectileVisuals {
	public static final ContextKey<ItemStackRenderState> ITEM = new ContextKey<>(
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "hope_breaker_projectile_item"));

	private HopeBreakerProjectileVisuals() {
	}

	@SubscribeEvent
	public static void registerRenderState(RegisterRenderStateModifiersEvent event) {
		event.registerEntityModifier(ThrownTridentRenderer.class, (ThrownTrident trident, ThrownTridentRenderState state) -> {
			if (!trident.getExistingData(HopeBreakerProjectile.IS_HOPE_BREAKER).orElse(false))
				return;
			var player = Minecraft.getInstance().player;
			if (player != null && trident.getOwner() == player && KiFire.hasBlackCandleInOffhand(player)
					&& state.outlineColor == 0)
				state.outlineColor = ARGB.opaque(trident.getTeamColor());
			ItemStack stack = new ItemStack(BlackCandleModItems.HOPE_BREAKER.get());
			stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, trident.isFoil());
			ItemStackRenderState itemState = new ItemStackRenderState();
			Minecraft.getInstance().getItemModelResolver().updateForNonLiving(itemState, stack, ItemDisplayContext.GROUND, trident);
			state.setRenderData(ITEM, itemState);
		});
	}
}
