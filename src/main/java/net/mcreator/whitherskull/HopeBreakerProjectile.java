package net.mcreator.whitherskull;

import net.mcreator.whitherskull.init.BlackCandleModItems;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class HopeBreakerProjectile {
	public static final AttachmentType<Boolean> IS_HOPE_BREAKER = AttachmentType.builder(() -> false)
			.sync(ByteBufCodecs.BOOL).build();
	private static final Identifier ATTACHMENT_ID = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "hope_breaker_projectile");

	private HopeBreakerProjectile() {
	}

	@SubscribeEvent
	public static void registerAttachment(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ATTACHMENT_ID, () -> IS_HOPE_BREAKER);
	}

	@SubscribeEvent
	public static void onEntityJoin(EntityJoinLevelEvent event) {
		if (!event.getLevel().isClientSide() && event.getEntity() instanceof ThrownTrident trident
				&& trident.getPickupItemStackOrigin().is(BlackCandleModItems.HOPE_BREAKER.get()))
			trident.setData(IS_HOPE_BREAKER, true);
	}
}
