package com.impactslash.damage;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * Runs at the end of vanilla's enchantment step ({@code LivingEntity#getDamageAfterMagicAbsorb}), after
 * armor, Resistance and protection enchantments.
 */
public final class DamageRework {
    private DamageRework() {
    }

    public static float modifyDamage(LivingEntity entity, DamageSource source, float amount) {
        if (amount <= 0.0F || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return amount;
        }
        DamageCategory category = DamageClassifier.classify(source);

        // The warden's sonic boom skips enchantments entirely in vanilla. Magic Protection is meant to
        // cover all magic damage, so apply protection enchantments to it here instead.
        if (category == DamageCategory.MAGIC && source.is(DamageTypeTags.BYPASSES_ENCHANTMENTS)
                && entity.level() instanceof ServerLevel level) {
            float protection = EnchantmentHelper.getDamageProtection(level, entity, source);
            if (protection > 0.0F) {
                amount = CombatRules.getDamageAfterMagicAbsorb(amount, protection);
            }
        }

        double resistance = DamageResistance.get(entity, category);
        if (resistance != 0.0) {
            amount = (float) (amount * (1.0 - resistance));
        }
        return Math.max(amount, 0.0F);
    }
}
