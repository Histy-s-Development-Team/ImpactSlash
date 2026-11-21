package com.impactslash.damage;

import com.impactslash.ImpactSlash;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

/** Tags and keys that drive damage classification. Datapacks and other mods can add to any of the tags. */
public final class ISTags {
    /** The mod's own damage type: Void damage dealt by gear (see {@link VoidStrike}). */
    public static final ResourceKey<DamageType> VOID_DAMAGE_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE,
            ImpactSlash.id("void"));

    // Damage types that always fall into one category.
    public static final TagKey<DamageType> IS_IMPACT = damage("is_impact");
    public static final TagKey<DamageType> IS_PUNCTURE = damage("is_puncture");
    public static final TagKey<DamageType> IS_SLASH = damage("is_slash");
    /** Checked before every other category, so these are Explosive no matter what else tags them. */
    public static final TagKey<DamageType> IS_EXPLOSIVE = damage("is_explosive");
    public static final TagKey<DamageType> IS_MAGIC = damage("is_magic");
    public static final TagKey<DamageType> IS_FROST = damage("is_frost");
    public static final TagKey<DamageType> IS_LIGHTNING = damage("is_lightning");
    public static final TagKey<DamageType> IS_VOID = damage("is_void");
    /** Melee damage types, whose category depends on the weapon or, unarmed, the attacker. */
    public static final TagKey<DamageType> IS_MELEE = damage("is_melee");
    /** Every physical damage type: the impact, puncture, slash and melee tags. Physical Protection checks this tag. */
    public static final TagKey<DamageType> IS_PHYSICAL = damage("is_physical");

    // Weapons, for melee damage.
    public static final TagKey<Item> IMPACT_WEAPONS = item("impact_weapons");
    public static final TagKey<Item> PUNCTURE_WEAPONS = item("puncture_weapons");
    public static final TagKey<Item> SLASH_WEAPONS = item("slash_weapons");
    /** Bows and crossbows. Only used for the tooltip: their arrows are Puncture, but hitting with them is a bonk. */
    public static final TagKey<Item> PUNCTURE_RANGED_WEAPONS = item("puncture_ranged_weapons");
    /** Ammunition that makes a loaded crossbow (or other ranged weapon) deal Explosive damage. */
    public static final TagKey<Item> EXPLOSIVE_AMMO = item("explosive_ammo");
    /** Spears from a 1.21.11 backport (VanillaBackport, Barched), or vanilla once it has them. */
    public static final TagKey<Item> SPEARS = TagKey.create(Registries.ITEM,
            net.minecraft.resources.ResourceLocation.withDefaultNamespace("spears"));
    /** Items that disable shields they hit, like axes. Heavy Impact weapons do this without the tag. */
    public static final TagKey<Item> DISABLES_SHIELDS = item("disables_shields");

    // Unarmed attackers (or ones holding something that isn't a tagged weapon), for melee damage.
    public static final TagKey<EntityType<?>> IMPACT_ATTACKERS = entity("impact_attackers");
    public static final TagKey<EntityType<?>> PUNCTURE_ATTACKERS = entity("puncture_attackers");
    public static final TagKey<EntityType<?>> SLASH_ATTACKERS = entity("slash_attackers");

    private ISTags() {
    }

    private static TagKey<DamageType> damage(String name) {
        return TagKey.create(Registries.DAMAGE_TYPE, ImpactSlash.id(name));
    }

    private static TagKey<Item> item(String name) {
        return TagKey.create(Registries.ITEM, ImpactSlash.id(name));
    }

    private static TagKey<EntityType<?>> entity(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, ImpactSlash.id(name));
    }
}
