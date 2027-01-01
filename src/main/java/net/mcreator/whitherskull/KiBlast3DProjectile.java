package net.mcreator.whitherskull;

import java.util.Map;

import net.mcreator.whitherskull.init.BlackCandleModItems;
import net.mcreator.whitherskull.init.KiBlast3DEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * Projetil da versao 3D do Ki Blast.
 * Dano e repulsao variam conforme a transformacao ativa ao disparar.
 */
@EventBusSubscriber(modid = BlackCandleMod.MODID)
public class KiBlast3DProjectile extends ThrowableItemProjectile {
	private static final int MAX_LIFETIME_TICKS = 100;
	private static final float ENTITY_HIT_MARGIN = 1.0F;
	private static final Map<Item, Item> COOKED_MEAT = Map.of(
			Items.BEEF, Items.COOKED_BEEF,
			Items.PORKCHOP, Items.COOKED_PORKCHOP,
			Items.CHICKEN, Items.COOKED_CHICKEN,
			Items.MUTTON, Items.COOKED_MUTTON,
			Items.RABBIT, Items.COOKED_RABBIT,
			Items.COD, Items.COOKED_COD,
			Items.SALMON, Items.COOKED_SALMON);
	private final Variant variant;

	public KiBlast3DProjectile(EntityType<? extends KiBlast3DProjectile> entityType, Level level) {
		this(entityType, level, Variant.UNTRANSFORMED);
	}

	private KiBlast3DProjectile(EntityType<? extends KiBlast3DProjectile> entityType, Level level, Variant variant) {
		super(entityType, level);
		this.variant = variant;
		setNoGravity(true);
	}

	public KiBlast3DProjectile(Level level, LivingEntity owner, ItemStack itemStack, Variant variant) {
		this(KiBlast3DEntityTypes.KI_BLAST_3D.get(), level, owner, itemStack, variant);
	}

	protected KiBlast3DProjectile(EntityType<? extends KiBlast3DProjectile> entityType, Level level,
			LivingEntity owner, ItemStack itemStack, Variant variant) {
		super(entityType, owner, level, itemStack);
		this.variant = variant;
		setNoGravity(true);
	}

	@Override
	protected Item getDefaultItem() {
		return BlackCandleModItems.KI_BLAST_3D.get();
	}

	protected float directDamage() {
		return variant.directDamage;
	}

	protected float areaDamage() {
		return variant.areaDamage;
	}

	protected double areaRadius() {
		return variant.areaRadius;
	}

	protected Variant variant() {
		return variant;
	}

	protected double knockback() {
		return variant.knockback;
	}

	protected float entityHitMargin() {
		return ENTITY_HIT_MARGIN;
	}

	protected boolean shouldDropBlock(BlockState state) {
		return true;
	}

	@Override
	public void tick() {
		EntityHitResult expandedHit = level().isClientSide() ? null : findExpandedEntityHit();
		super.tick();
		if (!level().isClientSide() && tickCount >= MAX_LIFETIME_TICKS) {
			discard();
			return;
		}

		if (expandedHit == null || !isAlive()
				|| !(expandedHit.getEntity() instanceof LivingEntity target)
				|| !target.isAlive() || !canHitEntity(target))
			return;

		if (!EventHooks.onProjectileImpact(this, expandedHit))
			setPos(expandedHit.getLocation());
		hitTargetOrDeflectSelf(expandedHit);
	}

	private EntityHitResult findExpandedEntityHit() {
		Vec3 from = position();
		Vec3 movement = getDeltaMovement().scale(isInWater() ? 0.8F : getAirDrag());
		Vec3 to = from.add(movement);
		HitResult blockHit = level().clipIncludingBorder(new ClipContext(
				from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		if (blockHit.getType() != HitResult.Type.MISS)
			to = blockHit.getLocation();

		AABB searchArea = getBoundingBox().expandTowards(movement).inflate(Math.max(1.0, entityHitMargin()));
		EntityHitResult vanillaHit = ProjectileUtil.getEntityHitResult(
				level(), this, from, to, searchArea, this::canHitEntity, ProjectileUtil.computeMargin(this));
		if (vanillaHit != null)
			return null;

		return ProjectileUtil.getEntityHitResult(
				level(), this, from, to, searchArea,
				entity -> entity instanceof LivingEntity && canHitEntity(entity),
				entityHitMargin());
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (!level().isClientSide())
			result.getEntity().hurt(level().damageSources().thrown(this, getOwner()), directDamage());
	}

	@Override
	protected void onHit(HitResult result) {
		Vec3 impact = result.getLocation().subtract(getDeltaMovement().normalize().scale(0.1));
		BlockParticleOption blockParticles = null;
		BlockPos impactBlockPos = null;
		boolean shouldBreakBlock = false;
		if (result instanceof BlockHitResult blockHit && !blockHit.isWorldBorderHit()) {
			impactBlockPos = blockHit.getBlockPos();
			BlockState state = level().getBlockState(impactBlockPos);
			if (!state.isAir()) {
				blockParticles = new BlockParticleOption(ParticleTypes.BLOCK, state, blockHit.getBlockPos());
				shouldBreakBlock = DeepImpact.isBlockAllowedForImpact(state, variant.usesImpactTwoBlocks);
			}
		}
		super.onHit(result);
		if (level() instanceof ServerLevel serverLevel) {
			if (shouldBreakBlock && impactBlockPos != null) {
				BlockState state = serverLevel.getBlockState(impactBlockPos);
				serverLevel.destroyBlock(impactBlockPos, shouldDropBlock(state), getOwner());
			}
			LivingEntity directlyHit = result instanceof EntityHitResult entityHit
					&& entityHit.getEntity() instanceof LivingEntity livingEntity ? livingEntity : null;
			applyAreaEffects(serverLevel, impact, directlyHit);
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

	private void applyAreaEffects(ServerLevel serverLevel, Vec3 impact, LivingEntity directlyHit) {
		double radius = areaRadius();
		AABB bounds = new AABB(
				impact.x - radius, impact.y - radius, impact.z - radius,
				impact.x + radius, impact.y + radius, impact.z + radius);
		DamageSource damageSource = serverLevel.damageSources().thrown(this, getOwner());
		for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, bounds, LivingEntity::isAlive)) {
			if (target == getOwner() || target.isSpectator()
					|| target.distanceToSqr(impact.x, impact.y, impact.z) > radius * radius)
				continue;

			float knockbackDamage = target == directlyHit ? directDamage() : areaDamage();
			target.knockback(knockback(), impact.x - target.getX(), impact.z - target.getZ(),
					damageSource, knockbackDamage);
			if (target != directlyHit)
				target.hurt(damageSource, areaDamage());
		}
	}

	@SubscribeEvent
	public static void cookMeatDrops(LivingDropsEvent event) {
		if (!(event.getSource().getDirectEntity() instanceof KiBlast3DProjectile))
			return;

		for (ItemEntity drop : event.getDrops()) {
			ItemStack rawMeat = drop.getItem();
			Item cookedMeat = COOKED_MEAT.get(rawMeat.getItem());
			if (cookedMeat != null)
				drop.setItem(new ItemStack(cookedMeat, rawMeat.getCount()));
		}
	}

	public enum Variant {
		UNTRANSFORMED(2.0, 0.42, 19.6F, 7.84F, false),
		BLACKFIRE(2.5, 0.70, 22.4F, 9.8F, true),
		BLACKFIRE_TWO(3.0, 1.12, 25.2F, 11.76F, true);

		private final double areaRadius;
		private final double knockback;
		private final float directDamage;
		private final float areaDamage;
		private final boolean usesImpactTwoBlocks;

		Variant(double areaRadius, double knockback, float directDamage, float areaDamage,
				boolean usesImpactTwoBlocks) {
			this.areaRadius = areaRadius;
			this.knockback = knockback;
			this.directDamage = directDamage;
			this.areaDamage = areaDamage;
			this.usesImpactTwoBlocks = usesImpactTwoBlocks;
		}
	}
}
