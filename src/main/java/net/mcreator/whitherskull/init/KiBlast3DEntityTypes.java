package net.mcreator.whitherskull.init;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.KiBlast3DProjectile;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class KiBlast3DEntityTypes {
	public static final DeferredRegister<EntityType<?>> REGISTRY =
			DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, BlackCandleMod.MODID);
	public static final DeferredHolder<EntityType<?>, EntityType<KiBlast3DProjectile>> KI_BLAST_3D = REGISTRY.register(
			"ki_blast_3d",
			() -> EntityType.Builder.<KiBlast3DProjectile>of(KiBlast3DProjectile::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(4)
					.updateInterval(1)
					.build(ResourceKey.create(Registries.ENTITY_TYPE,
							Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "ki_blast_3d"))));

	private KiBlast3DEntityTypes() {
	}
}
