package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.client.BlackfireVisuals;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ScreenEffectRenderer.class)
public abstract class BlackfireScreenEffectRendererMixin {
	@Redirect(method = "submit", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/resources/model/sprite/SpriteGetter;get(Lnet/minecraft/client/resources/model/sprite/SpriteId;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"))
	private TextureAtlasSprite blackCandle$screenFlames(SpriteGetter sprites, SpriteId sprite, float partialTicks,
			SubmitNodeCollector collector, PlayerRenderState playerState, CameraRenderState cameraState, boolean hideGui) {
		if (playerState.avatarRenderState != null
				&& Boolean.TRUE.equals(playerState.avatarRenderState.getRenderData(BlackfireVisuals.ACTIVE)))
			return sprites.get(BlackfireVisuals.FIRE_1);
		return sprites.get(sprite);
	}
}
