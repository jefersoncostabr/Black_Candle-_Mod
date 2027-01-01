package net.mcreator.whitherskull.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mcreator.whitherskull.KiFire;
import net.mcreator.whitherskull.client.BlackfireOutlineVisuals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonBlackfireOutlineMixin {
	@Inject(method = "renderPlayerHand", at = @At("TAIL"))
	private void blackCandle$outlineFirstPersonHand(PoseStack pose, SubmitNodeCollector collector,
			int light, HumanoidArm arm, PlayerRenderState playerState, CallbackInfo callback) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || !KiFire.isBlackfireAuraActive(minecraft.player))
			return;

		AvatarRenderState avatarState = playerState.avatarRenderState;
		int outlineColor = BlackfireOutlineVisuals.getFirstPersonPulseColor(minecraft.player);
		if (avatarState == null || avatarState.skin == null || outlineColor == 0)
			return;

		AvatarRenderer<?> renderer = minecraft.getEntityRenderDispatcher().getRenderer(avatarState);
		PlayerModel model = (PlayerModel) renderer.getModel();
		boolean rightArm = arm == HumanoidArm.RIGHT;
		ModelPart armPart = rightArm ? model.rightArm : model.leftArm;
		ModelPart sleevePart = rightArm ? model.rightSleeve : model.leftSleeve;
		var outlineType = RenderTypes.outline(avatarState.skin.body().texturePath());
		collector.submitModelPart(armPart, pose, outlineType, light, OverlayTexture.NO_OVERLAY,
				null, outlineColor, 0);
		if (rightArm ? avatarState.showRightSleeve : avatarState.showLeftSleeve)
			collector.submitModelPart(sleevePart, pose, outlineType, light, OverlayTexture.NO_OVERLAY,
					null, outlineColor, 0);
	}
}
