package net.mcreator.whitherskull;

import java.util.List;

import net.mcreator.whitherskull.init.BlackCandleModItems;
import net.mcreator.whitherskull.init.StrikeEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class StrikeProjectile extends KiBlast3DProjectile {
	private static final float HARD_BLOCK_HARDNESS = 5.0F;
	private static final float ENTITY_HIT_MARGIN = 1.5F;
	private static final int TRAIL_RADIUS_BLOCKS = 1;
	private static final int MOB_IMPACT_BLOCK_RADIUS = 3;
	private static final List<TagKey<Block>> ORE_TAGS = List.of(
			BlockTags.create(Identifier.fromNamespaceAndPath("c", "ores")),
			BlockTags.create(Identifier.fromNamespaceAndPath("forge", "ores")),
			BlockTags.create(Identifier.fromNamespaceAndPath("minecraft", "coal_ores")),
			BlockTags.create(Identifier.fromNamespaceAndPath("minecraft", "iron_ores")),
			BlockTags.create(Identifier.fromNamespaceAndPath("minecraft", "copper_ores")),
			BlockTags.create(Identifier.fromNamespaceAndPath("minecraft", "gold_ores")),
			BlockTags.create(Identifier.fromNamespaceAndPath("minecraft", "redstone_ores")),
			BlockTags.create(Identifier.fromNamespaceAndPath("minecraft", "lapis_ores")),
			BlockTags.create(Identifier.fromNamespaceAndPath("minecraft", "diamond_ores")),
			BlockTags.create(Identifier.fromNamespaceAndPath("minecraft", "emerald_ores")),
			BlockTags.create(Identifier.fromNamespaceAndPath("minecraft", "nether_quartz_ore")),
			BlockTags.create(Identifier.fromNamespaceAndPath("minecraft", "nether_gold_ore")));

	public StrikeProjectile(EntityType<? extends StrikeProjectile> entityType, Level level) {
		super(entityType, level);
	}

	public StrikeProjectile(Level level, LivingEntity owner, ItemStack itemStack, Variant variant) {
		super(StrikeEntityTypes.STRIKE.get(), level, owner, itemStack, variant);
	}

	@Override
	protected Item getDefaultItem() {
		return BlackCandleModItems.STRIKE.get();
	}

	@Override
	protected float directDamage() {
		return super.directDamage() * 2.0F;
	}

	@Override
	protected float areaDamage() {
		return super.areaDamage() * 2.0F;
	}

	@Override
	protected double areaRadius() {
		return super.areaRadius() * 2.0;
	}

	@Override
	protected double knockback() {
		return switch (variant()) {
			case UNTRANSFORMED -> 1.0;
			case BLACKFIRE -> 1.5;
			case BLACKFIRE_TWO -> 2.0;
		};
	}

	@Override
	protected float entityHitMargin() {
		return ENTITY_HIT_MARGIN;
	}

	@Override
	protected boolean shouldDropBlock(BlockState state) {
		return isOre(state);
	}

	@Override
	protected void onHit(HitResult result) {
		boolean hitMob = result instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof Mob;
		Vec3 impact = result.getLocation();
		if (result instanceof BlockHitResult blockHit) {
			if (blockHit.isWorldBorderHit()) {
				discard();
				return;
			}

			BlockPos blockPos = blockHit.getBlockPos();
			BlockState blockState = level().getBlockState(blockPos);
			float hardness = blockState.getDestroySpeed(level(), blockPos);
			if (hardness >= 0.0F && hardness < HARD_BLOCK_HARDNESS) {
				if (level() instanceof ServerLevel serverLevel)
					destroyTrail(serverLevel, blockPos);
				return;
			}
		} else if (!(result instanceof EntityHitResult)) {
			discard();
			return;
		}

		super.onHit(result);
		if (level() instanceof ServerLevel serverLevel) {
			spawnExplosionEffects(serverLevel, impact);
			if (hitMob)
				destroyImpactTerrain(serverLevel, impact);
		}
	}

	private void spawnExplosionEffects(ServerLevel serverLevel, Vec3 impact) {
		serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
				impact.x, impact.y, impact.z, 1, 0.0, 0.0, 0.0, 0.0);
		serverLevel.sendParticles(ParticleTypes.FLAME,
				impact.x, impact.y, impact.z, 28, 1.4, 0.8, 1.4, 0.12);
		serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
				impact.x, impact.y, impact.z, 24, 1.2, 0.7, 1.2, 0.04);
		serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
				impact.x, impact.y, impact.z, 36, 1.4, 0.8, 1.4, 0.025);
	}

	private void destroyTrail(ServerLevel serverLevel, BlockPos center) {
		boolean destroyedAny = false;
		for (int x = -TRAIL_RADIUS_BLOCKS; x <= TRAIL_RADIUS_BLOCKS; x++) {
			for (int y = -TRAIL_RADIUS_BLOCKS; y <= TRAIL_RADIUS_BLOCKS; y++) {
				for (int z = -TRAIL_RADIUS_BLOCKS; z <= TRAIL_RADIUS_BLOCKS; z++) {
					BlockPos blockPos = center.offset(x, y, z);
					BlockState blockState = serverLevel.getBlockState(blockPos);
					if (blockState.isAir())
						continue;

					float hardness = blockState.getDestroySpeed(serverLevel, blockPos);
					if (hardness < 0.0F || hardness >= HARD_BLOCK_HARDNESS)
						continue;

					if (destroyBlock(serverLevel, blockPos, blockState))
						destroyedAny = true;
				}
			}
		}
		if (destroyedAny) {
			serverLevel.playSound(null, center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5,
					SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.4F, 0.6F);
		}
	}

	private void destroyImpactTerrain(ServerLevel serverLevel, Vec3 impact) {
		BlockPos center = BlockPos.containing(impact.x, impact.y, impact.z);
		int radiusSquared = MOB_IMPACT_BLOCK_RADIUS * MOB_IMPACT_BLOCK_RADIUS;
		for (int x = -MOB_IMPACT_BLOCK_RADIUS; x <= MOB_IMPACT_BLOCK_RADIUS; x++) {
			for (int y = -MOB_IMPACT_BLOCK_RADIUS; y <= MOB_IMPACT_BLOCK_RADIUS; y++) {
				for (int z = -MOB_IMPACT_BLOCK_RADIUS; z <= MOB_IMPACT_BLOCK_RADIUS; z++) {
					if (x * x + y * y + z * z > radiusSquared)
						continue;

					BlockPos blockPos = center.offset(x, y, z);
					BlockState blockState = serverLevel.getBlockState(blockPos);
					if (blockState.isAir())
						continue;

					float hardness = blockState.getDestroySpeed(serverLevel, blockPos);
					if (hardness < 0.0F || hardness >= HARD_BLOCK_HARDNESS)
						continue;

					destroyBlock(serverLevel, blockPos, blockState);
				}
			}
		}
	}

	private boolean destroyBlock(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
		if (!serverLevel.destroyBlock(blockPos, isOre(blockState), getOwner()))
			return false;

		BlockParticleOption particles = new BlockParticleOption(ParticleTypes.BLOCK, blockState, blockPos);
		serverLevel.sendParticles(particles,
				blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5,
				12, 0.3, 0.3, 0.3, 0.08);
		return true;
	}

	private static boolean isOre(BlockState blockState) {
		for (TagKey<Block> oreTag : ORE_TAGS) {
			if (blockState.is(oreTag))
				return true;
		}
		return false;
	}
}
