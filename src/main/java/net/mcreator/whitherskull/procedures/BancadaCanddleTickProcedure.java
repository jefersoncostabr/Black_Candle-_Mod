package net.mcreator.whitherskull.procedures;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

public class BancadaCanddleTickProcedure {
	private static final List<Recipe> RECIPES = loadRecipes();

	public static boolean acceptsInput(ItemStack stack) {
		return RECIPES.stream().anyMatch(recipe -> recipe.matches(stack));
	}

	private static List<Recipe> loadRecipes() {
		List<Recipe> recipes = new ArrayList<>();
		try (var stream = BancadaCanddleTickProcedure.class.getResourceAsStream("/bancada_canddle_recipes.json")) {
			if (stream == null)
				return defaultRecipes();
			JsonArray entries = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonArray();
			for (JsonElement entry : entries) {
				JsonObject json = entry.getAsJsonObject();
				String inputId = json.get("input").getAsString();
				Item input = Items.AIR;
				TagKey<Item> inputTag = null;
				if (inputId.startsWith("#")) {
					inputTag = TagKey.create(Registries.ITEM, Identifier.parse(inputId.substring(1)));
				} else {
					input = BuiltInRegistries.ITEM.get(Identifier.parse(inputId))
							.map(holder -> holder.value()).orElse(Items.AIR);
				}
				Item result = BuiltInRegistries.ITEM.get(Identifier.parse(json.get("result").getAsString()))
						.map(holder -> holder.value()).orElse(Items.AIR);
				int count = json.has("count") ? json.get("count").getAsInt() : 1;
				int time = json.has("time") ? json.get("time").getAsInt() : 200;
				if ((input != Items.AIR || inputTag != null) && result != Items.AIR && count > 0 && time > 0)
					recipes.add(new Recipe(input, inputTag, inputId, result, count, time));
			}
		} catch (Exception exception) {
			return defaultRecipes();
		}
		return recipes.isEmpty() ? defaultRecipes() : List.copyOf(recipes);
	}

	private static List<Recipe> defaultRecipes() {
		return List.of(
			new Recipe(Items.SLIME_BALL, null, "minecraft:slime_ball", Items.ENDER_PEARL, 1, 200),
				new Recipe(Items.SKELETON_SKULL, null, "minecraft:skeleton_skull", Items.WITHER_SKELETON_SKULL, 1, 200));
	}

	public static void execute(LevelAccessor world, double x, double y, double z) {
		double burnTime = 0;
		double cookTime = 0;
		double outputAmount = 0;
		boolean canCook = false;
		boolean hasFuel = false;
		BlockPos pos = BlockPos.containing(x, y, z);
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (!(blockEntity instanceof Container container))
			return;

		burnTime = getBlockNBTNumber(blockEntity, "burnTime");
		cookTime = getBlockNBTNumber(blockEntity, "cookTime");
		double cookKey = getBlockNBTNumber(blockEntity, "cookKey");
		ItemStack fuel = container.getItem(0);
		ItemStack input = container.getItem(2);
		ItemStack output = container.getItem(1);
		Recipe recipe = RECIPES.stream().filter(entry -> entry.matches(input)).findFirst().orElse(null);
		ItemStack result = recipe == null ? ItemStack.EMPTY : new ItemStack(recipe.result, recipe.count);
		canCook = !result.isEmpty() && (output.isEmpty()
				|| ItemStack.isSameItemSameComponents(output, result)
						&& output.getCount() + recipe.count <= output.getMaxStackSize());
		hasFuel = fuel.is(Items.ROTTEN_FLESH);
		if (recipe == null) {
			cookTime = 0;
			cookKey = 0;
		} else {
			double recipeKey = recipe.inputId.hashCode();
			if (cookKey != recipeKey) {
				cookTime = 0;
				cookKey = recipeKey;
			}
		}
		if (burnTime < 1 && canCook && hasFuel) {
			container.removeItem(0, 1);
			burnTime = 200;
		}
		// If the output slot is blocked by a different item, pause instead of
		// wasting the fuel and losing the progress: clearing the output (or
		// adding more fuel later) resumes the same transformation.
		if (0 < burnTime && (canCook || recipe == null)) {
			burnTime = burnTime - 1;
			if (canCook) {
				cookTime = cookTime + 1;
				if (!(cookTime < recipe.time)) {
					cookTime = 0;
					container.removeItem(2, 1);
					ItemStack currentOutput = container.getItem(1);
					outputAmount = currentOutput.getCount() + recipe.count;
					result.setCount((int) outputAmount);
					container.setItem(1, result);
				}
			}
		}
		if (!world.isClientSide()) {
			BlockState _bs = world.getBlockState(pos);
			blockEntity.getPersistentData().putDouble("burnTime", burnTime);
			blockEntity.getPersistentData().putDouble("cookTime", cookTime);
			blockEntity.getPersistentData().putDouble("cookKey", cookKey);
			blockEntity.setChanged();
			if (world instanceof Level _level)
				_level.sendBlockUpdated(pos, _bs, _bs, 3);
		}
	}

	private static double getBlockNBTNumber(BlockEntity blockEntity, String tag) {
		return blockEntity.getPersistentData().getDoubleOr(tag, 0);
	}

	private record Recipe(Item input, TagKey<Item> inputTag, String inputId, Item result, int count, int time) {
		private boolean matches(ItemStack stack) {
			return inputTag != null ? stack.is(inputTag) : stack.is(input);
		}
	}
}
