package com.impactslash.compat.mixin;

import com.impactslash.compat.SpearCompat;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * VanillaBackport's spear charge. Targeted by class name and method name only: the class is absent
 * before 1.2, and versions before 1.2.2 are ignored at runtime by {@link SpearCompat}.
 */
@Mixin(targets = "com.blackgear.vanillabackport.common.level.components.KineticWeapon", remap = false)
public abstract class VanillaBackportKineticWeaponMixin {
    @Inject(method = "damageEntities", at = @At("HEAD"))
    private void impactslash$beginCharge(ItemStack stack, int remainingUseTicks, LivingEntity charger,
                                         EquipmentSlot slot, CallbackInfo ci) {
        SpearCompat.beginCharge(SpearCompat.Provider.VANILLA_BACKPORT, charger);
    }

    @Inject(method = "damageEntities", at = @At("RETURN"))
    private void impactslash$endCharge(ItemStack stack, int remainingUseTicks, LivingEntity charger,
                                       EquipmentSlot slot, CallbackInfo ci) {
        SpearCompat.endCharge(SpearCompat.Provider.VANILLA_BACKPORT);
    }
}
