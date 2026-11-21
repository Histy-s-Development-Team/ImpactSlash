package com.impactslash.damage;

/**
 * Added to arrows and tridents. Holds the Void damage the projectile deals on a hit, worked out when it
 * was shot (see {@link VoidStrike#onProjectileCreated}).
 */
public interface VoidProjectile {
    float impactslash$getVoidDamage();

    void impactslash$setVoidDamage(float damage);

    /** 0 to 1: how hard the projectile was shot compared to a full draw. */
    float impactslash$getDrawFactor();

    void impactslash$setDrawFactor(float factor);
}
