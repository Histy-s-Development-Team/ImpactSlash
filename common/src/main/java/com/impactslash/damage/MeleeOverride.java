package com.impactslash.damage;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Lets a combat mod decide how the melee hits it drives behave, ahead of the weapon and attacker tags.
 * Installed by {@link com.impactslash.compat.Compat}; see {@link com.impactslash.compat.BetterCombatCompat}.
 */
public interface MeleeOverride {
    /** The category of this melee hit, or null to fall back to the weapon and attacker tags. */
    @Nullable
    DamageCategory classifyMelee(DamageSource source);

    /** The categories this weapon's attacks deal, in combo order without repeats, for its tooltip. Null if this mod doesn't know the weapon. */
    @Nullable
    List<DamageCategory> weaponCategories(ItemStack stack);

    /**
     * Whether the attacker's current swing disables a shield that blocks it, or null to use the normal
     * rules. {@code vanilla} is what vanilla (or NeoForge's item ability) decided. Heavy Impact weapons
     * still break shields whatever this returns.
     */
    @Nullable
    Boolean canDisableShield(LivingEntity attacker, boolean vanilla);
}
