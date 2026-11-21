package com.impactslash.fabric;

import com.impactslash.ImpactSlash;
import com.impactslash.damage.ISAttributes;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * Registers the mod's attributes on Fabric. They register when this class first loads, which is
 * whichever comes first: the mod initializer, or vanilla building the default living attributes (see
 * {@link com.impactslash.fabric.mixin.LivingEntityAttributesMixin}).
 */
public final class FabricAttributes {
    static {
        for (ISAttributes.Entry entry : ISAttributes.ALL) {
            entry.holder = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, ImpactSlash.id(entry.name),
                    entry.create());
        }
    }

    private FabricAttributes() {
    }

    /** Forces registration. */
    public static void init() {
    }
}
