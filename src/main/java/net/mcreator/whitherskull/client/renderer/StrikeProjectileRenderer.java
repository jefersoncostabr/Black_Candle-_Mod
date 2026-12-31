package net.mcreator.whitherskull.client.renderer;

import net.mcreator.whitherskull.BlackCandleMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class StrikeProjectileRenderer extends KiBlast3DProjectileRenderer {
	public StrikeProjectileRenderer(EntityRendererProvider.Context context) {
		super(context,
				Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "textures/item/strike.png"),
				3.2F,
				0x3300BFFF);
	}
}
