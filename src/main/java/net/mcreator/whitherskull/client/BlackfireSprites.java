package net.mcreator.whitherskull.client;

import java.util.Optional;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.mcreator.whitherskull.BlackCandleMod;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpriteSourcesEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID, value = Dist.CLIENT)
public record BlackfireSprites(Identifier resource, Identifier sprite) implements SpriteSource {
	private static final int FRAME_TIME = 1;
	public static final SpriteId FIRE_0 = sprite("block/blackfire_0");
	public static final SpriteId FIRE_1 = sprite("block/blackfire_1");
	public static final MapCodec<BlackfireSprites> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Identifier.CODEC.fieldOf("resource").forGetter(BlackfireSprites::resource),
			Identifier.CODEC.fieldOf("sprite").forGetter(BlackfireSprites::sprite)
	).apply(instance, BlackfireSprites::new));

	private static SpriteId sprite(String name) {
		return new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, name));
	}

	@SubscribeEvent
	public static void register(RegisterSpriteSourcesEvent event) {
		event.register(Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "blackfire_sprite"), CODEC);
	}

	@Override
	public void run(ResourceManager resources, Output output) {
		Identifier location = TEXTURE_ID_CONVERTER.idToFile(resource);
		Resource original = resources.getResource(location)
				.orElseThrow(() -> new IllegalStateException("Missing Blackfire source texture: " + location));
		Resource animated = new Resource(original.source(), original::open, () -> {
			ResourceMetadata metadata = original.metadata();
			AnimationMetadataSection animation = metadata.getSection(AnimationMetadataSection.TYPE)
					.orElse(new AnimationMetadataSection(Optional.empty(), Optional.empty(), Optional.empty(), FRAME_TIME, false));
			AnimationMetadataSection adjusted = new AnimationMetadataSection(
					animation.frames().map(frames -> frames.stream().map(frame -> new AnimationFrame(frame.index())).toList()),
					animation.frameWidth(), animation.frameHeight(), FRAME_TIME, animation.interpolatedFrames());
			ResourceMetadata adjustedMetadata = ResourceMetadata.of(AnimationMetadataSection.TYPE, adjusted);
			return new ResourceMetadata() {
				@Override
				public <T> Optional<T> getSection(net.minecraft.server.packs.metadata.MetadataSectionType<T> type) {
					return type.equals(AnimationMetadataSection.TYPE)
							? adjustedMetadata.getSection(type) : metadata.getSection(type);
				}
			};
		});
		output.add(sprite, animated);
	}

	@Override
	public MapCodec<BlackfireSprites> codec() {
		return CODEC;
	}
}
