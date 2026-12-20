package net.mcreator.whitherskull;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber
public class BlackCandleCrafting {
	private static final Identifier SERIALIZER_ID = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "black_candle_crafting");
	private static final Identifier SHAPELESS_SERIALIZER_ID = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "black_candle_crafting_shapeless");
	private static final RecipeSerializer<ShapedCandleRecipe> SERIALIZER = new RecipeSerializer<>(
			ShapedRecipe.MAP_CODEC.xmap(ShapedCandleRecipe::new, recipe -> recipe.delegate),
			ShapedRecipe.STREAM_CODEC.map(ShapedCandleRecipe::new, recipe -> recipe.delegate));
	private static final RecipeSerializer<ShapelessCandleRecipe> SHAPELESS_SERIALIZER = new RecipeSerializer<>(
			ShapelessRecipe.MAP_CODEC.xmap(ShapelessCandleRecipe::new, recipe -> recipe.delegate),
			ShapelessRecipe.STREAM_CODEC.map(ShapelessCandleRecipe::new, recipe -> recipe.delegate));

	@SubscribeEvent
	public static void registerRecipes(RegisterEvent event) {
		event.register(Registries.RECIPE_SERIALIZER, SERIALIZER_ID, () -> SERIALIZER);
		event.register(Registries.RECIPE_SERIALIZER, SHAPELESS_SERIALIZER_ID, () -> SHAPELESS_SERIALIZER);
	}

	@SubscribeEvent
	public static void openCraftingTable(PlayerInteractEvent.RightClickBlock event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || event.isCanceled()
				|| event.getUseBlock().isFalse() || !event.getLevel().getBlockState(event.getPos()).is(Blocks.CRAFTING_TABLE))
			return;

		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		boolean holdingItem = !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty();
		boolean suppressBlock = player.isSecondaryUseActive() && holdingItem
				&& !(player.getMainHandItem().doesSneakBypassUse(level, pos, player)
						&& player.getOffhandItem().doesSneakBypassUse(level, pos, player));
		if (event.getUseBlock().isDefault() && suppressBlock)
			return;

		if (event.getHand() != InteractionHand.MAIN_HAND && !player.isSpectator())
			return;

		if (!player.isSpectator() && !event.getUseItem().isFalse()) {
			InteractionResult itemResult = event.getItemStack().onItemUseFirst(new UseOnContext(player, event.getHand(), event.getHitVec()));
			if (itemResult != InteractionResult.PASS) {
				event.setCancellationResult(itemResult);
				event.setCanceled(true);
				return;
			}
		}

		player.openMenu(new SimpleMenuProvider(
				(id, inventory, owner) -> new CandleCraftingMenu(id, inventory, (ServerLevel) level, pos),
				Component.translatable("container.crafting")));
		if (!player.isSpectator())
			player.awardStat(Stats.INTERACT_WITH_CRAFTING_TABLE);
		event.setCancellationResult(InteractionResult.SUCCESS);
		event.setCanceled(true);
	}

	public static abstract class CandleRecipe<T extends CraftingRecipe> implements CraftingRecipe {
		protected final T delegate;

		private CandleRecipe(T delegate) {
			this.delegate = delegate;
		}

		@Override
		public boolean matches(CraftingInput input, Level level) {
			// Only the table menu has the position needed to validate this recipe.
			return false;
		}

		@Override
		public ItemStack assemble(CraftingInput input) {
			return delegate.assemble(input);
		}

		@Override
		public CraftingBookCategory category() {
			return delegate.category();
		}

		@Override
		public boolean showNotification() {
			return delegate.showNotification();
		}

		@Override
		public String group() {
			return delegate.group();
		}

		@Override
		public PlacementInfo placementInfo() {
			return delegate.placementInfo();
		}

		@Override
		public List<RecipeDisplay> display() {
			return delegate.display();
		}

		@Override
		public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
			return delegate.getRemainingItems(input);
		}
	}

	public static final class ShapedCandleRecipe extends CandleRecipe<ShapedRecipe> {
		private ShapedCandleRecipe(ShapedRecipe delegate) {
			super(delegate);
		}

		@Override
		public RecipeSerializer<ShapedCandleRecipe> getSerializer() {
			return SERIALIZER;
		}
	}

	public static final class ShapelessCandleRecipe extends CandleRecipe<ShapelessRecipe> {
		private ShapelessCandleRecipe(ShapelessRecipe delegate) {
			super(delegate);
		}

		@Override
		public RecipeSerializer<ShapelessCandleRecipe> getSerializer() {
			return SHAPELESS_SERIALIZER;
		}
	}

	private static final class CandleCraftingMenu extends CraftingMenu {
		private final ServerLevel level;
		private final BlockPos tablePos;
		private final ServerPlayer player;
		private boolean lastConditionState;
		// Shift-click can clear the recorded recipe before ResultSlot.onTake runs.
		private boolean specialOutput;
		private Optional<ResourceKey<Recipe<?>>> specialRecipeId = Optional.empty();
		private RecipeHolder<CraftingRecipe> pendingSpecialRecipe;

		private CandleCraftingMenu(int id, Inventory inventory, ServerLevel level, BlockPos tablePos) {
			super(id, inventory, ContainerLevelAccess.create(level, tablePos));
			this.level = level;
			this.tablePos = tablePos.immutable();
			this.player = (ServerPlayer) inventory.player;
			this.lastConditionState = conditionSatisfied();
			this.slots.set(0, new CandleResultSlot());
		}

		private boolean conditionSatisfied() {
			return level.getBlockState(tablePos).is(Blocks.CRAFTING_TABLE)
					&& BlackCandleConditions.isNightWithLitBlackCandleAbove(level, tablePos);
		}

		private Optional<RecipeHolder<CraftingRecipe>> matchingRecipe() {
			if (!conditionSatisfied())
				return Optional.empty();
			CraftingInput input = craftSlots.asCraftInput();
			return level.recipeAccess().getRecipes().stream()
					.flatMap(holder -> holder.value() instanceof CandleRecipe<?> recipe && recipe.delegate.matches(input, level)
							? Stream.of(new RecipeHolder<CraftingRecipe>(holder.id(), recipe))
							: Stream.empty())
					.min(Comparator.comparing(holder -> holder.id().identifier().toString()));
		}

		private Optional<RecipeHolder<CraftingRecipe>> matchingSelectedRecipe() {
			return matchingRecipe().filter(recipe -> specialRecipeId.filter(recipe.id()::equals).isPresent());
		}

		private boolean canTakeSpecialOutput() {
			return matchingSelectedRecipe().filter(recipe -> ItemStack.matches(
					recipe.value().assemble(craftSlots.asCraftInput()), resultSlots.getItem(0))).isPresent();
		}

		@Override
		public void slotsChanged(Container container) {
			super.slotsChanged(container);
			specialOutput = false;
			specialRecipeId = Optional.empty();
			Optional<RecipeHolder<CraftingRecipe>> recipe = matchingRecipe();
			if (recipe.isPresent()) {
				ItemStack result = recipe.get().value().assemble(craftSlots.asCraftInput());
				if (result.isItemEnabled(level.enabledFeatures()) && resultSlots.setRecipeUsed(player, recipe.get())) {
					specialOutput = true;
					specialRecipeId = Optional.of(recipe.get().id());
					resultSlots.setItem(0, result);
					setRemoteSlot(0, result);
					player.connection.send(new ClientboundContainerSetSlotPacket(containerId, incrementStateId(), 0, result));
				}
			}
		}

		@Override
		public void finishPlacingRecipe(ServerLevel level, RecipeHolder<CraftingRecipe> recipe) {
			super.finishPlacingRecipe(level, recipe);
			slotsChanged(craftSlots);
		}

		@Override
		public void broadcastChanges() {
			boolean conditionState = conditionSatisfied();
			if (conditionState != lastConditionState) {
				lastConditionState = conditionState;
				slotsChanged(craftSlots);
			}
			super.broadcastChanges();
		}

		@Override
		public ItemStack quickMoveStack(Player player, int slotIndex) {
			if (slotIndex == 0 && specialOutput && !canTakeSpecialOutput()) {
				slotsChanged(craftSlots);
				return ItemStack.EMPTY;
			}
			RecipeHolder<CraftingRecipe> previousPendingRecipe = pendingSpecialRecipe;
			if (slotIndex == 0 && specialOutput)
				pendingSpecialRecipe = matchingSelectedRecipe().orElse(null);
			try {
				return super.quickMoveStack(player, slotIndex);
			} finally {
				pendingSpecialRecipe = previousPendingRecipe;
			}
		}

		@Override
		public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
			if (slotIndex == 0 && specialOutput && !canTakeSpecialOutput()) {
				slotsChanged(craftSlots);
				return;
			}
			RecipeHolder<CraftingRecipe> previousPendingRecipe = pendingSpecialRecipe;
			if (slotIndex == 0 && specialOutput)
				pendingSpecialRecipe = matchingSelectedRecipe().orElse(null);
			try {
				super.clicked(slotIndex, button, input, player);
			} finally {
				pendingSpecialRecipe = previousPendingRecipe;
			}
		}

		private final class CandleResultSlot extends ResultSlot {
			private CandleResultSlot() {
				super(player, craftSlots, resultSlots, 0, 124, 35);
				this.index = 0;
			}

			@Override
			public boolean mayPickup(Player player) {
				return !specialOutput || canTakeSpecialOutput();
			}

			@Override
			public void onTake(Player player, ItemStack carried) {
				RecipeHolder<CraftingRecipe> recipe = pendingSpecialRecipe;
				if (recipe == null && specialOutput)
					recipe = matchingSelectedRecipe().orElse(null);
				if (recipe == null) {
					super.onTake(player, carried);
					return;
				}

				CraftingInput.Positioned positioned = craftSlots.asPositionedCraftInput();
				CraftingInput input = positioned.input();
				NonNullList<ItemStack> remaining = recipe.value().getRemainingItems(input);
				checkTakeAchievements(carried);
				for (int y = 0; y < input.height(); y++) {
					for (int x = 0; x < input.width(); x++) {
						int slot = x + positioned.left() + (y + positioned.top()) * craftSlots.getWidth();
						ItemStack existing = craftSlots.getItem(slot);
						ItemStack remainder = remaining.get(x + y * input.width());
						if (!existing.isEmpty()) {
							craftSlots.removeItem(slot, 1);
							existing = craftSlots.getItem(slot);
						}
						if (!remainder.isEmpty()) {
							if (existing.isEmpty()) {
								craftSlots.setItem(slot, remainder);
							} else if (ItemStack.isSameItemSameComponents(existing, remainder)) {
								remainder.grow(existing.getCount());
								craftSlots.setItem(slot, remainder);
							} else if (!player.getInventory().add(remainder)) {
								player.drop(remainder, false, Prediction.PREDICTED);
							}
						}
					}
				}
				awardEvilCraftingAdvancement(carried);
			}

			private void awardEvilCraftingAdvancement(ItemStack carried) {
				if (!carried.isEmpty()
						&& conditionSatisfied())
					BlackCandleAdvancements.awardEvilCrafting(player);
			}
		}
	}
}
