package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.BlastFurnaceConditions;
import net.mcreator.whitherskull.BlackCandleAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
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

	@Inject(method = "onTake", at = @At("TAIL"))
	private void whitherSkull$awardFurnaceAdvancement(Player player, ItemStack carried, CallbackInfo callback) {
		if ((Object) this instanceof FurnaceResultSlot
				&& player instanceof ServerPlayer serverPlayer
				&& !carried.isEmpty()
				&& container instanceof AbstractFurnaceBlockEntity furnace
				&& furnace.getLevel() != null
				&& BlastFurnaceConditions.advancementConditionSatisfied(furnace.getLevel(), furnace.getBlockPos()))
			BlackCandleAdvancements.awardEvilFurnace(serverPlayer);
	}
}
