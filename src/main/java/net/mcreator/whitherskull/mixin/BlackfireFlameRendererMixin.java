package net.mcreator.whitherskull.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.mcreator.whitherskull.client.BlackfireSprites;
import net.mcreator.whitherskull.client.BlackfireVisuals;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FlameFeatureRenderer.class)
public abstract class BlackfireFlameRendererMixin {
	private static final ThreadLocal<Boolean> BLACKFIRE_RENDERING = ThreadLocal.withInitial(() -> false);

	@WrapOperation(method = "buildGroup", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;entityCutoutCull(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"))
	private RenderType blackCandle$useTranslucentRenderTypeForBlackfire(Identifier texture,
			Operation<RenderType> original, FeatureFrameContext context,
			List<FlameFeatureRenderer.Submit> submits) {
		boolean hasBlackfire = submits.stream().anyMatch(submit ->
				submit.entityRenderState().getRenderData(BlackfireVisuals.FLAME_SCALE) != null);
		return hasBlackfire ? RenderTypes.entityTranslucent(texture) : original.call(texture);
	}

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
			Float flameRotation = state.getRenderData(BlackfireVisuals.FLAME_ROTATION_X);
			Float flameYaw = state.getRenderData(BlackfireVisuals.FLAME_ROTATION_Y);
			if (flameRotation != null || flameYaw != null) {
				Quaternionf rotation = flameYaw == null
						? new Quaternionf(submit.rotation())
						: new Quaternionf().rotationY(flameYaw).mul(submit.rotation());
				if (flameRotation != null)
					rotation.rotateX(flameRotation);

				if (flameRotation != null) {
				// The inverted flame should start at the player's head and extend down the body.
				submit.pose().translate(0.0F, state.boundingBoxHeight / scale, 0.0F);
				}
				submit = new FlameFeatureRenderer.Submit(submit.pose(), state, rotation);
			}
			fire0 = context.atlasManager().get(BlackfireSprites.FIRE_0);
			fire1 = context.atlasManager().get(BlackfireSprites.FIRE_1);
		}
		boolean previous = BLACKFIRE_RENDERING.get();
		if (scale != null)
			BLACKFIRE_RENDERING.set(true);
		try {
			original.call(renderer, submit, buffer, fire0, fire1);
		} finally {
			BLACKFIRE_RENDERING.set(previous);
		}
	}

	@ModifyArg(method = "fireVertex", at = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(I)Lcom/mojang/blaze3d/vertex/VertexConsumer;"), index = 0)
	private static int blackCandle$matchFirstPersonAlpha(int color) {
		return BLACKFIRE_RENDERING.get() ? (color & 0x00FFFFFF) | 0x80000000 : color;
	}
}
