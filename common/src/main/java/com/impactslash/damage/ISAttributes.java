package com.impactslash.damage;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

import java.util.List;

/**
 * The mod's attributes, on every living entity. Each loader registers {@link #ALL} and fills in the holders.
 * <p>
 * Resistances are the fraction of that category's damage blocked after armor and enchantments: 0.25
 * takes 25% less, -0.5 takes 50% more. They default to 0, so nothing changes until gear, effects,
 * other mods or {@code /attribute} set them, e.g. {@code /attribute @s impactslash:void_resistance base set 0.3}.
 */
public final class ISAttributes {
    public static final Entry IMPACT_RESISTANCE = resistance("impact_resistance");
    public static final Entry PUNCTURE_RESISTANCE = resistance("puncture_resistance");
    public static final Entry SLASH_RESISTANCE = resistance("slash_resistance");
    public static final Entry MAGIC_RESISTANCE = resistance("magic_resistance");
    public static final Entry FROST_RESISTANCE = resistance("frost_resistance");
    public static final Entry VOID_RESISTANCE = resistance("void_resistance");
    public static final Entry EXPLOSIVE_RESISTANCE = resistance("explosive_resistance");
    /** Extra Void damage dealt by each melee hit, and by arrows and tridents (see {@link VoidStrike}). */
    public static final Entry VOID_DAMAGE = new Entry("void_damage", 0.0, 0.0, 1024.0);
    /** Multiplies how long Frost Aspect and Frostbite freeze this entity. Frost Protection lowers it, like Fire Protection lowers burning time. */
    public static final Entry FREEZING_TIME = new Entry("freezing_time", 1.0, 0.0, 1024.0);

    public static final List<Entry> ALL = List.of(IMPACT_RESISTANCE, PUNCTURE_RESISTANCE, SLASH_RESISTANCE,
            MAGIC_RESISTANCE, FROST_RESISTANCE, VOID_RESISTANCE, EXPLOSIVE_RESISTANCE, VOID_DAMAGE, FREEZING_TIME);

    private ISAttributes() {
    }

    private static Entry resistance(String name) {
        return new Entry(name, 0.0, -1.0, 1.0);
    }

    public static final class Entry {
        public final String name;
        public final double defaultValue;
        private final double min;
        private final double max;
        /** Set by the loader when it registers the attribute. */
        public Holder<Attribute> holder;

        Entry(String name, double defaultValue, double min, double max) {
            this.name = name;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
        }

        public Attribute create() {
            return new RangedAttribute("attribute.name.impactslash." + name, defaultValue, min, max).setSyncable(true);
        }

        /** The entity's value, or the default if the attribute isn't registered or attached. */
        public double get(LivingEntity entity) {
            if (holder == null) {
                return defaultValue;
            }
            AttributeInstance instance = entity.getAttribute(holder);
            return instance == null ? defaultValue : instance.getValue();
        }
    }
}
