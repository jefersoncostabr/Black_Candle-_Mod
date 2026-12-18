package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.KiFire;
import net.mcreator.whitherskull.KiFireConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityBlackfireJumpMixin {
	private static final double GRAVITY_PER_TICK = 0.08;

	@Inject(method = "jumpFromGround", at = @At("TAIL"))
	private void blackCandle$increaseBlackfireJumpHeight(CallbackInfo callback) {
		LivingEntity entity = (LivingEntity) (Object) this;
		if (!(entity instanceof Player player) || !KiFire.isVisible(player))
			return;

		double bonusBlocks = KiFireConfig.get().jumpHeightBonusBlocks();
		Vec3 movement = player.getDeltaMovement();
		if (bonusBlocks > 0.0 && movement.y > 0.0) {
			double increasedVerticalSpeed = Math.sqrt(movement.y * movement.y + 2.0 * GRAVITY_PER_TICK * bonusBlocks);
			player.setDeltaMovement(movement.x, increasedVerticalSpeed, movement.z);
		}
	}
}
