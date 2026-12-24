package net.mcreator.whitherskull.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.mcreator.whitherskull.client.BlackfireSprites;
import net.mcreator.whitherskull.client.BlackfireVisuals;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FlameFeatureRenderer.class)
public abstract class BlackfireFlameRendererMixin {
	@WrapOperation(method = "buildGroup", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/feature/FlameFeatureRenderer;prepare(Lnet/minecraft/client/renderer/feature/FlameFeatureRenderer$Submit;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"))
	private void blackCandle$renderBlackfire(FlameFeatureRenderer renderer, FlameFeatureRenderer.Submit submit,
			VertexConsumer buffer, TextureAtlasSprite fire0, TextureAtlasSprite fire1, Operation<Void> original,
			FeatureFrameContext context, List<FlameFeatureRenderer.Submit> submits) {
		Float scale = submit.entityRenderState().getRenderData(BlackfireVisuals.FLAME_SCALE);
		if (scale != null) {
			var state = submit.entityRenderState();
			// Match sideways growth to vertical growth; vanilla flames start at 1.4 times the entity width.
			float aspectRatio = state.boundingBoxWidth > 0.0F
					? state.boundingBoxHeight / (state.boundingBoxWidth * 1.4F) : 1.0F;
			float horizontalScale = BlackfireVisuals.NORMAL_FLAME_SCALE
					+ (scale - BlackfireVisuals.NORMAL_FLAME_SCALE) * Math.max(1.0F, aspectRatio);
			submit.pose().scale(horizontalScale, scale, horizontalScale);
			fire0 = context.atlasManager().get(BlackfireSprites.FIRE_0);
			fire1 = context.atlasManager().get(BlackfireSprites.FIRE_1);
		}
		original.call(renderer, submit, buffer, fire0, fire1);
	}
}
