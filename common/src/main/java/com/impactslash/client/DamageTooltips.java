package com.impactslash.client;

import com.impactslash.damage.DamageCategory;
import com.impactslash.damage.DamageClassifier;
import com.impactslash.damage.ISTags;
import com.impactslash.damage.MeleeOverride;
import com.impactslash.compat.SpearCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Adds a "Slash Damage" style line under the name of weapons. With Better Combat, a weapon whose combo
 * mixes categories lists them in order: "Slash / Puncture Damage".
 */
public final class DamageTooltips {
    private DamageTooltips() {
    }

    public static void append(ItemStack stack, List<Component> lines) {
        if (lines.isEmpty()) {
            return;
        }
        // Ranged first: a crossbow loaded with a firework shows Explosive.
        DamageCategory ranged = DamageClassifier.ofRangedWeapon(stack);
        List<DamageCategory> categories = ranged != null ? List.of(ranged) : meleeCategories(stack);
        if (categories == null || categories.isEmpty()) {
            return;
        }
        MutableComponent names = Component.empty();
        for (int i = 0; i < categories.size(); i++) {
            if (i > 0) {
                names.append(Component.literal(" / ").withStyle(categories.get(0).color()));
            }
            names.append(categories.get(i).displayName());
        }
        lines.add(1, Component.translatable("tooltip.impactslash.damage_type", names)
                .withStyle(categories.get(0).color()));
        if (stack.is(ISTags.SPEARS) && SpearCompat.provider() != SpearCompat.Provider.NONE) {
            lines.add(2, Component.translatable("tooltip.impactslash.mounted_charge", DamageCategory.IMPACT.displayName())
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static List<DamageCategory> meleeCategories(ItemStack stack) {
        MeleeOverride override = DamageClassifier.meleeOverride();
        if (override != null) {
            List<DamageCategory> fromCombatMod = override.weaponCategories(stack);
            if (fromCombatMod != null && !fromCombatMod.isEmpty()) {
                return fromCombatMod;
            }
        }
        DamageCategory weapon = DamageClassifier.ofWeapon(stack);
        return weapon == null ? null : List.of(weapon);
    }
}
