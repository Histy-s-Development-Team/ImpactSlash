package com.impactslash.compat;

import com.impactslash.ImpactSlash;
import com.impactslash.damage.DamageClassifier;

import java.util.Optional;
import java.util.function.Function;

/** Turns on compatibility for whichever optional mods are installed. Each loader calls this at startup. */
public final class Compat {
    public static final String BETTER_COMBAT = "bettercombat";

    private Compat() {
    }

    /** @param versionOf the installed version of a mod id, empty if it isn't installed */
    public static void init(Function<String, Optional<String>> versionOf) {
        if (versionOf.apply(BETTER_COMBAT).isPresent()) {
            DamageClassifier.setMeleeOverride(BetterCombatCompat.create());
            ImpactSlash.LOGGER.info("Better Combat found: melee damage types follow each swing");
        }
        SpearCompat.setProvider(chooseSpearProvider(versionOf));
    }

    static SpearCompat.Provider chooseSpearProvider(Function<String, Optional<String>> versionOf) {
        Optional<String> backport = versionOf.apply(SpearCompat.VANILLA_BACKPORT);
        if (backport.isPresent()) {
            if (Versions.atLeast(backport.get(), SpearCompat.VANILLA_BACKPORT_MIN)) {
                ImpactSlash.LOGGER.info("Spears: using VanillaBackport {}", backport.get());
                return SpearCompat.Provider.VANILLA_BACKPORT;
            }
            ImpactSlash.LOGGER.info("Spears: VanillaBackport {} is older than {}, so its spears aren't integrated",
                    backport.get(), SpearCompat.VANILLA_BACKPORT_MIN);
        }
        Optional<String> barched = versionOf.apply(SpearCompat.BARCHED);
        if (barched.isPresent()) {
            ImpactSlash.LOGGER.info("Spears: using Barched {}", barched.get());
            return SpearCompat.Provider.BARCHED;
        }
        return SpearCompat.Provider.NONE;
    }
}
