package net.mcreator.whitherskull.client.renderer;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.mcreator.whitherskull.block.entity.BancadaCanddleBlockEntity;
import net.mcreator.whitherskull.client.XoqueEffect;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/**
 * Teste do efeito de choque na BancadaCanddle, no mundo:
 * o choque fica na frente do bloco em relação à visão (entre o
 * bloco e a câmera, virado para a câmera), sobe e some.
 * Configuração em XoqueEffect.
 */
public class BancadaCanddleXoqueRenderer implements BlockEntityRenderer<BancadaCanddleBlockEntity, BancadaCanddleXoqueRenderer.State> {

	public static class State extends BlockEntityRenderState {
		boolean visible;
		float offsetX;
		float offsetZ;
		float yawDegrees;
		float progress;
		int frame;
	}

	/** Início do ciclo de cada bancada (para o modo sem looping). */
	private final Map<BlockPos, Long> cycleStarts = new HashMap<>();

	public BancadaCanddleXoqueRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(BancadaCanddleBlockEntity blockEntity, State state, float partialTick, Vec3 cameraPos,
			@Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumblingOverlay);
		state.visible = false;

		boolean burning = blockEntity.getPersistentData().getDoubleOr("burnTime", 0) > 0;
		if (XoqueEffect.SOMENTE_QUANDO_FUNCIONANDO && !burning) {
			cycleStarts.remove(blockEntity.getBlockPos());
			return;
		}

		long now = System.currentTimeMillis();
		long start = cycleStarts.computeIfAbsent(blockEntity.getBlockPos(), pos -> now);
		long elapsed = now - start;
		long cycleMs = XoqueEffect.ATRASO_APARECER_MS + XoqueEffect.DURACAO_MS + XoqueEffect.PAUSA_MS;
		long timeInCycle = XoqueEffect.LOOP ? elapsed % cycleMs : elapsed;

		// Sumido: pausa do looping, ou já acabou (sem looping).
		if (timeInCycle < XoqueEffect.ATRASO_APARECER_MS)
			return;
		long animationTime = timeInCycle - XoqueEffect.ATRASO_APARECER_MS;
		if (animationTime >= XoqueEffect.DURACAO_MS)
			return;

		// Direção do centro do bloco para a câmera (só horizontal):
		// o choque fica desse lado, ou seja, na frente para quem olha.
		BlockPos pos = blockEntity.getBlockPos();
		double dx = cameraPos.x - (pos.getX() + 0.5D);
		double dz = cameraPos.z - (pos.getZ() + 0.5D);
		double length = Math.sqrt(dx * dx + dz * dz);
		if (length < 0.001D)
			return;
		dx /= length;
		dz /= length;

		state.visible = true;
		state.offsetX = (float) (dx * XoqueEffect.DISTANCIA_DA_FRENTE);
		state.offsetZ = (float) (dz * XoqueEffect.DISTANCIA_DA_FRENTE);
		state.yawDegrees = (float) Math.toDegrees(Math.atan2(dx, dz));
		state.progress = animationTime / (float) XoqueEffect.DURACAO_MS;
		state.frame = (int) ((animationTime / XoqueEffect.TROCA_SPRITE_MS) % 2L);
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
		if (!state.visible)
			return;

		// Aparece e some suavemente nas pontas do ciclo.
		float fade = Math.min(state.progress / 0.15F, (1.0F - state.progress) / 0.25F);
		int alpha = Math.max(0, Math.min(255, Math.round(255.0F * Math.min(1.0F, fade))));
		int color = (alpha << 24) | 0xFFFFFF;

		// Cada frame é metade do arquivo (32 de 64); o raio ocupa só o meio
		// vertical do frame (y 12-20 de 32), então recorta essa faixa.
		float u0 = state.frame * 0.5F;
		float u1 = u0 + 0.5F;
		float v0 = 12.0F / 32.0F;
		float v1 = 20.0F / 32.0F;
		float halfWidth = XoqueEffect.LARGURA / 2.0F;
		float halfHeight = XoqueEffect.ALTURA / 2.0F;
		int light = state.lightCoords;

		poseStack.pushPose();
		poseStack.translate(0.5D + state.offsetX,
				XoqueEffect.ALTURA_INICIAL + state.progress * XoqueEffect.SUBIDA,
				0.5D + state.offsetZ);
		poseStack.rotateDegrees(Axis.YP, state.yawDegrees);
		collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucentEmissive(XoqueEffect.TEXTURA),
				(pose, consumer) -> {
					consumer.addVertex(pose, -halfWidth, -halfHeight, 0.0F).setColor(color).setUv(u0, v1)
							.setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
					consumer.addVertex(pose, halfWidth, -halfHeight, 0.0F).setColor(color).setUv(u1, v1)
							.setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
					consumer.addVertex(pose, halfWidth, halfHeight, 0.0F).setColor(color).setUv(u1, v0)
							.setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
					consumer.addVertex(pose, -halfWidth, halfHeight, 0.0F).setColor(color).setUv(u0, v0)
							.setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
				});
		poseStack.popPose();
	}
}
