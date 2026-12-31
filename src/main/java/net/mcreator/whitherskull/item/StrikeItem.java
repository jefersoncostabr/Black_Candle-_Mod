package net.mcreator.whitherskull.item;

import net.mcreator.whitherskull.BlackCandleModSounds;
import net.mcreator.whitherskull.KiBlast3DProjectile;
import net.mcreator.whitherskull.StrikeProjectile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class StrikeItem extends KiBlast3DItem {
	private static final int SHOT_INTERVAL_TICKS = 30;
	private static final float PROJECTILE_SPEED = 0.35F;
	private static final float MAX_PROJECTILE_SPEED = 0.7F;

	public StrikeItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	protected int getShotInterval(KiBlast3DProjectile.Variant variant) {
		return SHOT_INTERVAL_TICKS;
	}

	@Override
	protected void fireProjectile(ServerLevel level, Player player, ItemStack stack,
			KiBlast3DProjectile.Variant variant) {
		if (stack.isEmpty())
			return;

		StrikeProjectile projectile = new StrikeProjectile(level, player, stack.copyWithCount(1), variant);
		var launchDirection = player.getViewVector(1.0F);
		double playerSpeed = player.getKnownMovement().horizontalDistance();
		float projectileSpeed = (float) Math.min(PROJECTILE_SPEED + playerSpeed, MAX_PROJECTILE_SPEED);
		projectile.shoot(launchDirection.x, launchDirection.y, launchDirection.z, projectileSpeed, 0.0F);
		if (!level.addFreshEntity(projectile))
			return;

		if (!player.getAbilities().instabuild)
			stack.shrink(1);
		player.awardStat(Stats.ITEM_USED.get(this));
		level.playSound(null, player, BlackCandleModSounds.KI_BLAST_5, SoundSource.PLAYERS, 1.0F, 1.0F);
	}
}
