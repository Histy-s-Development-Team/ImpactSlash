package com.impactslash.damage;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Decides whether a melee hit that a player blocks with a shield disables the shield, as vanilla axes do
 * (5 seconds of shield cooldown). Hooked into {@code LivingEntity#canDisableShield}, which vanilla asks
 * the attacker whenever a shield blocks a melee hit.
 * <ul>
 *     <li>Vanilla: axes (on NeoForge, any item with the shield-disable ability).</li>
 *     <li>Heavy Impact weapons: the hit is Impact and the weapon's attack damage is above
 *     {@link #HEAVY_IMPACT_DAMAGE}.</li>
 *     <li>Anything in {@code #impactslash:disables_shields}.</li>
 *     <li>With Better Combat, shield breakers that have an overhead slam (axes get one, see
 *     {@link com.impactslash.compat.BetterCombatCompat}) only break shields with that slam.</li>
 * </ul>
 */
public final class ShieldBreaking {
    /** A weapon dealing Impact damage breaks shields when its attack damage is above this. */
    public static final double HEAVY_IMPACT_DAMAGE = 8.0;
    /** Players' base attack damage, which weapon tooltips add to the weapon's bonus. */
    private static final double PLAYER_BASE_DAMAGE = 1.0;

    private ShieldBreaking() {
    }

    public static boolean canDisableShield(LivingEntity attacker, boolean vanilla) {
        MeleeOverride override = DamageClassifier.meleeOverride();
        if (override != null) {
            Boolean decided = override.canDisableShield(attacker, vanilla);
            if (decided != null) {
                return decided || isHeavyImpact(attacker);
            }
        }
        return vanilla || attacker.getMainHandItem().is(ISTags.DISABLES_SHIELDS) || isHeavyImpact(attacker);
    }

    /** Whether the attacker's next melee hit is Impact from a weapon above {@link #HEAVY_IMPACT_DAMAGE}. */
    public static boolean isHeavyImpact(LivingEntity attacker) {
        ItemStack weapon = attacker.getMainHandItem();
        if (weapon.isEmpty() || weaponDamage(weapon) <= HEAVY_IMPACT_DAMAGE) {
            return false;
        }
        DamageSource hit = attacker instanceof Player player
                ? attacker.damageSources().playerAttack(player)
                : attacker.damageSources().mobAttack(attacker);
        return DamageClassifier.classify(hit) == DamageCategory.IMPACT;
    }

    /**
     * The attack damage a weapon's tooltip shows: the player base plus the weapon's flat attack damage
     * bonuses in the main hand. It ignores who holds it, so a strong mob doesn't make a light weapon heavy.
     */
    public static double weaponDamage(ItemStack weapon) {
        double[] damage = {PLAYER_BASE_DAMAGE};
        weapon.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.is(Attributes.ATTACK_DAMAGE) && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                damage[0] += modifier.amount();
            }
        });
        return damage[0];
    }
}
