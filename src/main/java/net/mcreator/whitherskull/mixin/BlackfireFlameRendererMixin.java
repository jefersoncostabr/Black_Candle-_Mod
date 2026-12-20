package net.mcreator.whitherskull.mixin;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.whitherskull.KiFireConfig;
import net.mcreator.whitherskull.client.BlackfireVisuals;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FlameFeatureRenderer.class)
public abstract class BlackfireFlameRendererMixin extends RenderTypeFeatureRenderer<FlameFeatureRenderer.Submit> {
	@Invoker("prepare")
	protected abstract void blackCandle$prepare(FlameFeatureRenderer.Submit submit, VertexConsumer buffer,
			TextureAtlasSprite fire0, TextureAtlasSprite fire1);

	@Redirect(method = "buildGroup", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/feature/FlameFeatureRenderer;prepare(Lnet/minecraft/client/renderer/feature/FlameFeatureRenderer$Submit;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"))
	private void blackCandle$renderBlackfire(FlameFeatureRenderer renderer, FlameFeatureRenderer.Submit submit,
			VertexConsumer buffer, TextureAtlasSprite fire0, TextureAtlasSprite fire1,
			FeatureFrameContext context, List<FlameFeatureRenderer.Submit> submits) {
		if (Boolean.TRUE.equals(submit.entityRenderState().getRenderData(BlackfireVisuals.ACTIVE))) {
			buffer = getVertexBuilder(RenderTypes.entityCutoutCull(BlackfireVisuals.ATLAS_TEXTURE));
			fire0 = context.atlasManager().get(BlackfireVisuals.FIRE_0);
			fire1 = context.atlasManager().get(BlackfireVisuals.FIRE_1);
			PoseStack.Pose pose = submit.pose().copy();
			float scale = (float) KiFireConfig.get().fireVisualScale();
			pose.scale(scale * scale, scale, scale * scale);
			submit = new FlameFeatureRenderer.Submit(pose, submit.entityRenderState(), submit.rotation());
		} else {
			buffer = getVertexBuilder(RenderTypes.entityCutoutCull(TextureAtlas.LOCATION_BLOCKS));
		}
		blackCandle$prepare(submit, buffer, fire0, fire1);
	}
}
