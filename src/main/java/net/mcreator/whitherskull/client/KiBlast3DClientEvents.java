package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.client.renderer.StrikeProjectileRenderer;
import net.mcreator.whitherskull.client.renderer.KiBlast3DProjectileRenderer;
import net.mcreator.whitherskull.init.KiBlast3DEntityTypes;
import net.mcreator.whitherskull.init.StrikeEntityTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class KiBlast3DClientEvents {
	private KiBlast3DClientEvents() {
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(KiBlast3DEntityTypes.KI_BLAST_3D.get(), KiBlast3DProjectileRenderer::new);
		event.registerEntityRenderer(StrikeEntityTypes.STRIKE.get(), StrikeProjectileRenderer::new);
	}
}
