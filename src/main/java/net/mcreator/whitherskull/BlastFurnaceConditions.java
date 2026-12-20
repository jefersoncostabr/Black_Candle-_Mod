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

	public static boolean advancementConditionSatisfied(Level level, BlockPos pos, ItemStack input, ItemStack result) {
		if (!(level instanceof ServerLevel serverLevel) || !conditionSatisfied(level, pos)
				|| input.isEmpty() || result.isEmpty())
			return false;

		boolean[] matchedRecipe = { false };
		ConditionalBlastingRecipe.withFurnaceContext(serverLevel, pos, () ->
				matchedRecipe[0] = serverLevel.recipeAccess().getRecipes().stream()
						.anyMatch(holder -> holder.value() instanceof ConditionalBlastingRecipe recipe
								&& recipe.matches(new SingleRecipeInput(input), serverLevel)
								&& ItemStack.isSameItemSameComponents(recipe.assemble(new SingleRecipeInput(input)), result)));
		return matchedRecipe[0];
	}

	public static boolean isResultBlocked(Container container, int slot, ItemStack stack) {
		if (slot != 2 || stack.isEmpty() || !(container instanceof AbstractFurnaceBlockEntity furnace))
			return false;
		Level level = furnace.getLevel();
		return level instanceof ServerLevel serverLevel
				&& level.getBlockState(furnace.getBlockPos()).is(Blocks.BLAST_FURNACE)
				&& !conditionSatisfied(level, furnace.getBlockPos())
				&& isConditionalBlastingOutput(serverLevel, stack);
	}

	private static boolean isConditionalBlastingOutput(ServerLevel level, ItemStack stack) {
		return !stack.isEmpty() && level.recipeAccess().getRecipes().stream()
				.anyMatch(holder -> holder.value() instanceof ConditionalBlastingRecipe recipe
						&& ItemStack.isSameItemSameComponents(
								recipe.assemble(new SingleRecipeInput(ItemStack.EMPTY)), stack));
	}
}
