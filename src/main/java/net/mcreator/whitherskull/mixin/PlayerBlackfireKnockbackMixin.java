package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.BlackfireBossConfig;
import net.mcreator.whitherskull.BlackfireBosses;
import net.mcreator.whitherskull.KiFire;
import net.mcreator.whitherskull.KiFireConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class PlayerBlackfireKnockbackMixin {
	@Inject(method = "getKnockback", at = @At("RETURN"), cancellable = true)
	private void blackCandle$addKnockbackLevel(Entity target, DamageSource source,
			CallbackInfoReturnable<Float> callback) {
		LivingEntity entity = (LivingEntity) (Object) this;
		if (entity instanceof Player attacker && KiFire.isVisible(attacker)) {
			KiFireConfig.Settings settings = KiFireConfig.get();
			callback.setReturnValue(callback.getReturnValue() + settings.knockbackBonusLevels());
		} else if (BlackfireBosses.isBlackfireBoss(entity)) {
			callback.setReturnValue(
					callback.getReturnValue() + BlackfireBossConfig.get().knockbackBonusLevels());
		}
	}
}
