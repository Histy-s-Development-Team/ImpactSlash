package com.impactslash.damage;

import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/** Maps damage categories to their resistance attributes. Lightning deliberately has none. */
public final class DamageResistance {
    private DamageResistance() {
    }

    @Nullable
    public static ISAttributes.Entry attributeFor(DamageCategory category) {
        return switch (category) {
            case IMPACT -> ISAttributes.IMPACT_RESISTANCE;
            case PUNCTURE -> ISAttributes.PUNCTURE_RESISTANCE;
            case SLASH -> ISAttributes.SLASH_RESISTANCE;
            case MAGIC -> ISAttributes.MAGIC_RESISTANCE;
            case FROST -> ISAttributes.FROST_RESISTANCE;
            case VOID -> ISAttributes.VOID_RESISTANCE;
            case EXPLOSIVE -> ISAttributes.EXPLOSIVE_RESISTANCE;
            case LIGHTNING, OTHER -> null;
        };
    }

    /** The entity's resistance to a category, 0 if it has none. */
    public static double get(LivingEntity entity, DamageCategory category) {
        ISAttributes.Entry attribute = attributeFor(category);
        return attribute == null ? 0.0 : attribute.get(entity);
    }
}
