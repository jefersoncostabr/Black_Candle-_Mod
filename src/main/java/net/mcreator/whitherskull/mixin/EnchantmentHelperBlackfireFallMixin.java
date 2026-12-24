package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.KiFire;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperBlackfireFallMixin {
	@Inject(method = "getDamageProtection", at = @At("RETURN"), cancellable = true)
	private static void blackCandle$addProtectionLevels(ServerLevel serverLevel, LivingEntity victim,
			DamageSource source, CallbackInfoReturnable<Float> callback) {
		if (!(victim instanceof Player player) || !KiFire.isVisible(player))
			return;
		if (source.is(DamageTypes.FALL))
			callback.setReturnValue(callback.getReturnValue() + 3.0F);
		if (source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
			callback.setReturnValue(callback.getReturnValue() + 2.0F);
	}
}
