package com.impactslash;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Impact Slash reworks damage types. Every physical damage source becomes Impact, Puncture or Slash
 * (see {@link com.impactslash.damage.DamageClassifier}), Protection becomes Physical Protection, and
 * Magic Protection covers magic damage and shortens harmful effects.
 * <p>
 * Most of the rework is data: damage type, item and entity tags under {@code data/impactslash/tags},
 * and enchantments under {@code data/*}/enchantment. The code here classifies damage, applies the
 * per-category resistance attributes and handles what enchantment data can't express.
 */
public final class ImpactSlash {
    public static final String MOD_ID = "impactslash";
    public static final Logger LOGGER = LoggerFactory.getLogger("Impact Slash");

    private ImpactSlash() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
