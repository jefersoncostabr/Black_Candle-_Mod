package net.mcreator.whitherskull;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = BlackCandleMod.MODID)
public final class BlackCandleModSounds {
	private static final Identifier POWERUP_SFX_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "powerup_sfx");
	private static final Identifier POWERUP_2_SFX_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "powerup_2_sfx");
	private static final Identifier KI_BLAST_2_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "ki_blast_2");
	private static final Identifier KI_BLAST_5_ID = Identifier.fromNamespaceAndPath(
			BlackCandleMod.MODID, "ki_blast_5");

	public static final SoundEvent POWERUP_SFX = SoundEvent.createVariableRangeEvent(POWERUP_SFX_ID);
	public static final SoundEvent POWERUP_2_SFX = SoundEvent.createVariableRangeEvent(POWERUP_2_SFX_ID);
	public static final SoundEvent KI_BLAST_2 = SoundEvent.createVariableRangeEvent(KI_BLAST_2_ID);
	public static final SoundEvent KI_BLAST_5 = SoundEvent.createVariableRangeEvent(KI_BLAST_5_ID);

	private BlackCandleModSounds() {
	}

	@SubscribeEvent
	public static void register(RegisterEvent event) {
		event.register(Registries.SOUND_EVENT, POWERUP_SFX_ID, () -> POWERUP_SFX);
		event.register(Registries.SOUND_EVENT, POWERUP_2_SFX_ID, () -> POWERUP_2_SFX);
		event.register(Registries.SOUND_EVENT, KI_BLAST_2_ID, () -> KI_BLAST_2);
		event.register(Registries.SOUND_EVENT, KI_BLAST_5_ID, () -> KI_BLAST_5);
	}
}
