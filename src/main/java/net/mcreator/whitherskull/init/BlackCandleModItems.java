/*
*    MCreator note: This file will be REGENERATED on each build.
*/
package net.mcreator.whitherskull.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.entity.EquipmentSlot;

import net.mcreator.whitherskull.item.HopeBreakerItem;
import net.mcreator.whitherskull.item.CoracaoObscuroItem;
import net.mcreator.whitherskull.BlackCandleMod;

import java.util.function.Function;

public class BlackCandleModItems {
	public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(BlackCandleMod.MODID);
	public static final DeferredItem<Item> HOPE_BREAKER;
	public static final DeferredItem<Item> BANCADA_CANDDLE;
	public static final DeferredItem<Item> CORACAO_OBSCURO;
	static {
		HOPE_BREAKER = register("hope_breaker", HopeBreakerItem::new);
		BANCADA_CANDDLE = block(BlackCandleModBlocks.BANCADA_CANDDLE);
		CORACAO_OBSCURO = register("coracao_obscuro", CoracaoObscuroItem::new);
	}
	// Start of user code block custom items
	public static final DeferredItem<Item> KI_BLAST_3D = register("ki_blast_3d",
			net.mcreator.whitherskull.item.KiBlast3DItem::new);
	public static final DeferredItem<Item> STRIKE = register("strike",
			net.mcreator.whitherskull.item.StrikeItem::new);
	public static final DeferredItem<Item> CURSED_BLACK_CANDLE = register("cursed_black_candle",
			properties -> new Item(properties.stacksTo(1).equippable(EquipmentSlot.OFFHAND).component(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
	public static final DeferredItem<Item> TUTORIAL_BOOK = register("tutorial_book", properties -> new net.minecraft.world.item.WrittenBookItem(properties.stacksTo(1)
			.component(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true).component(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT, net.mcreator.whitherskull.TutorialBook.content())));

	// End of user code block custom items
	private static <I extends Item> DeferredItem<I> register(String name, Function<Item.Properties, ? extends I> supplier) {
		return REGISTRY.registerItem(name, supplier, Item.Properties::new);
	}

	private static DeferredItem<Item> block(DeferredHolder<Block, Block> block) {
		return block(block, new Item.Properties());
	}

	private static DeferredItem<Item> block(DeferredHolder<Block, Block> block, Item.Properties properties) {
		return REGISTRY.registerItem(block.getId().getPath(), prop -> new BlockItem(block.get(), prop), () -> properties);
	}
}