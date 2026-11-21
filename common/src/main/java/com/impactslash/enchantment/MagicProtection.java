package com.impactslash.enchantment;

import com.impactslash.ImpactSlash;
import com.impactslash.mixin.MobEffectInstanceAccessor;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.Optional;

/**
 * Magic Protection's damage reduction is plain enchantment data
 * ({@code data/impactslash/enchantment/magic_protection.json}). This handles its other effect: while
 * any worn piece has it, harmful effects last half as long.
 */
public final class MagicProtection {
    public static final ResourceKey<Enchantment> KEY = ResourceKey.create(Registries.ENCHANTMENT,
            ImpactSlash.id("magic_protection"));

    private MagicProtection() {
    }

    public static boolean isWorn(LivingEntity entity) {
        Optional<Holder.Reference<Enchantment>> holder = entity.level().registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT).getHolder(KEY);
        return holder.isPresent() && EnchantmentHelper.getEnchantmentLevel(holder.get(), entity) > 0;
    }

    /** Called as an effect is applied. Returns the effect to apply instead, halved if it's harmful and the entity is protected. */
    public static MobEffectInstance adjustIncomingEffect(LivingEntity entity, MobEffectInstance instance) {
        if (instance == null || entity.level().isClientSide()) {
            return instance;
        }
        if (instance.getEffect().value().getCategory() != MobEffectCategory.HARMFUL
                || instance.isInfiniteDuration() || instance.getDuration() <= 1 || !isWorn(entity)) {
            return instance;
        }
        // Copy rather than edit: the caller may reuse the instance, e.g. for every entity in a splash.
        MobEffectInstance halved = new MobEffectInstance(instance);
        ((MobEffectInstanceAccessor) halved).impactslash$setDuration(Math.max(1, instance.getDuration() / 2));
        return halved;
    }
}
