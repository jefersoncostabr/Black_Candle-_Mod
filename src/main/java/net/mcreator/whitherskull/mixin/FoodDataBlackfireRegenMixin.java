package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.KiFire;
import net.minecraft.world.food.FoodData;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FoodData.class)
public abstract class FoodDataBlackfireRegenMixin {
	@Redirect(method = "tick(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;heal(F)V"))
	private void blackCandle$doubleNaturalRegeneration(ServerPlayer player, float amount) {
		player.heal(amount);
		if (KiFire.shouldDoubleNaturalRegeneration(player))
			player.heal(amount);
	}
}
