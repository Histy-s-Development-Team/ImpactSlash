package com.impactslash.fabric.mixin;

import com.impactslash.damage.ISAttributes;
import com.impactslash.fabric.FabricAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fabric has no API for adding attributes to existing entity types, so add them to every living entity's base builder. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityAttributesMixin {
    @Inject(method = "createLivingAttributes", at = @At("RETURN"))
    private static void impactslash$addAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        FabricAttributes.init();
        for (ISAttributes.Entry entry : ISAttributes.ALL) {
            cir.getReturnValue().add(entry.holder);
        }
    }
}
