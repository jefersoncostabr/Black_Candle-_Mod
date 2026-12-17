package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.BlastFurnaceConditions;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {
	@Shadow @Final public Container container;
	@Shadow public abstract int getContainerSlot();
	@Shadow public abstract ItemStack getItem();

	@Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
	private void whitherSkull$blockPickup(Player player, CallbackInfoReturnable<Boolean> callback) {
		if ((Object) this instanceof FurnaceResultSlot
				&& BlastFurnaceConditions.isResultBlocked(container, getContainerSlot(), getItem()))
			callback.setReturnValue(false);
	}
}
