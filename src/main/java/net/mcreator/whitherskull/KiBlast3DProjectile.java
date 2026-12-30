package net.mcreator.whitherskull;

import net.mcreator.whitherskull.init.BlackCandleModItems;
import net.mcreator.whitherskull.init.KiBlast3DEntityTypes;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Projetil da versao 3D do Ki Blast.
 * Mesmo dano fixo de 12 pontos (arco Power III totalmente carregado, sem critico).
 */
public class KiBlast3DProjectile extends ThrowableItemProjectile {
	private static final float DAMAGE = 12.0F;

	public KiBlast3DProjectile(EntityType<? extends KiBlast3DProjectile> entityType, Level level) {
		super(entityType, level);
		setNoGravity(true);
	}

	public KiBlast3DProjectile(Level level, LivingEntity owner, ItemStack itemStack) {
		super(KiBlast3DEntityTypes.KI_BLAST_3D.get(), owner, level, itemStack);
		setNoGravity(true);
	}

	@Override
	protected Item getDefaultItem() {
		return BlackCandleModItems.KI_BLAST_3D.get();
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (!level().isClientSide())
			result.getEntity().hurt(level().damageSources().thrown(this, getOwner()), DAMAGE);
	}

	@Override
	protected void onHit(HitResult result) {
		Vec3 impact = result.getLocation().subtract(getDeltaMovement().normalize().scale(0.1));
		BlockParticleOption blockParticles = null;
		if (result instanceof BlockHitResult blockHit && !blockHit.isWorldBorderHit()) {
			BlockState state = level().getBlockState(blockHit.getBlockPos());
			if (!state.isAir())
				blockParticles = new BlockParticleOption(ParticleTypes.BLOCK, state, blockHit.getBlockPos());
		}
		super.onHit(result);
		if (level() instanceof ServerLevel serverLevel) {
			serverLevel.playSound(null, impact.x, impact.y, impact.z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.0F, 1.0F);
			var flash = ColorParticleOption.create(ParticleTypes.FLASH, 0xFFFFFFFF);
			for (var player : serverLevel.players()) {
				if (player.distanceToSqr(impact.x, impact.y, impact.z) <= 32.0 * 32.0) {
					serverLevel.sendParticles(player, flash, true, false,
							impact.x, impact.y, impact.z, 1, 0.0, 0.0, 0.0, 0.0);
					if (blockParticles != null) {
						serverLevel.sendParticles(player, blockParticles, true, false,
								impact.x, impact.y, impact.z, 12, 0.15, 0.15, 0.15, 0.08);
					}
				}
			}
			discard();
		}
	}
}
