package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.KiFire;
import net.mcreator.whitherskull.KiFireConfig;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public abstract class PlayerBlackfireExhaustionMixin {
	private static final double AURA_EXHAUSTION_MULTIPLIER = 1.15;

	@ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
	private float blackCandle$scaleBlackfireExhaustion(float vanillaExhaustion) {
		Player player = (Player) (Object) this;
		if (vanillaExhaustion <= 0.0F || player.getFoodData().getFoodLevel() < 3)
			return vanillaExhaustion;

		double multiplier = 1.0;
		if (KiFire.isVisible(player))
			multiplier *= 1.0 + KiFireConfig.get().sprintSpeedBonus();
		if (KiFire.isBlackfireAuraActive(player))
			multiplier *= AURA_EXHAUSTION_MULTIPLIER;
		return (float) (vanillaExhaustion * multiplier);
	}
}
