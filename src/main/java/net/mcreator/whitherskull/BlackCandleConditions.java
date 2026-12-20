package net.mcreator.whitherskull;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class BlackCandleConditions {
	private BlackCandleConditions() {
	}

	public static boolean hasLitBlackCandleAbove(Level level, BlockPos pos) {
		var candle = level.getBlockState(pos.above());
		return candle.is(Blocks.DYED_CANDLE.pick(DyeColor.BLACK))
				&& candle.getValue(BlockStateProperties.LIT);
	}

	public static boolean isNightWithLitBlackCandleAbove(Level level, BlockPos pos) {
		return hasLitBlackCandleAbove(level, pos) && isNight(level);
	}

	public static boolean isNight(Level level) {
		long timeOfDay = Math.floorMod(level.getOverworldClockTime(), 24000L);
		return timeOfDay >= 13000L && timeOfDay < 23000L;
	}
}
