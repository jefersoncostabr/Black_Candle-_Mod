package net.mcreator.whitherskull.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerPlayer.class)
public interface ServerPlayerHealthAccessor {
	@Accessor("lastSentHealth")
	float blackCandle$getLastSentHealth();
}
