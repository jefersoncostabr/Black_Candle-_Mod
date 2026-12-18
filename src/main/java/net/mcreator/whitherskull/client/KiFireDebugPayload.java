package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.KiFireDebug;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class KiFireDebugPayload {
	private KiFireDebugPayload() {
	}

	@SubscribeEvent
	public static void register(RegisterPayloadHandlersEvent event) {
		event.registrar("1").playToClient(KiFireDebug.Display.TYPE, KiFireDebug.Display.STREAM_CODEC,
				(payload, context) -> KiFireDebugOverlay.setEnabled(payload.enabled()));
	}
}
