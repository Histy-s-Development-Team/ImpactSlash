package com.impactslash.fabric.mixin;

import com.impactslash.damage.DamageRework;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies the damage rework after armor and enchantments, before absorption. NeoForge uses LivingDamageEvent.Pre instead. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {
    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"), cancellable = true)
    private void impactslash$reworkDamage(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        float original = cir.getReturnValueF();
        float modified = DamageRework.modifyDamage((LivingEntity) (Object) this, source, original);
        if (modified != original) {
            cir.setReturnValue(modified);
        }
    }
}
