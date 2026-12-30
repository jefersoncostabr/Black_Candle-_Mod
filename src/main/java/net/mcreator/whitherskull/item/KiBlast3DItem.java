package net.mcreator.whitherskull.item;

import net.mcreator.whitherskull.KiBlast3DProjectile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/**
 * Versao 3D do Ki Blast (esfera do Blockbench). Mesmo comportamento: stack ate 64,
 * consumido por disparo, segurar para atirar repetido.
 */
public class KiBlast3DItem extends Item {
	private static final int USE_DURATION_TICKS = 72000;
	private static final int SHOT_INTERVAL_TICKS = 4;
	private static final float PROJECTILE_SPEED = 0.8F;
	private static final float PROJECTILE_INACCURACY = 0.0F;

	public KiBlast3DItem(Item.Properties properties) {
		super(properties.stacksTo(64));
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		if (level instanceof ServerLevel serverLevel)
			fireProjectile(serverLevel, player, player.getItemInHand(hand));
		return InteractionResult.CONSUME;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return USE_DURATION_TICKS;
	}

	@Override
	public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
		if (!(entity instanceof Player player) || !(level instanceof ServerLevel serverLevel))
			return;

		int elapsedTicks = getUseDuration(stack, entity) - remainingUseDuration;
		if (elapsedTicks <= 0 || elapsedTicks % SHOT_INTERVAL_TICKS != 0)
			return;

		fireProjectile(serverLevel, player, stack);
	}

	private void fireProjectile(ServerLevel level, Player player, ItemStack stack) {
		if (stack.isEmpty())
			return;

		KiBlast3DProjectile projectile = new KiBlast3DProjectile(level, player, stack.copyWithCount(1));
		projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
				PROJECTILE_SPEED, PROJECTILE_INACCURACY);
		if (!level.addFreshEntity(projectile))
			return;

		if (!player.getAbilities().instabuild)
			stack.shrink(1);
		player.awardStat(Stats.ITEM_USED.get(this));
		level.playSound(null, player, SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F);
	}
}
