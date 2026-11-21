package com.impactslash.compat.mixin;

import com.impactslash.compat.SpearCompat;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Barched's spear charge: the fallback spear provider. Targeted by class and method name only. */
@Mixin(targets = "zzik2.barched.minecraft.world.item.component.KineticWeapon", remap = false)
public abstract class BarchedKineticWeaponMixin {
    @Inject(method = "damageEntities", at = @At("HEAD"))
    private void impactslash$beginCharge(ItemStack stack, int remainingUseTicks, LivingEntity charger,
                                         EquipmentSlot slot, CallbackInfo ci) {
        SpearCompat.beginCharge(SpearCompat.Provider.BARCHED, charger);
    }

    @Inject(method = "damageEntities", at = @At("RETURN"))
    private void impactslash$endCharge(ItemStack stack, int remainingUseTicks, LivingEntity charger,
                                       EquipmentSlot slot, CallbackInfo ci) {
        SpearCompat.endCharge(SpearCompat.Provider.BARCHED);
    }
}
