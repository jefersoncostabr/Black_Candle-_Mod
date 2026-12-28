package net.mcreator.whitherskull.item;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.FoodProperties;

public class CoracaoObscuroItem extends Item {
	public CoracaoObscuroItem(Item.Properties properties) {
		super(properties.rarity(Rarity.EPIC).food((new FoodProperties.Builder()).nutrition(5).saturationModifier(0.3f).alwaysEdible().build()));
	}

	@Override
	public boolean isFoil(ItemStack itemstack) {
		return true;
	}
}