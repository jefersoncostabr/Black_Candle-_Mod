package net.mcreator.whitherskull.mixin;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.mcreator.whitherskull.client.BlackfireAnimationSpeed;
import net.mcreator.whitherskull.client.BlackfireVisuals;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpriteContents.class)
public abstract class BlackfireSpriteContentsMixin {
	@Shadow public abstract Identifier name();

	@Inject(method = "createAnimationState", at = @At("RETURN"))
	private void blackCandle$setFrameTime(GpuBufferSlice uboSlice, int spriteUboSize,
			CallbackInfoReturnable<SpriteContents.AnimationState> callback) {
		SpriteContents.AnimationState state = callback.getReturnValue();
		if (state != null)
			((BlackfireAnimationSpeed) state).blackCandle$setFrameTime(BlackfireVisuals.frameTime(name()));
	}
}
