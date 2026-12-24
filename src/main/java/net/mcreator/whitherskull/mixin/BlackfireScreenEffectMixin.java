package net.mcreator.whitherskull.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.mcreator.whitherskull.KiFire;
import net.mcreator.whitherskull.client.BlackfireSprites;
import net.mcreator.whitherskull.client.BlackfireVisuals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ScreenEffectRenderer.class)
public abstract class BlackfireScreenEffectMixin {
	@Shadow @Final private SpriteGetter sprites;

	@WrapOperation(method = "submit", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;submitFire(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"))
	private void blackCandle$submitFire(PoseStack pose, SubmitNodeCollector collector, TextureAtlasSprite sprite,
			Operation<Void> original) {
		var player = Minecraft.getInstance().player;
		if (player == null || !KiFire.isVisible(player)) {
			original.call(pose, collector, sprite);
			return;
		}
		pose.pushPose();
		pose.translate(0.0F, -0.15F, 0.0F);
		float scale = 1.0F + 0.75F * BlackfireVisuals.flameBurstProgress(player);
		pose.scale(scale, scale, 1.0F);
		original.call(pose, collector, sprites.get(BlackfireSprites.FIRE_1));
		pose.popPose();
	}

	@WrapOperation(method = "buildFireQuad", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;buildSpriteQuad(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;FFFFFI)V"))
	private static void blackCandle$fadeFire(VertexConsumer buffer, Matrix4f pose, TextureAtlasSprite sprite,
			float x0, float y0, float x1, float y1, float z, int color, Operation<Void> original) {
		int tint = sprite.contents().name().equals(BlackfireSprites.FIRE_1.texture()) ? 0x80FFFFFF : color;
		original.call(buffer, pose, sprite, x0, y0, x1, y1, z, tint);
	}
}
