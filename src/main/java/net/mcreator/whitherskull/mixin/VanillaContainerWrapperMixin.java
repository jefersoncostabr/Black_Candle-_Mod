package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.BlastFurnaceConditions;
import net.minecraft.world.Container;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = VanillaContainerWrapper.class, remap = false)
public abstract class VanillaContainerWrapperMixin {
	@Shadow @Final private Container container;

	@Inject(method = "extract", at = @At("HEAD"), cancellable = true)
	private void whitherSkull$blockExtraction(int index, ItemResource resource, int amount,
			TransactionContext transaction, CallbackInfoReturnable<Integer> callback) {
		if (BlastFurnaceConditions.isResultBlocked(container, index, resource.toStack()))
			callback.setReturnValue(0);
	}
}
