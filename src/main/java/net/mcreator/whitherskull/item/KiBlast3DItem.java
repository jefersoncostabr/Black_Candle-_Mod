package net.mcreator.whitherskull.item;

import net.mcreator.whitherskull.BlackfireTwo;
import net.mcreator.whitherskull.BlackCandleModSounds;
import net.mcreator.whitherskull.KiBlast3DProjectile;
import net.mcreator.whitherskull.KiFire;
import net.minecraft.server.level.ServerLevel;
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
	private static final int BASE_SHOT_INTERVAL_TICKS = 4;
	private static final int TRANSFORMED_SHOT_INTERVAL_TICKS = 3;
	private static final float PROJECTILE_SPEED = 0.8F;
	private static final float MAX_PROJECTILE_SPEED = 1.2F;
	private static final float PROJECTILE_INACCURACY = 0.0F;

	public KiBlast3DItem(Item.Properties properties) {
		super(properties.stacksTo(64));
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		if (level instanceof ServerLevel serverLevel)
			fireProjectile(serverLevel, player, player.getItemInHand(hand), getVariant(player));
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

		KiBlast3DProjectile.Variant variant = getVariant(player);
		int elapsedTicks = getUseDuration(stack, entity) - remainingUseDuration;
		if (elapsedTicks <= 0 || elapsedTicks % getShotInterval(variant) != 0)
			return;

		fireProjectile(serverLevel, player, stack, variant);
	}

	protected void fireProjectile(ServerLevel level, Player player, ItemStack stack,
			KiBlast3DProjectile.Variant variant) {
		if (stack.isEmpty())
			return;

		KiBlast3DProjectile projectile = new KiBlast3DProjectile(level, player, stack.copyWithCount(1),
				variant);
		var launchDirection = player.getViewVector(1.0F);
		double playerSpeed = player.getKnownMovement().horizontalDistance();
		float projectileSpeed = (float) Math.min(PROJECTILE_SPEED + playerSpeed, MAX_PROJECTILE_SPEED);
		projectile.shoot(launchDirection.x, launchDirection.y, launchDirection.z,
				projectileSpeed, PROJECTILE_INACCURACY);
		if (!level.addFreshEntity(projectile))
			return;

		if (!player.getAbilities().instabuild)
			stack.shrink(1);
		player.awardStat(Stats.ITEM_USED.get(this));
		level.playSound(null, player, BlackCandleModSounds.KI_BLAST_2, SoundSource.PLAYERS, 1.0F, 1.0F);
	}

	protected int getShotInterval(KiBlast3DProjectile.Variant variant) {
		return variant == KiBlast3DProjectile.Variant.UNTRANSFORMED
				? BASE_SHOT_INTERVAL_TICKS
				: TRANSFORMED_SHOT_INTERVAL_TICKS;
	}

	protected KiBlast3DProjectile.Variant getVariant(Player player) {
		if (BlackfireTwo.isActive(player))
			return KiBlast3DProjectile.Variant.BLACKFIRE_TWO;
		if (KiFire.isVisible(player))
			return KiBlast3DProjectile.Variant.BLACKFIRE;
		return KiBlast3DProjectile.Variant.UNTRANSFORMED;
	}
}
