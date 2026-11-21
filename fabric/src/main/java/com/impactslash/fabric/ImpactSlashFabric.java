package com.impactslash.fabric;

import com.impactslash.compat.Compat;
import com.impactslash.enchantment.FreezeEffect;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class ImpactSlashFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FabricAttributes.init();
        Registry.register(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, FreezeEffect.ID, FreezeEffect.CODEC);
        Compat.init(id -> FabricLoader.getInstance().getModContainer(id)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString()));
    }
}
