package com.impactslash.compat.mixin;

import com.impactslash.compat.BetterCombatCompat;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.logic.WeaponRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Every Better Combat attribute lookup goes through here, on client and server: add the axe slam.
 * Targeted by name (both overloads; the slam is only added once) so no Minecraft descriptor needs
 * remapping in production Fabric builds.
 */
@Mixin(value = WeaponRegistry.class, remap = false)
public abstract class WeaponRegistryMixin {
    @Inject(method = "getAttributes*", at = @At("RETURN"), cancellable = true)
    private static void impactslash$addAxeSlam(CallbackInfoReturnable<WeaponAttributes> cir) {
        WeaponAttributes original = cir.getReturnValue();
        WeaponAttributes withSlam = BetterCombatCompat.withSlam(original);
        if (withSlam != original) {
            cir.setReturnValue(withSlam);
        }
    }
}
