package com.impactslash.damage;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** The category a damage source falls into. Impact, Puncture and Slash together make up physical damage. */
public enum DamageCategory {
    /** Blunt force: fists, maces, falls, explosions, crushing. */
    IMPACT("impact", ChatFormatting.GOLD),
    /** Piercing: arrows, tridents, bites, stings, spikes. */
    PUNCTURE("puncture", ChatFormatting.AQUA),
    /** Cutting: swords, axes, claws. */
    SLASH("slash", ChatFormatting.RED),
    /** Potions, withering, dragon breath, sonic booms and other supernatural or obscure damage. */
    MAGIC("magic", ChatFormatting.LIGHT_PURPLE),
    /** Freezing: powder snow, Frost Aspect, Frostbite. Reduced by Frost Protection. */
    FROST("frost", ChatFormatting.BLUE),
    /** Fireworks, always, including ones fired from crossbows. Blast Protection still applies. */
    EXPLOSIVE("explosive", ChatFormatting.DARK_RED),
    /** Lightning strikes. No dedicated protection. */
    LIGHTNING("lightning", ChatFormatting.YELLOW),
    /** The void, and Void damage dealt by gear with the void_damage attribute. */
    VOID("void", ChatFormatting.DARK_PURPLE),
    /** Everything else (fire, drowning, starving). Left to vanilla and its own protections. */
    OTHER("other", ChatFormatting.GRAY);

    private final String name;
    private final ChatFormatting color;

    DamageCategory(String name, ChatFormatting color) {
        this.name = name;
        this.color = color;
    }

    public String getSerializedName() {
        return name;
    }

    public boolean isPhysical() {
        return this == IMPACT || this == PUNCTURE || this == SLASH;
    }

    public ChatFormatting color() {
        return color;
    }

    public Component displayName() {
        return Component.translatable("damage_category.impactslash." + name).withStyle(color);
    }
}
