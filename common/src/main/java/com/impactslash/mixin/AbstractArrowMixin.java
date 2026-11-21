package com.impactslash.mixin;

import com.impactslash.damage.VoidProjectile;
import com.impactslash.damage.VoidStrike;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Carries Void damage on arrows and tridents from the shot to the hit. */
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin implements VoidProjectile {
    @Unique
    private static final String VOID_DAMAGE_TAG = "impactslash:void_damage";
    @Unique
    private static final String DRAW_FACTOR_TAG = "impactslash:draw_factor";

    @Unique
    private float impactslash$voidDamage;
    @Unique
    private float impactslash$drawFactor = 1.0F;

    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("RETURN"))
    private void impactslash$snapshotVoidDamage(EntityType<? extends AbstractArrow> type, LivingEntity owner, Level level,
                                                ItemStack pickup, ItemStack weapon, CallbackInfo ci) {
        if (!level.isClientSide()) {
            VoidStrike.onProjectileCreated((AbstractArrow) (Object) this, owner, weapon);
        }
    }

    @Inject(method = "shoot", at = @At("TAIL"))
    private void impactslash$recordDraw(double x, double y, double z, float velocity, float inaccuracy, CallbackInfo ci) {
        VoidStrike.onShot((AbstractArrow) (Object) this, velocity);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void impactslash$save(CompoundTag tag, CallbackInfo ci) {
        if (impactslash$voidDamage > 0.0F) {
            tag.putFloat(VOID_DAMAGE_TAG, impactslash$voidDamage);
            tag.putFloat(DRAW_FACTOR_TAG, impactslash$drawFactor);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void impactslash$load(CompoundTag tag, CallbackInfo ci) {
        impactslash$voidDamage = tag.getFloat(VOID_DAMAGE_TAG);
        impactslash$drawFactor = tag.contains(DRAW_FACTOR_TAG) ? tag.getFloat(DRAW_FACTOR_TAG) : 1.0F;
    }

    @Override
    public float impactslash$getVoidDamage() {
        return impactslash$voidDamage;
    }

    @Override
    public void impactslash$setVoidDamage(float damage) {
        impactslash$voidDamage = damage;
    }

    @Override
    public float impactslash$getDrawFactor() {
        return impactslash$drawFactor;
    }

    @Override
    public void impactslash$setDrawFactor(float factor) {
        impactslash$drawFactor = factor;
    }
}
