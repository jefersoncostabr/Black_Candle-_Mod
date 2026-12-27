package net.mcreator.whitherskull.mixin;

import net.mcreator.whitherskull.client.BlackfireVisuals;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelBlackfireFlightMixin {
	@Unique
	private boolean blackCandle$wasTilted;

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
	private void blackCandle$tiltDuringHorizontalBlackfireFlight(AvatarRenderState state, CallbackInfo callback) {
		HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
		Float tilt = state.getRenderData(BlackfireVisuals.FLIGHT_BODY_TILT);
		if (tilt != null) {
			model.body.xRot = tilt;
			model.head.xRot = -tilt;
			model.leftArm.xRot = tilt;
			model.rightArm.xRot = tilt;
			model.leftLeg.xRot = tilt;
			model.rightLeg.xRot = tilt;

			float legPivotY = 12.0F * (float) Math.cos(tilt);
			float legPivotZ = 12.0F * (float) Math.sin(tilt);
			model.leftLeg.y = legPivotY;
			model.rightLeg.y = legPivotY;
			model.leftLeg.z = legPivotZ;
			model.rightLeg.z = legPivotZ;
			blackCandle$wasTilted = true;
		} else if (blackCandle$wasTilted) {
			model.leftLeg.y = 12.0F;
			model.rightLeg.y = 12.0F;
			model.leftLeg.z = 0.0F;
			model.rightLeg.z = 0.0F;
			blackCandle$wasTilted = false;
		}
	}
}
