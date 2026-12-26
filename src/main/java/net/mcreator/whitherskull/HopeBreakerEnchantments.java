package net.mcreator.whitherskull;

import net.mcreator.whitherskull.init.BlackCandleModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class HopeBreakerEnchantments {
	private HopeBreakerEnchantments() {
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onAnvilUpdate(AnvilUpdateEvent event) {
		ItemStack result = event.getOutput();
		if (!result.is(BlackCandleModItems.HOPE_BREAKER.get()))
			return;

		if (!event.getRight().isEmpty() && event.getXpCost() > 0)
			event.setXpCost(Math.max(1, (event.getXpCost() + 1) / 2));

		if (riptideLevel(result) > riptideLevel(event.getLeft()))
			event.setCanceled(true);
	}

	private static int riptideLevel(ItemStack stack) {
		for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet()) {
			if (entry.getKey().is(Enchantments.RIPTIDE))
				return entry.getIntValue();
		}
		return 0;
	}
}
