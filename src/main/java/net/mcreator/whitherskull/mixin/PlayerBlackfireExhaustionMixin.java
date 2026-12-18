package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.KiFire;
import net.mcreator.whitherskull.KiFireConfig;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public abstract class PlayerBlackfireExhaustionMixin {
	@ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
	private float blackCandle$scaleBlackfireExhaustion(float vanillaExhaustion) {
		Player player = (Player) (Object) this;
		if (!KiFire.isVisible(player) || vanillaExhaustion <= 0.0F
				|| player.getFoodData().getFoodLevel() < 3)
			return vanillaExhaustion;

		double bonus = KiFireConfig.get().sprintSpeedBonus();
		return (float) (vanillaExhaustion * (1.0 + bonus));
	}
}
