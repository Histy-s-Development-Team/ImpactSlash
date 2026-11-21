package com.impactslash.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("lastHurt")
    float impactslash$getLastHurt();

    @Accessor("lastHurt")
    void impactslash$setLastHurt(float lastHurt);

    @Accessor("useItemRemaining")
    void impactslash$setUseItemRemaining(int ticks);
}
