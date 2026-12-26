package net.mcreator.whitherskull.procedures;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;

public class BancadaCanddleFlameIndexProcedure {
	public static double execute(LevelAccessor world, double x, double y, double z) {
		double burnTime = 0;
		burnTime = getBlockNBTNumber(world, BlockPos.containing(x, y, z), "burnTime");
		if (200 < burnTime) {
			burnTime = 200;
		}
		if (burnTime < 1) {
			return 13;
		}
		return 13 - Math.floor(((burnTime - 1) * 13) / 200);
	}

	private static double getBlockNBTNumber(LevelAccessor world, BlockPos pos, String tag) {
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity != null)
			return blockEntity.getPersistentData().getDoubleOr(tag, 0);
		return -1;
	}
}