package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.KiFire;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityKiFireMixin {
	@Inject(method = "displayFireAnimation", at = @At("HEAD"), cancellable = true)
	private void blackCandle$showKiFire(CallbackInfoReturnable<Boolean> callback) {
		if ((Object) this instanceof Player player && KiFire.isVisible(player))
			callback.setReturnValue(true);
	}
}
