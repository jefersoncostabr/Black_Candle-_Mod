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
		var registrar = event.registrar("1");
		registrar.playToClient(KiFireDebug.Display.TYPE, KiFireDebug.Display.STREAM_CODEC,
				(payload, context) -> KiFireDebugOverlay.setEnabled(payload.enabled()));
		registrar.playToClient(KiFireDebug.ConsoleDisplay.TYPE, KiFireDebug.ConsoleDisplay.STREAM_CODEC,
				(payload, context) -> KiFireDebugOverlay.setConsoleEnabled(payload.enabled()));
		registrar.playToClient(KiFireDebug.ConsoleLine.TYPE, KiFireDebug.ConsoleLine.STREAM_CODEC,
				(payload, context) -> KiFireDebugOverlay.addConsoleLine(payload.message()));
		registrar.playToClient(KiFireDebug.ConsoleErrorLine.TYPE, KiFireDebug.ConsoleErrorLine.STREAM_CODEC,
				(payload, context) -> KiFireDebugOverlay.addErrorLine(payload.message()));
	}
}
