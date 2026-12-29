package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;

/** Registro dos efeitos visuais Blackfire no cliente. */
@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class XoqueClientEvents {

	private XoqueClientEvents() {
	}
}
