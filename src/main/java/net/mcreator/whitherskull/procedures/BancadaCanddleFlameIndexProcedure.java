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
			return 55;
		}
		return (13 - Math.floor(((burnTime - 1) * 14) / 200)) * 4 + (Math.floor((200 - burnTime) / 3) - Math.floor(Math.floor((200 - burnTime) / 3) / 4) * 4);
	}

	private static double getBlockNBTNumber(LevelAccessor world, BlockPos pos, String tag) {
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity != null)
			return blockEntity.getPersistentData().getDoubleOr(tag, 0);
		return -1;
	}
}
