package net.mcreator.whitherskull;

import net.mcreator.whitherskull.init.BlackCandleModItems;
import net.mcreator.whitherskull.init.KiBlast3DEntityTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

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
		super.onHit(result);
		if (!level().isClientSide())
			discard();
	}
}
