package net.mcreator.whitherskull;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class BlackCandleAdvancements {
	private static final String EVIL_FURNACE = "evil_furnace";
	private static final String EVIL_CRAFTING = "evil_crafting";
	private static final String BLACKFIRE_ACTIVATED = "blackfire_activated";
	private static final String BLACKFIRE_EXTENDED = "blackfire_extended";
	private static final String BLACKFIRE_ESCAPE = "blackfire_escape";
	private static final String COMPLETED_CRITERION = "completed";

	private BlackCandleAdvancements() {
	}

	public static void awardEvilFurnace(ServerPlayer player) {
		award(player, EVIL_FURNACE);
	}

	public static void awardEvilCrafting(ServerPlayer player) {
		award(player, EVIL_CRAFTING);
	}

	public static void awardBlackfireActivated(ServerPlayer player) {
		award(player, BLACKFIRE_ACTIVATED);
	}

	public static void awardBlackfireExtended(ServerPlayer player) {
		award(player, BLACKFIRE_EXTENDED);
	}

	public static void awardBlackfireEscape(ServerPlayer player) {
		award(player, BLACKFIRE_ESCAPE);
	}

	private static void award(ServerPlayer player, String advancementId) {
		Identifier id = Identifier.fromNamespaceAndPath(BlackCandleMod.MODID, advancementId);
		AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);
		if (advancement == null) {
			BlackCandleMod.LOGGER.error("Could not find advancement {}", id);
			return;
		}
		player.getAdvancements().award(advancement, COMPLETED_CRITERION);
	}
}
