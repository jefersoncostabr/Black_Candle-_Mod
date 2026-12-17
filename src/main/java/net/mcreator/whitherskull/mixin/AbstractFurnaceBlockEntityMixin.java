package net.mcreator.whitherskull.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.mcreator.whitherskull.BlastFurnaceConditions;
import net.mcreator.whitherskull.ConditionalBlastingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
	@Shadow private int cookingTimer;
	@Shadow private int cookingTotalTime;
	@Shadow private float speedMultiplier;

	@WrapMethod(method = "serverTick")
	private static void whitherSkull$tick(ServerLevel level, BlockPos pos, BlockState state,
			AbstractFurnaceBlockEntity entity, Operation<Void> original) {
		if (!(entity instanceof BlastFurnaceBlockEntity)) {
			original.call(level, pos, state, entity);
			return;
		}
		ConditionalBlastingRecipe.withFurnaceContext(level, pos, () -> {
			AbstractFurnaceBlockEntityMixin furnace = (AbstractFurnaceBlockEntityMixin) (Object) entity;
			if (furnace.cookingTimer == 0)
				whitherSkull$setCookingTime(level, entity, furnace, RecipeType.BLASTING);
			original.call(level, pos, state, entity);
		});
	}

	private static <T extends AbstractCookingRecipe> void whitherSkull$setCookingTime(ServerLevel level,
			AbstractFurnaceBlockEntity entity, AbstractFurnaceBlockEntityMixin furnace, RecipeType<T> type) {
		level.recipeAccess().getRecipeFor(type, new SingleRecipeInput(entity.getItem(0)), level)
				.filter(holder -> holder.value() instanceof ConditionalBlastingRecipe)
				.ifPresent(holder -> {
					int duration = holder.value().cookingTime();
					furnace.cookingTotalTime = furnace.speedMultiplier > 0
							? (int) Math.ceil(duration / furnace.speedMultiplier) : duration;
				});
	}

	@Inject(method = "canTakeItemThroughFace", at = @At("HEAD"), cancellable = true)
	private void whitherSkull$blockAutomation(int slot, ItemStack stack, Direction side,
			CallbackInfoReturnable<Boolean> callback) {
		AbstractFurnaceBlockEntity furnace = (AbstractFurnaceBlockEntity) (Object) this;
		if (BlastFurnaceConditions.isResultBlocked(furnace, slot, stack))
			callback.setReturnValue(false);
	}
}
