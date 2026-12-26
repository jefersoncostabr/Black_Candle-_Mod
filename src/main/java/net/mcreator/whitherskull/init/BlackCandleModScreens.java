/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.whitherskull.init;

import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.mcreator.whitherskull.client.gui.BancadaCanddleGuiScreen;

@EventBusSubscriber(Dist.CLIENT)
public class BlackCandleModScreens {
	@SubscribeEvent
	public static void clientLoad(RegisterMenuScreensEvent event) {
		event.register(BlackCandleModMenus.BANCADA_CANDDLE_GUI.get(), BancadaCanddleGuiScreen::new);
	}

	public interface ScreenAccessor {
		void updateMenuState(int elementType, String name, Object elementState);
	}
}