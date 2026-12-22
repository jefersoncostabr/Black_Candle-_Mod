package net.mcreator.whitherskull.item;

import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import net.mcreator.whitherskull.BlackCandleMod;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

public class HopeBreakerItem extends TridentItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 1561, 4f, 0, 2, TagKey.create(Registries.ITEM, Identifier.parse("black_candle:hope_breaker_repair_items")));
	private static final HolderGetter<Block> BLOCK_LOOKUP =
			BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
	private static final Tool AXE_AND_SWORD_TOOL = new Tool(java.util.List.of(
			Tool.Rule.deniesDrops(BLOCK_LOOKUP.getOrThrow(BlockTags.INCORRECT_FOR_IRON_TOOL)),
			Tool.Rule.minesAndDrops(BLOCK_LOOKUP.getOrThrow(BlockTags.MINEABLE_WITH_AXE), 8f),
			Tool.Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15f),
			Tool.Rule.overrideSpeed(BLOCK_LOOKUP.getOrThrow(BlockTags.SWORD_INSTANTLY_MINES), Float.MAX_VALUE),
			Tool.Rule.overrideSpeed(BLOCK_LOOKUP.getOrThrow(BlockTags.SWORD_EFFICIENT), 1.5f)
	), 1f, 1, false);

	public HopeBreakerItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 6f, -2.4f).component(DataComponents.TOOL, AXE_AND_SWORD_TOOL).rarity(Rarity.RARE)
				.attributes(ItemAttributeModifiers.builder()
						.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 6, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
						.add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
						.add(Attributes.ARMOR, new AttributeModifier(Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "hope_breaker_0"), 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HAND)
						.add(Attributes.MAX_HEALTH, new AttributeModifier(Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "hope_breaker_1"), 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HAND).build()));
	}

	@Override
	public boolean canPerformAction(ItemInstance stack, ItemAbility ability) {
		return super.canPerformAction(stack, ability)
				|| ability == ItemAbilities.SWORD_SWEEP && stack.is(ItemTags.SWORDS)
				|| ability == ItemAbilities.SHOVEL_DOUSE && stack.is(ItemTags.DOUSES_CAMPFIRES);
	}

	@Override
	public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
		return !enchantment.is(Enchantments.RIPTIDE) && super.supportsEnchantment(stack, enchantment);
	}
}