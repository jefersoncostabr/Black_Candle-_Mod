package net.mcreator.whitherskull;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

public final class BlastFurnaceConditions {
	private BlastFurnaceConditions() {
	}

	public static boolean conditionSatisfied(Level level, BlockPos pos) {
		return level.getBlockState(pos).is(Blocks.BLAST_FURNACE)
				&& BlackCandleConditions.isNightWithLitBlackCandleAbove(level, pos);
	}

	public static boolean advancementConditionSatisfied(Level level, BlockPos pos) {
		return level.getBlockState(pos).is(Blocks.BLAST_FURNACE)
				&& BlackCandleConditions.hasLitBlackCandleAbove(level, pos);
	}

	public static boolean isResultBlocked(Container container, int slot, ItemStack stack) {
		if (slot != 2 || stack.isEmpty() || !(container instanceof AbstractFurnaceBlockEntity furnace))
			return false;
		Level level = furnace.getLevel();
		return level instanceof ServerLevel serverLevel
				&& level.getBlockState(furnace.getBlockPos()).is(Blocks.BLAST_FURNACE)
				&& !conditionSatisfied(level, furnace.getBlockPos())
				&& serverLevel.recipeAccess().getRecipes().stream()
						.anyMatch(holder -> holder.value() instanceof ConditionalBlastingRecipe recipe
								&& recipe.assemble(new SingleRecipeInput(ItemStack.EMPTY)).is(stack.getItem()));
	}
}
