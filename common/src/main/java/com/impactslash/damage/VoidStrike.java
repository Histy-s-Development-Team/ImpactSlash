package com.impactslash.damage;

import com.impactslash.mixin.LivingEntityAccessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Void damage from gear. Anything with the {@code impactslash:void_damage} attribute (a sword, a bow, a
 * ring from another mod) adds a separate hit of {@code impactslash:void} damage after each attack.
 * <ul>
 *     <li>Melee, including sweeps: the attacker's current {@code void_damage}.</li>
 *     <li>Arrows: the shooter's {@code void_damage} when shot, scaled by Ranged Weapon API's damage
 *     multiplier and by how far the bow was drawn (see {@link RangedScaling}).</li>
 *     <li>Tridents: the thrower's {@code void_damage} when thrown.</li>
 * </ul>
 * The Void hit doesn't use up the target's damage immunity, so it never eats into the next attack.
 */
public final class VoidStrike {
    private VoidStrike() {
    }

    /** Called after vanilla's post-attack enchantment effects, for every melee, arrow and trident hit. */
    public static void afterHit(ServerLevel level, Entity target, DamageSource source) {
        if (source.is(ISTags.IS_VOID) || !(source.getEntity() instanceof LivingEntity attacker) || !target.isAlive()) {
            return;
        }
        Entity direct = source.getDirectEntity();
        float amount;
        if (direct instanceof VoidProjectile projectile) {
            amount = projectile.impactslash$getVoidDamage() * projectile.impactslash$getDrawFactor();
        } else if (direct == attacker) {
            amount = (float) ISAttributes.VOID_DAMAGE.get(attacker);
        } else {
            return;
        }
        if (amount <= 0.0F) {
            return;
        }
        DamageSource voidSource = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(ISTags.VOID_DAMAGE_TYPE), direct, attacker);
        if (target instanceof LivingEntity living) {
            int invulnerableTime = living.invulnerableTime;
            float lastHurt = ((LivingEntityAccessor) living).impactslash$getLastHurt();
            living.invulnerableTime = 0;
            living.hurt(voidSource, amount);
            living.invulnerableTime = invulnerableTime;
            ((LivingEntityAccessor) living).impactslash$setLastHurt(lastHurt);
        } else {
            target.hurt(voidSource, amount);
        }
    }

    /** Called when an arrow or trident is created with an owner, while the owner still holds the weapon. */
    public static void onProjectileCreated(AbstractArrow projectile, LivingEntity owner, @Nullable ItemStack weapon) {
        double voidDamage = ISAttributes.VOID_DAMAGE.get(owner);
        if (voidDamage <= 0.0) {
            return;
        }
        ((VoidProjectile) projectile).impactslash$setVoidDamage(
                (float) (voidDamage * RangedScaling.damageMultiplier(owner, weapon)));
    }

    /** Called when an arrow is shot. Tridents always count as fully thrown. */
    public static void onShot(AbstractArrow projectile, float velocity) {
        // ThrownTrident reports itself as its weapon; a throw is always full strength.
        if (!(projectile instanceof ThrownTrident) && projectile.getWeaponItem() != null) {
            ((VoidProjectile) projectile).impactslash$setDrawFactor(
                    RangedScaling.drawFactor(projectile.getWeaponItem(), velocity));
        }
    }
}
