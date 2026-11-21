package com.impactslash.damage;

import net.fabric_extras.ranged_weapon.api.EntityAttributes_RangedWeapon;
import net.fabric_extras.ranged_weapon.api.RangedWeaponProperties;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Ties ranged bonuses to Ranged Weapon API's damage model, so anything that raises a bow's
 * {@code ranged_weapon:damage} (Power, stronger bows, the Ranged Damage effect) raises its Void damage by
 * the same proportion, and a half-drawn shot deals less.
 */
public final class RangedScaling {
    /** Vanilla full-draw arrow speed, for weapons without Ranged Weapon API properties. */
    private static final double DEFAULT_VELOCITY = 3.0;

    private RangedScaling() {
    }

    /**
     * The shooter's ranged damage relative to the weapon's baseline: 1 for a plain bow, 1.4 with Power V.
     * 1 if the weapon isn't a Ranged Weapon API weapon.
     */
    public static double damageMultiplier(LivingEntity shooter, @Nullable ItemStack weapon) {
        if (weapon == null || weapon.isEmpty()) {
            return 1.0;
        }
        RangedWeaponProperties properties = RangedWeaponProperties.get(weapon);
        Holder<Attribute> damage = EntityAttributes_RangedWeapon.DAMAGE.entry;
        if (properties == null || damage == null) {
            return 1.0;
        }
        AttributeInstance instance = shooter.getAttribute(damage);
        double baseline = properties.damageBaseline(weapon.getItem());
        // A bow held in the off hand doesn't apply its damage attribute; don't zero out the bonus for it.
        if (instance == null || instance.getValue() <= 0.0 || baseline <= 0.0) {
            return 1.0;
        }
        return instance.getValue() / baseline;
    }

    /** How hard a shot was compared to a full draw of this weapon, from 0 to 1. */
    public static float drawFactor(@Nullable ItemStack weapon, float velocity) {
        double full = DEFAULT_VELOCITY;
        if (weapon != null && !weapon.isEmpty()) {
            RangedWeaponProperties properties = RangedWeaponProperties.get(weapon);
            if (properties != null) {
                full = properties.velocityBaseline(weapon.getItem());
            }
        }
        if (full <= 0.0) {
            return 1.0F;
        }
        return (float) Math.max(0.0, Math.min(1.0, velocity / full));
    }
}
