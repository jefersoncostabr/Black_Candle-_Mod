package net.mcreator.whitherskull.client;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.BlackfireBosses;
import net.mcreator.whitherskull.KiFire;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterTextureAtlasesEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public final class BlackfireVisuals {
	public static final Identifier ATLAS_TEXTURE = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "textures/atlas/blackfire.png");
	public static final Identifier ATLAS_DEFINITION = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "blackfire");
	public static final Identifier FIRE_0_TEXTURE = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "blackfire/fire_0");
	public static final Identifier FIRE_1_TEXTURE = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "blackfire/fire_1");
	public static final SpriteId FIRE_0 = new SpriteId(ATLAS_TEXTURE, FIRE_0_TEXTURE);
	public static final SpriteId FIRE_1 = new SpriteId(ATLAS_TEXTURE, FIRE_1_TEXTURE);
	public static final ContextKey<Boolean> ACTIVE = new ContextKey<>(
			Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "blackfire_active"));

	private BlackfireVisuals() {
	}

	public static int frameTime(Identifier sprite) {
		if (sprite.equals(FIRE_0_TEXTURE) || sprite.equals(FIRE_1_TEXTURE))
			return 1;
		if (sprite.equals(Identifier.withDefaultNamespace("block/fire_0"))
				|| sprite.equals(Identifier.withDefaultNamespace("block/fire_1"))
				|| sprite.equals(Identifier.withDefaultNamespace("block/soul_fire_0"))
				|| sprite.equals(Identifier.withDefaultNamespace("block/soul_fire_1")))
			return 2;
		return 0;
	}

	@SubscribeEvent
	public static void registerAtlas(RegisterTextureAtlasesEvent event) {
		event.register(new AtlasManager.AtlasConfig(ATLAS_TEXTURE, ATLAS_DEFINITION, false));
	}

	@SubscribeEvent
	public static void registerRenderState(RegisterRenderStateModifiersEvent event) {
		event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
			@Override
			public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
				state.setRenderData(ACTIVE, avatar instanceof Player player && KiFire.isVisible(player));
			}
		});
		event.registerEntityModifier(ZombieRenderer.class, (Zombie zombie, ZombieRenderState state) -> {
			state.setRenderData(ACTIVE, BlackfireBosses.isClientBlackfireBoss(zombie));
		});
		event.registerEntityModifier(SkeletonRenderer.class, (Skeleton skeleton, SkeletonRenderState state) -> {
			state.setRenderData(ACTIVE, BlackfireBosses.isClientBlackfireBoss(skeleton));
		});
	}
}
