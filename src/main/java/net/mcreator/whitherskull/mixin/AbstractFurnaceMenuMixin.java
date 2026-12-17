package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.BlastFurnaceConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceMenu.class)
public abstract class AbstractFurnaceMenuMixin extends AbstractContainerMenu {
	protected AbstractFurnaceMenuMixin(MenuType<?> type, int id) {
		super(type, id);
	}

	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void whitherSkull$blockQuickMove(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> callback) {
		if (slotIndex == 2) {
			Slot slot = slots.get(slotIndex);
			if (BlastFurnaceConditions.isResultBlocked(slot.container, slot.getContainerSlot(), slot.getItem()))
				callback.setReturnValue(ItemStack.EMPTY);
		}
	}
}
