package net.mcreator.whitherskull;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber
public final class ConditionalBlastingRecipe extends AbstractCookingRecipe {
	private static final Identifier SERIALIZER_ID = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, "conditional_blasting");
	private static final MapCodec<ConditionalBlastingRecipe> MAP_CODEC =
			AbstractCookingRecipe.cookingMapCodec(ConditionalBlastingRecipe::new);
	private static final StreamCodec<RegistryFriendlyByteBuf, ConditionalBlastingRecipe> STREAM_CODEC =
			AbstractCookingRecipe.cookingStreamCodec(ConditionalBlastingRecipe::new);
	private static final RecipeSerializer<ConditionalBlastingRecipe> SERIALIZER =
			new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
	private static final ThreadLocal<FurnaceContext> ACTIVE_FURNACE = new ThreadLocal<>();

	private ConditionalBlastingRecipe(Recipe.CommonInfo commonInfo, CookingBookInfo bookInfo,
			net.minecraft.world.item.crafting.Ingredient ingredient,
			net.minecraft.world.item.ItemStackTemplate result, float experience, int cookingTime) {
		super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
	}

	@SubscribeEvent
	public static void registerSerializer(RegisterEvent event) {
		event.register(Registries.RECIPE_SERIALIZER, SERIALIZER_ID, () -> SERIALIZER);
	}

	@Override
	public boolean matches(SingleRecipeInput input, Level level) {
		FurnaceContext context = ACTIVE_FURNACE.get();
		return context != null
				&& context.level == level
				&& BlastFurnaceConditions.conditionSatisfied(level, context.pos)
				&& super.matches(input, level);
	}

	@Override
	public RecipeSerializer<ConditionalBlastingRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<? extends AbstractCookingRecipe> getType() {
		return RecipeType.BLASTING;
	}

	@Override
	protected Item furnaceIcon() {
		return Items.BLAST_FURNACE;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return switch (category()) {
			case BLOCKS -> RecipeBookCategories.BLAST_FURNACE_BLOCKS;
			case FOOD, MISC -> RecipeBookCategories.BLAST_FURNACE_MISC;
		};
	}

	public static void withFurnaceContext(ServerLevel level, BlockPos pos, Runnable action) {
		FurnaceContext previous = ACTIVE_FURNACE.get();
		ACTIVE_FURNACE.set(new FurnaceContext(level, pos.immutable()));
		try {
			action.run();
		} finally {
			if (previous == null)
				ACTIVE_FURNACE.remove();
			else
				ACTIVE_FURNACE.set(previous);
		}
	}

	private record FurnaceContext(Level level, BlockPos pos) {
	}
}
