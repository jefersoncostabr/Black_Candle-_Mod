package net.mcreator.whitherskull.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mcreator.whitherskull.KiFireConfig;
import net.mcreator.whitherskull.client.BlackfireVisuals;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ScreenEffectRenderer.class)
public abstract class BlackfireScreenEffectRendererMixin {
	@Invoker("submitFire")
	private static void blackCandle$submitFire(PoseStack pose, SubmitNodeCollector collector, TextureAtlasSprite sprite) {
		throw new AssertionError();
	}

	@Redirect(method = "submit", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/resources/model/sprite/SpriteGetter;get(Lnet/minecraft/client/resources/model/sprite/SpriteId;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"))
	private TextureAtlasSprite blackCandle$screenFlames(SpriteGetter sprites, SpriteId sprite, float partialTicks,
			SubmitNodeCollector collector, PlayerRenderState playerState, CameraRenderState cameraState, boolean hideGui) {
		if (playerState.avatarRenderState != null
				&& Boolean.TRUE.equals(playerState.avatarRenderState.getRenderData(BlackfireVisuals.ACTIVE)))
			return sprites.get(BlackfireVisuals.FIRE_1);
		return sprites.get(sprite);
	}

	@Redirect(method = "submit", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;submitFire(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"))
	private void blackCandle$scaleScreenFlames(PoseStack pose, SubmitNodeCollector collector, TextureAtlasSprite sprite,
			float partialTicks, SubmitNodeCollector submitCollector, PlayerRenderState playerState, CameraRenderState cameraState, boolean hideGui) {
		if (playerState.avatarRenderState != null
				&& Boolean.TRUE.equals(playerState.avatarRenderState.getRenderData(BlackfireVisuals.ACTIVE))) {
			float scale = (float) KiFireConfig.get().fireFirstPersonScale();
			pose.pushPose();
			try {
				pose.translate(0.0F, 0.8F * (scale - 1.0F), 0.0F);
				pose.scale(scale, scale, 1.0F);
				blackCandle$submitFire(pose, collector, sprite);
			} finally {
				pose.popPose();
			}
		} else {
			blackCandle$submitFire(pose, collector, sprite);
		}
	}
}
