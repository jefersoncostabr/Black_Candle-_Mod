/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.whitherskull.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

import net.minecraft.world.item.Item;

import net.mcreator.whitherskull.item.HopeBreakerItem;
import net.mcreator.whitherskull.BlackCandleMod;

import java.util.function.Function;

public class BlackCandleModItems {
	public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(BlackCandleMod.MODID);
	public static final DeferredItem<Item> HOPE_BREAKER;
	static {
		HOPE_BREAKER = register("hope_breaker", HopeBreakerItem::new);
	}

	// Start of user code block custom items
	// End of user code block custom items
	private static <I extends Item> DeferredItem<I> register(String name, Function<Item.Properties, ? extends I> supplier) {
		return REGISTRY.registerItem(name, supplier, Item.Properties::new);
	}
}