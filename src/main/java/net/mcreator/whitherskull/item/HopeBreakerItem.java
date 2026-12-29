package net.mcreator.whitherskull.item;

import java.util.Optional;

import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.UseCooldown;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;

import net.mcreator.whitherskull.BlackCandleMod;
import net.mcreator.whitherskull.BlackfireTwo;
import net.mcreator.whitherskull.KiFire;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

public class HopeBreakerItem extends TridentItem {
	private static final float BLACKFIRE_MIN_UPWARD_ANGLE = 3.0F;
	private static final double BLACKFIRE_DASH_STRENGTH = 3.0;
	private static final int BLACKFIRE_DASH_COOLDOWN_TICKS = 20;
	private static final Identifier BLACKFIRE_DASH_COOLDOWN = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "hope_breaker_blackfire_dash");
	private static final UseCooldown BLACKFIRE_DASH_COOLDOWN_COMPONENT = new UseCooldown(1.0F, Optional.of(BLACKFIRE_DASH_COOLDOWN));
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

	@Override
	public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
		if (!(entity instanceof Player player) || !KiFire.isVisible(player))
			return super.releaseUsing(stack, level, entity, remainingTime);
		boolean isInFlight = !player.onGround() || player.isFallFlying() || KiFire.isLevitating(player);
		if (!isInFlight && player.getXRot() > -BLACKFIRE_MIN_UPWARD_ANGLE)
			return super.releaseUsing(stack, level, entity, remainingTime);

		ItemStack cooldownCheck = stack.copyWithCount(1);
		cooldownCheck.set(DataComponents.USE_COOLDOWN, BLACKFIRE_DASH_COOLDOWN_COMPONENT);
		if (getUseDuration(stack, player) - remainingTime < THROW_THRESHOLD_TIME
				|| stack.nextDamageWillBreak() || player.isPassenger()
				|| player.getCooldowns().isOnCooldown(cooldownCheck))
			return false;

		player.awardStat(Stats.ITEM_USED.get(this));
		if (level instanceof ServerLevel) {
			stack.hurtWithoutBreaking(1, player);
			player.getCooldowns().addCooldown(BLACKFIRE_DASH_COOLDOWN, BLACKFIRE_DASH_COOLDOWN_TICKS);
		}
		KiFire.suspendLevitationControl(player, BLACKFIRE_DASH_COOLDOWN_TICKS);
		double dashStrength = BlackfireTwo.isActive(player) ? 4.0 : BLACKFIRE_DASH_STRENGTH;
		Vec3 movement = player.getLookAngle().scale(dashStrength);
		player.push(movement.x, movement.y, movement.z);
		player.startAutoSpinAttack(20, BASE_DAMAGE, stack);
		if (player.onGround())
			player.move(MoverType.SELF, new Vec3(0.0, 1.1999999, 0.0));
		level.playSound(null, player, SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
		return true;
	}
}
