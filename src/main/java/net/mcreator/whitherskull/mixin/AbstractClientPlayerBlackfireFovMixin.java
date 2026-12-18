package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.KiFire;
import net.mcreator.whitherskull.KiFireConfig;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerBlackfireFovMixin {
	@Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
	private void blackCandle$limitBlackfireFov(boolean firstPerson, float effectScale,
			CallbackInfoReturnable<Float> callback) {
		AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
		KiFireConfig.Settings settings = KiFireConfig.get();
		if (!KiFire.isVisible(player) || player.getFoodData().getFoodLevel() < 3
				|| settings.sprintSpeedBonus() <= 0.0 || effectScale <= 0.0F)
			return;

		float walkingSpeed = player.getAbilities().getWalkingSpeed();
		if (walkingSpeed <= 0.0F)
			return;

		float movementSpeed = (float) player.getAttributeValue(Attributes.MOVEMENT_SPEED);
		float speedFactorWithBlackfire = movementSpeed / walkingSpeed;
		float speedFactorWithoutBlackfire = speedFactorWithBlackfire / (1.0F + (float) settings.sprintSpeedBonus());
		float blackfireFovIncrease = (speedFactorWithBlackfire - speedFactorWithoutBlackfire) * 0.5F * effectScale;
		callback.setReturnValue(callback.getReturnValue() - blackfireFovIncrease);
	}
}
