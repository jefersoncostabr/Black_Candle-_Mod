package net.mcreator.whitherskull.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.mcreator.whitherskull.client.BlackfireAnimationSpeed;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SpriteContents.AnimationState.class)
public abstract class BlackfireAnimationStateMixin implements BlackfireAnimationSpeed {
	@Unique private int blackCandle$frameTime;

	@Override
	public void blackCandle$setFrameTime(int frameTime) {
		blackCandle$frameTime = frameTime;
	}

	@ModifyExpressionValue(method = {"tick", "drawToAtlas"}, at = @At(value = "FIELD",
			target = "Lnet/minecraft/client/renderer/texture/SpriteContents$FrameInfo;time:I", opcode = Opcodes.GETFIELD))
	private int blackCandle$fireFrameTime(int original) {
		return blackCandle$frameTime == 0 ? original : blackCandle$frameTime;
	}
}
