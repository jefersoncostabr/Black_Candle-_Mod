package net.mcreator.whitherskull.init;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.StrikeProjectile;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class StrikeEntityTypes {
	public static final DeferredRegister<EntityType<?>> REGISTRY =
			DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, BlackCandleMod.MODID);
	public static final DeferredHolder<EntityType<?>, EntityType<StrikeProjectile>> STRIKE = REGISTRY.register(
			"strike",
			() -> EntityType.Builder.<StrikeProjectile>of(StrikeProjectile::new, MobCategory.MISC)
					.sized(5.0F, 5.0F)
					.clientTrackingRange(8)
					.updateInterval(1)
					.build(ResourceKey.create(Registries.ENTITY_TYPE,
							Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "strike"))));

	private StrikeEntityTypes() {
	}
}
