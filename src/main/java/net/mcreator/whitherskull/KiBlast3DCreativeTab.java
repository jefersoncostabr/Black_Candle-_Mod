package net.mcreator.whitherskull;

import net.mcreator.whitherskull.init.BlackCandleModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class KiBlast3DCreativeTab {
	private KiBlast3DCreativeTab() {
	}

	@SubscribeEvent
	public static void addKiBlast3D(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.COMBAT) {
			event.accept(BlackCandleModItems.KI_BLAST_3D.get());
			event.accept(BlackCandleModItems.STRIKE.get());
		}
	}
}
