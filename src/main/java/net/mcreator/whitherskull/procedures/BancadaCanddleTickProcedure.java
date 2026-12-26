package net.mcreator.whitherskull.procedures;

import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import net.neoforged.neoforge.capabilities.Capabilities;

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
		burnTime = getBlockNBTNumber(world, BlockPos.containing(x, y, z), "burnTime");
		cookTime = getBlockNBTNumber(world, BlockPos.containing(x, y, z), "cookTime");
		canCook = (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 2).copy()).getItem() == Items.SLIME_BALL && ((itemFromBlockInventory(world, BlockPos.containing(x, y, z), 1).copy()).getItem() == ItemStack.EMPTY.getItem()
				|| (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 1).copy()).getItem() == Items.ENDER_PEARL && itemFromBlockInventory(world, BlockPos.containing(x, y, z), 1).getCount() < 16);
		hasFuel = (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 0).copy()).getItem() == Items.ROTTEN_FLESH;
		if (burnTime < 1 && canCook && hasFuel) {
			if (world instanceof ServerLevel _serverLevel) {
				BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
				if (_be instanceof Container _container) {
					_container.removeItem(0, 1);
				}
			}
			burnTime = 200;
		}
		if (0 < burnTime) {
			burnTime = burnTime - 1;
			if (canCook) {
				cookTime = cookTime + 1;
				if (!(cookTime < 200)) {
					cookTime = 0;
					if (world instanceof ServerLevel _serverLevel) {
						BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
						if (_be instanceof Container _container) {
							_container.removeItem(2, 1);
						}
					}
					outputAmount = itemFromBlockInventory(world, BlockPos.containing(x, y, z), 1).getCount() + 1;
					if (world instanceof ServerLevel _serverLevel) {
						BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
						if (_be instanceof Container _container) {
							ItemStack _setstack = new ItemStack(Items.ENDER_PEARL).copy();
							_setstack.setCount((int) outputAmount);
							_container.setItem(1, _setstack);
						}
					}
				}
			} else {
				cookTime = 0;
			}
		} else {
			cookTime = 0;
		}
		if (!world.isClientSide()) {
			BlockPos _bp = BlockPos.containing(x, y, z);
			BlockEntity _blockEntity = world.getBlockEntity(_bp);
			BlockState _bs = world.getBlockState(_bp);
			if (_blockEntity != null) {
				_blockEntity.getPersistentData().putDouble("burnTime", burnTime);
				_blockEntity.getPersistentData().putDouble("cookTime", cookTime);
			}
			if (world instanceof Level _level)
				_level.sendBlockUpdated(_bp, _bs, _bs, 3);
		}
	}

	private static double getBlockNBTNumber(LevelAccessor world, BlockPos pos, String tag) {
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity != null)
			return blockEntity.getPersistentData().getDoubleOr(tag, 0);
		return -1;
	}

	private static ItemStack itemFromBlockInventory(LevelAccessor world, BlockPos pos, int slot) {
		if (world instanceof ILevelExtension ext) {
			ResourceHandler<ItemResource> itemHandler = ext.getCapability(Capabilities.Item.BLOCK, pos, null);
			if (itemHandler != null)
				return ItemUtil.getStack(itemHandler, slot);
		}
		return ItemStack.EMPTY;
	}
}