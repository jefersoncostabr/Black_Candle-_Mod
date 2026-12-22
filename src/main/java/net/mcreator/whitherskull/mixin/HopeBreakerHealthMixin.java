package net.mcreator.whitherskull.mixin;

import java.util.List;
import java.util.Map;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.item.HopeBreakerItem;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class HopeBreakerHealthMixin {
	@Shadow @Final private static EntityDataAccessor<Float> DATA_HEALTH_ID;

	@Unique
	private static final Identifier BLACK_CANDLE$HOPE_BREAKER_HEALTH =
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "hope_breaker_1");
	@Unique
	private boolean blackCandle$hopeBreakerRemoved;
	@Unique
	private float blackCandle$previousMaxHealth;

	@Inject(method = "collectEquipmentChanges", at = @At("HEAD"))
	private void blackCandle$rememberHopeBreaker(Map<EquipmentSlot, ItemStack> previous,
			CallbackInfoReturnable<Map<EquipmentSlot, ItemStack>> callback) {
		LivingEntity entity = (LivingEntity) (Object) this;
		blackCandle$hopeBreakerRemoved = false;
		if (!(entity instanceof ServerPlayer))
			return;

		AttributeInstance health = entity.getAttribute(Attributes.MAX_HEALTH);
		if (health == null || health.getModifier(BLACK_CANDLE$HOPE_BREAKER_HEALTH) == null)
			return;
		if (blackCandle$changedHopeBreaker(previous, entity, EquipmentSlot.MAINHAND)
				|| blackCandle$changedHopeBreaker(previous, entity, EquipmentSlot.OFFHAND)) {
			blackCandle$hopeBreakerRemoved = true;
			blackCandle$previousMaxHealth = entity.getMaxHealth();
		}
	}

	@Unique
	private static boolean blackCandle$changedHopeBreaker(Map<EquipmentSlot, ItemStack> previous,
			LivingEntity entity, EquipmentSlot slot) {
		ItemStack oldStack = previous.get(slot);
		return oldStack != null && oldStack.getItem() instanceof HopeBreakerItem
				&& !ItemStack.matches(oldStack, entity.getItemBySlot(slot));
	}

	@Inject(method = "collectEquipmentChanges", at = @At("RETURN"))
	private void blackCandle$syncClampedHealth(Map<EquipmentSlot, ItemStack> previous,
			CallbackInfoReturnable<Map<EquipmentSlot, ItemStack>> callback) {
		LivingEntity entity = (LivingEntity) (Object) this;
		if (!blackCandle$hopeBreakerRemoved || !(entity instanceof ServerPlayer player))
			return;
		AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
		float maximum = player.getMaxHealth();
		if (health == null || health.getModifier(BLACK_CANDLE$HOPE_BREAKER_HEALTH) != null
				|| maximum >= blackCandle$previousMaxHealth || player.getHealth() <= maximum
				|| player.getHealth() != ((ServerPlayerHealthAccessor) player).blackCandle$getLastSentHealth())
			return;

		// Update the client without treating the maximum-health clamp as damage.
		player.setHealth(maximum);
		player.connection.send(new ClientboundSetEntityDataPacket(player.getId(),
				List.of(SynchedEntityData.DataValue.create(DATA_HEALTH_ID, maximum))));
	}
}
