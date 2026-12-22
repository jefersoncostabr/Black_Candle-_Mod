package net.mcreator.whitherskull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.Blocks;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.mcreator.whitherskull.init.BlackCandleModItems;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class TutorialBook {
	private static final String RESOURCE = "/tutorial_book.json";
	private static final String RECEIVED_KEY = "black_candle_tutorial_book_received";
	private static final Set<ServerPlayer> PENDING_DELIVERIES = Collections.newSetFromMap(new WeakHashMap<>());

	private TutorialBook() {
	}

	public static WrittenBookContent content() {
		try (InputStream input = TutorialBook.class.getResourceAsStream(RESOURCE)) {
			if (input == null)
				throw new IOException("Missing " + RESOURCE);
			try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
				JsonElement root = JsonParser.parseReader(reader);
				if (!root.isJsonObject())
					throw new IllegalArgumentException("Expected a JSON object");
				JsonObject json = root.getAsJsonObject();
				String title = readString(json, "title");
				String author = readString(json, "author");
				if (title.isBlank() || title.length() > WrittenBookContent.TITLE_MAX_LENGTH || author.isBlank())
					throw new IllegalArgumentException("Invalid title or author");
				JsonElement pagesElement = json.get("pages");
				if (pagesElement == null || !pagesElement.isJsonArray())
					throw new IllegalArgumentException("Expected a pages array");
				JsonArray pagesJson = pagesElement.getAsJsonArray();
				if (pagesJson.isEmpty() || pagesJson.size() > 100)
					throw new IllegalArgumentException("Expected between 1 and 100 pages");
				List<Filterable<Component>> pages = new ArrayList<>();
				for (JsonElement page : pagesJson) {
					if (!page.isJsonPrimitive() || !page.getAsJsonPrimitive().isString()
							|| page.getAsString().length() > WrittenBookContent.PAGE_LENGTH)
						throw new IllegalArgumentException("Each page must be a string within the vanilla length limit");
					pages.add(Filterable.passThrough(Component.literal(page.getAsString())));
				}
				return new WrittenBookContent(Filterable.passThrough(title), author, 0, List.copyOf(pages), true);
			}
		} catch (IOException | JsonParseException | IllegalArgumentException exception) {
			throw new IllegalStateException("Failed to load " + RESOURCE, exception);
		}
	}

	private static String readString(JsonObject json, String key) {
		JsonElement value = json.get(key);
		if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString())
			throw new IllegalArgumentException("Expected string '" + key + "'");
		return value.getAsString();
	}

	@SubscribeEvent
	public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES)
			event.accept(BlackCandleModItems.TUTORIAL_BOOK.get());
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onInteract(PlayerInteractEvent.RightClickBlock event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator())
			return;
		var state = event.getLevel().getBlockState(event.getPos());
		if (state.is(Blocks.CRAFTING_TABLE) || state.is(Blocks.DYED_CANDLE.pick(DyeColor.BLACK)))
			scheduleDelivery(player);
	}

	@SubscribeEvent
	public static void onPickup(ItemEntityPickupEvent.Post event) {
		if (event.getPlayer() instanceof ServerPlayer player && !player.isSpectator()
				&& isTriggerItem(event.getOriginalStack()))
			scheduleDelivery(player);
	}

	private static void scheduleDelivery(ServerPlayer player) {
		// Defer delivery so the new item cannot change the ongoing interaction or pickup.
		if (!hasReceived(player))
			PENDING_DELIVERIES.add(player);
	}

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer player))
			return;
		boolean pending = PENDING_DELIVERIES.remove(player);
		if (player.isSpectator() || hasReceived(player))
			return;
		if (pending) {
			giveOnce(player);
			return;
		}
		if (player.tickCount % 20 != 0)
			return;
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);
			if (isTriggerItem(stack)) {
				giveOnce(player);
				return;
			}
		}
	}

	private static boolean isTriggerItem(ItemStack stack) {
		return stack.is(Items.CRAFTING_TABLE) || stack.is(Blocks.DYED_CANDLE.pick(DyeColor.BLACK).asItem());
	}

	private static boolean hasReceived(ServerPlayer player) {
		return player.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG)
				.getBooleanOr(RECEIVED_KEY, false);
	}

	private static void giveOnce(ServerPlayer player) {
		if (hasReceived(player))
			return;
		ItemStack book = new ItemStack(BlackCandleModItems.TUTORIAL_BOOK.get());
		if (!player.addItem(book) && player.drop(book, false, Prediction.PREDICTED) == null) {
			BlackCandleMod.LOGGER.warn("Could not give the tutorial book to {}", player.getGameProfile().name());
			player.sendSystemMessage(Component.translatable("message.black_candle.tutorial_book_failed"));
			return;
		}
		CompoundTag persisted = player.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
		persisted.putBoolean(RECEIVED_KEY, true);
		player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
	}
}
