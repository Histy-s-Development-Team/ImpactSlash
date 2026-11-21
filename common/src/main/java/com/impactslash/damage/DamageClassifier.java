package com.impactslash.damage;

import com.impactslash.compat.SpearCompat;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import org.jetbrains.annotations.Nullable;

/**
 * Works out which {@link DamageCategory} a damage source belongs to.
 * <ol>
 *     <li>Damage types tagged {@code impactslash:is_explosive} (fireworks) are always Explosive.</li>
 *     <li>Damage types tagged {@code impactslash:is_magic}, {@code is_frost}, {@code is_lightning},
 *     {@code is_void}, {@code is_slash}, {@code is_puncture} or {@code is_impact} always use that
 *     category, checked in that order.</li>
 *     <li>Mounted spear charges are Impact (see {@link com.impactslash.compat.SpearCompat}).</li>
 *     <li>Melee hits driven by a combat mod (see {@link MeleeOverride}; Better Combat) use that mod's answer.</li>
 *     <li>Other melee damage types ({@code impactslash:is_melee}) use the weapon's category from the
 *     {@code impactslash:*_weapons} item tags.</li>
 *     <li>Failing that, the attacker's category from the {@code impactslash:*_attackers} entity tags
 *     (wolves bite, cats claw).</li>
 *     <li>Anything else melee is Impact: a punch.</li>
 * </ol>
 * Other damage is {@link DamageCategory#OTHER}.
 */
public final class DamageClassifier {
    @Nullable
    private static MeleeOverride meleeOverride;

    private DamageClassifier() {
    }

    public static void setMeleeOverride(@Nullable MeleeOverride override) {
        meleeOverride = override;
    }

    @Nullable
    public static MeleeOverride meleeOverride() {
        return meleeOverride;
    }

    public static DamageCategory classify(DamageSource source) {
        if (source.is(ISTags.IS_EXPLOSIVE)) {
            return DamageCategory.EXPLOSIVE;
        }
        if (source.is(ISTags.IS_MAGIC)) {
            return DamageCategory.MAGIC;
        }
        if (source.is(ISTags.IS_FROST)) {
            return DamageCategory.FROST;
        }
        if (source.is(ISTags.IS_LIGHTNING)) {
            return DamageCategory.LIGHTNING;
        }
        if (source.is(ISTags.IS_VOID)) {
            return DamageCategory.VOID;
        }
        if (source.is(ISTags.IS_SLASH)) {
            return DamageCategory.SLASH;
        }
        if (source.is(ISTags.IS_PUNCTURE)) {
            return DamageCategory.PUNCTURE;
        }
        if (source.is(ISTags.IS_IMPACT)) {
            return DamageCategory.IMPACT;
        }
        if (source.is(ISTags.IS_MELEE)) {
            // The rider's speed and the mount's weight are behind the point: blunt force.
            if (SpearCompat.isMountedCharge(source.getEntity())) {
                return DamageCategory.IMPACT;
            }
            if (meleeOverride != null) {
                DamageCategory overridden = meleeOverride.classifyMelee(source);
                if (overridden != null) {
                    return overridden;
                }
            }
            DamageCategory weapon = ofWeapon(source.getWeaponItem());
            if (weapon != null) {
                return weapon;
            }
            DamageCategory attacker = ofAttacker(source.getDirectEntity());
            return attacker != null ? attacker : DamageCategory.IMPACT;
        }
        return DamageCategory.OTHER;
    }

    /** The category of a melee weapon, or null if it isn't in any weapon tag. */
    @Nullable
    public static DamageCategory ofWeapon(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        if (stack.is(ISTags.SLASH_WEAPONS)) {
            return DamageCategory.SLASH;
        }
        if (stack.is(ISTags.PUNCTURE_WEAPONS)) {
            return DamageCategory.PUNCTURE;
        }
        if (stack.is(ISTags.IMPACT_WEAPONS)) {
            return DamageCategory.IMPACT;
        }
        return null;
    }

    /**
     * What a ranged weapon's shots deal: Explosive while it's loaded with {@code #impactslash:explosive_ammo}
     * (a crossbow with a firework), Puncture for other {@code #impactslash:puncture_ranged_weapons}, else null.
     */
    @Nullable
    public static DamageCategory ofRangedWeapon(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        ChargedProjectiles charged = stack.get(DataComponents.CHARGED_PROJECTILES);
        if (charged != null && charged.getItems().stream().anyMatch(ammo -> ammo.is(ISTags.EXPLOSIVE_AMMO))) {
            return DamageCategory.EXPLOSIVE;
        }
        return stack.is(ISTags.PUNCTURE_RANGED_WEAPONS) ? DamageCategory.PUNCTURE : null;
    }

    @Nullable
    private static DamageCategory ofAttacker(@Nullable Entity attacker) {
        if (attacker == null) {
            return null;
        }
        if (attacker.getType().is(ISTags.SLASH_ATTACKERS)) {
            return DamageCategory.SLASH;
        }
        if (attacker.getType().is(ISTags.PUNCTURE_ATTACKERS)) {
            return DamageCategory.PUNCTURE;
        }
        if (attacker.getType().is(ISTags.IMPACT_ATTACKERS)) {
            return DamageCategory.IMPACT;
        }
        return null;
    }
}
