package com.impactslash.mixin;

import com.impactslash.damage.VoidStrike;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla runs post-attack effects after every melee, sweep, arrow and trident hit: the one place to add Void damage. */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Inject(method = "doPostAttackEffectsWithItemSource", at = @At("TAIL"))
    private static void impactslash$voidStrike(ServerLevel level, Entity target, DamageSource source, ItemStack itemSource,
                                               CallbackInfo ci) {
        VoidStrike.afterHit(level, target, source);
    }
}
