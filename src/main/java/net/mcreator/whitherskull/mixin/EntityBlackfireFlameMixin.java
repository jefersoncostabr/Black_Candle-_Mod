package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.KiFire;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityBlackfireFlameMixin {
	@Inject(method = "isOnFire", at = @At("RETURN"), cancellable = true)
	private void blackCandle$displayBlackfireFlames(CallbackInfoReturnable<Boolean> callback) {
		Entity entity = (Entity) (Object) this;
		if (!callback.getReturnValue() && entity instanceof Player player && KiFire.isVisible(player))
			callback.setReturnValue(true);
	}
}
