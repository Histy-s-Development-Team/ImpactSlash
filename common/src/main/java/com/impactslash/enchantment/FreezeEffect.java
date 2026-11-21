package com.impactslash.enchantment;

import com.impactslash.ImpactSlash;
import com.impactslash.damage.ISAttributes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

/**
 * Enchantment effect {@code impactslash:freeze}, the frost counterpart of vanilla's {@code minecraft:ignite}.
 * Leaves the target fully frozen for {@code duration} seconds, scaled by its
 * {@code impactslash:freezing_time}. A fully frozen entity is slowed and takes vanilla freeze damage
 * (Frost) every 2 seconds. It also puts out fire.
 * <p>
 * Uses vanilla freezing, so it respects {@code Entity#canFreeze}: entities in
 * {@code #minecraft:freeze_immune_entity_types} and anyone wearing leather armor can't be frozen.
 */
public record FreezeEffect(LevelBasedValue duration) implements EnchantmentEntityEffect {
    public static final ResourceLocation ID = ImpactSlash.id("freeze");
    public static final MapCodec<FreezeEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(FreezeEffect::duration)
    ).apply(instance, FreezeEffect::new));

    /** Frozen ticks above the threshold melt at 2 per tick outside powder snow. */
    private static final int MELT_PER_TICK = 2;

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        freeze(entity, duration.calculate(enchantmentLevel));
    }

    /** Keeps the entity fully frozen for about this many seconds. */
    public static void freeze(Entity entity, float seconds) {
        if (!entity.canFreeze()) {
            return;
        }
        if (entity instanceof LivingEntity living) {
            seconds *= (float) Math.max(0.0, ISAttributes.FREEZING_TIME.get(living));
        }
        int ticks = Math.round(seconds * 20.0F * MELT_PER_TICK);
        if (ticks <= 0) {
            return;
        }
        int frozen = entity.getTicksRequiredToFreeze() + ticks;
        if (frozen > entity.getTicksFrozen()) {
            entity.setTicksFrozen(frozen);
        }
        entity.clearFire();
    }

    @Override
    public MapCodec<FreezeEffect> codec() {
        return CODEC;
    }
}
