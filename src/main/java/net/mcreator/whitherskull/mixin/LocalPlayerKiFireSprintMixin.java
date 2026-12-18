package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.KiFire;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerKiFireSprintMixin {
	@Inject(method = "shouldStopRunSprinting", at = @At("HEAD"), cancellable = true)
	private void blackCandle$allowKiFireSprintAtLowHunger(CallbackInfoReturnable<Boolean> callback) {
		LocalPlayer player = (LocalPlayer) (Object) this;
		if (KiFire.isVisible(player) && player.getFoodData().getFoodLevel() < 3)
			callback.setReturnValue(false);
	}
}
