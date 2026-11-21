package com.impactslash.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** For game tests: mock players never tick, so their spawn invulnerability never runs out on its own. */
@Mixin(ServerPlayer.class)
public interface ServerPlayerAccessor {
    @Accessor("spawnInvulnerableTime")
    void impactslash$setSpawnInvulnerableTime(int ticks);
}
