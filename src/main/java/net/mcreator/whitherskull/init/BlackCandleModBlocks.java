/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.whitherskull.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;

import net.mcreator.whitherskull.block.BancadaCanddleBlock;
import net.mcreator.whitherskull.BlackCandleMod;

import java.util.function.Function;

public class BlackCandleModBlocks {
	public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(BlackCandleMod.MODID);
	public static final DeferredBlock<Block> BANCADA_CANDDLE;
	static {
		BANCADA_CANDDLE = register("bancada_canddle", BancadaCanddleBlock::new);
	}

	// Start of user code block custom blocks
	// End of user code block custom blocks
	private static <B extends Block> DeferredBlock<B> register(String name, Function<BlockBehaviour.Properties, ? extends B> supplier) {
		return REGISTRY.registerBlock(name, supplier);
	}
}