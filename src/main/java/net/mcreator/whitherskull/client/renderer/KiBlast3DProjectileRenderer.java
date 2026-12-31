package net.mcreator.whitherskull.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.KiBlast3DProjectile;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/**
 * Renderiza a esfera 3D do Blockbench (malha em KiBlast3DModel) no projetil,
 * com um brilho translucido maior em volta, como o glow da forma antiga.
 */
public class KiBlast3DProjectileRenderer extends EntityRenderer<KiBlast3DProjectile, KiBlast3DProjectileRenderer.State> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "textures/item/ki_blast_3d.png");
	private static final float GLOW_SCALE = 1.35F;
	private static final int GLOW_COLOR = 0x33FFB040;
	private static final int PROJECTILE_COLOR = 0xCCFFFFFF;
	private static final float SPIN_DEGREES_PER_TICK = 6.0F;
	private final Identifier texture;
	private final float projectileScale;
	private final int glowColor;

	public static class State extends EntityRenderState {
	}

	public KiBlast3DProjectileRenderer(EntityRendererProvider.Context context) {
		this(context, TEXTURE, 1.0F, GLOW_COLOR);
	}

	public KiBlast3DProjectileRenderer(EntityRendererProvider.Context context, Identifier texture,
			float projectileScale, int glowColor) {
		super(context);
		this.texture = texture;
		this.projectileScale = projectileScale;
		this.glowColor = glowColor;
		shadowRadius = 0.0F;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.YP, state.ageInTicks * SPIN_DEGREES_PER_TICK);
		submitSphere(poseStack, collector, projectileScale * GLOW_SCALE, glowColor, state.lightCoords);
		submitSphere(poseStack, collector, projectileScale, PROJECTILE_COLOR, state.lightCoords);
		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}

	private void submitSphere(PoseStack poseStack, SubmitNodeCollector collector, float scale,
			int color, int light) {
		poseStack.pushPose();
		poseStack.scale(scale, scale, scale);
		collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucentEmissive(texture),
				(pose, consumer) -> {
					float[] v = KiBlast3DModel.VERTICES;
					for (int i = 0; i < v.length; i += 8) {
						consumer.addVertex(pose, v[i], v[i + 1], v[i + 2])
								.setColor(color)
								.setUv(v[i + 3], v[i + 4])
								.setOverlay(OverlayTexture.NO_OVERLAY)
								.setLight(light)
								.setNormal(pose, v[i + 5], v[i + 6], v[i + 7]);
					}
				});
		poseStack.popPose();
	}
}
