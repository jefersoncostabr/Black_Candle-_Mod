package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.KiFire;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorKiFireMixin {
	@Redirect(method = "extractPlayerState", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/player/LocalPlayer;isOnFire()Z"))
	private boolean blackCandle$showKiFireOverlay(LocalPlayer player) {
		return player.isOnFire() || KiFire.isVisible(player);
	}
}
