package com.impactslash.mixin;

import com.impactslash.damage.ShieldBreaking;
import com.impactslash.enchantment.MagicProtection;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Damage itself is hooked per loader (NeoForge ignores the return value of vanilla's damage steps and
 * tracks damage in its own container), so this handles effects and shield breaking.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    /** Heavy Impact weapons and Better Combat axe slams break shields; see ShieldBreaking. */
    @Inject(method = "canDisableShield", at = @At("RETURN"), cancellable = true)
    private void impactslash$heavyHitsDisableShields(CallbackInfoReturnable<Boolean> cir) {
        boolean vanilla = cir.getReturnValueZ();
        boolean decided = ShieldBreaking.canDisableShield((LivingEntity) (Object) this, vanilla);
        if (decided != vanilla) {
            cir.setReturnValue(decided);
        }
    }

    /** Magic Protection halves harmful effects. */
    @ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"), argsOnly = true)
    private MobEffectInstance impactslash$shortenHarmfulEffect(MobEffectInstance instance) {
        return MagicProtection.adjustIncomingEffect((LivingEntity) (Object) this, instance);
    }
}
