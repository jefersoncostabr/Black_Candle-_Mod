package net.mcreator.whitherskull.procedures;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

public class BancadaCanddleTickProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z) {
		double burnTime = 0;
		double cookTime = 0;
		double outputAmount = 0;
		boolean canCook = false;
		boolean hasFuel = false;
		BlockPos pos = BlockPos.containing(x, y, z);
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (!(blockEntity instanceof Container container))
			return;

		burnTime = getBlockNBTNumber(blockEntity, "burnTime");
		cookTime = getBlockNBTNumber(blockEntity, "cookTime");
		ItemStack fuel = container.getItem(0);
		ItemStack input = container.getItem(2);
		ItemStack output = container.getItem(1);
		canCook = input.is(Items.SLIME_BALL) && (output.isEmpty() || output.is(Items.ENDER_PEARL) && output.getCount() < 16);
		hasFuel = fuel.is(Items.ROTTEN_FLESH);
		if (burnTime < 1 && canCook && hasFuel) {
			container.removeItem(0, 1);
			burnTime = 200;
		}
		if (0 < burnTime) {
			burnTime = burnTime - 1;
			if (canCook) {
				cookTime = cookTime + 1;
				if (!(cookTime < 200)) {
					cookTime = 0;
					container.removeItem(2, 1);
					outputAmount = container.getItem(1).getCount() + 1;
					container.setItem(1, new ItemStack(Items.ENDER_PEARL, (int) outputAmount));
				}
			} else {
				cookTime = 0;
			}
		} else {
			cookTime = 0;
		}
		if (!world.isClientSide()) {
			BlockState _bs = world.getBlockState(pos);
			blockEntity.getPersistentData().putDouble("burnTime", burnTime);
			blockEntity.getPersistentData().putDouble("cookTime", cookTime);
			blockEntity.setChanged();
			if (world instanceof Level _level)
				_level.sendBlockUpdated(pos, _bs, _bs, 3);
		}
	}

	private static double getBlockNBTNumber(BlockEntity blockEntity, String tag) {
		return blockEntity.getPersistentData().getDoubleOr(tag, 0);
	}
}
