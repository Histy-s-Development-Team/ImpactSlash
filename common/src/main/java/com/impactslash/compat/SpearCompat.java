package com.impactslash.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Spears from a backport of 1.21.11 ("Mounts of Mayhem"). Two mods provide them, with the same item ids
 * ({@code minecraft:*_spear}, {@code #minecraft:spears}) and the same 1.21.11 code:
 * <ul>
 *     <li><b>VanillaBackport 1.2.2 or newer</b>, preferred.</li>
 *     <li><b>Barched</b>, the fallback when VanillaBackport is older (its addons may pin an old version)
 *     or missing.</li>
 * </ul>
 * Version-independent parts are plain data and work with either mod (or a future vanilla): spear items
 * are {@code #impactslash:puncture_weapons}, and Barched's {@code minecraft:spear} damage type is melee.
 * <p>
 * This class handles the charge (holding use while moving): while the active provider's
 * {@code KineticWeapon#damageEntities} runs, hits from that entity are charge hits, and a mounted
 * charge is Impact (see {@link #isMountedCharge}).
 */
public final class SpearCompat {
    public static final String VANILLA_BACKPORT = "vanillabackport";
    public static final String BARCHED = "barched";
    /** The first VanillaBackport version whose spears this integrates with. */
    public static final String VANILLA_BACKPORT_MIN = "1.2.2";

    public enum Provider { NONE, VANILLA_BACKPORT, BARCHED }

    private static Provider provider = Provider.NONE;
    /** The entity whose charge is being resolved on this thread, if any. Charges resolve synchronously. */
    private static final ThreadLocal<LivingEntity> CHARGER = new ThreadLocal<>();
    /** How many charges the hooks have seen. Lets game tests confirm the hook is wired to the real mod. */
    private static int chargesSeen;

    private SpearCompat() {
    }

    public static Provider provider() {
        return provider;
    }

    static void setProvider(Provider active) {
        provider = active;
    }

    public static int chargesSeen() {
        return chargesSeen;
    }

    /** Called by the provider hooks when a charge starts resolving its hits. Ignored for an inactive provider. */
    public static void beginCharge(Provider from, LivingEntity charger) {
        if (from == provider) {
            CHARGER.set(charger);
            chargesSeen++;
        }
    }

    public static void endCharge(Provider from) {
        if (from == provider) {
            CHARGER.remove();
        }
    }

    /** Whether this attacker's current hit is part of a charge made while riding something. */
    public static boolean isMountedCharge(@Nullable Entity attacker) {
        LivingEntity charger = CHARGER.get();
        return charger != null && charger == attacker && charger.isPassenger();
    }
}
