package com.impactslash.neoforge;

import com.impactslash.ImpactSlash;
import com.impactslash.client.DamageTooltips;
import com.impactslash.compat.Compat;
import com.impactslash.damage.DamageRework;
import com.impactslash.damage.ISAttributes;
import com.impactslash.enchantment.FreezeEffect;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(ImpactSlash.MOD_ID)
public class ImpactSlashNeoForge {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, ImpactSlash.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENTITY_EFFECTS =
            DeferredRegister.create(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, ImpactSlash.MOD_ID);

    static {
        for (ISAttributes.Entry entry : ISAttributes.ALL) {
            entry.holder = ATTRIBUTES.register(entry.name, entry::create);
        }
        ENTITY_EFFECTS.register(FreezeEffect.ID.getPath(), () -> FreezeEffect.CODEC);
    }

    public ImpactSlashNeoForge(IEventBus modBus) {
        ATTRIBUTES.register(modBus);
        ENTITY_EFFECTS.register(modBus);
        modBus.addListener(ImpactSlashNeoForge::addAttributes);
        Compat.init(id -> ModList.get().getModContainerById(id)
                .map(mod -> mod.getModInfo().getVersion().toString()));
        // Fires after armor and enchantments, before absorption: the same point the Fabric mixin uses.
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Pre event) -> event.setNewDamage(
                DamageRework.modifyDamage(event.getEntity(), event.getSource(), event.getNewDamage())));
        if (FMLEnvironment.dist.isClient()) {
            NeoForge.EVENT_BUS.addListener((ItemTooltipEvent event) ->
                    DamageTooltips.append(event.getItemStack(), event.getToolTip()));
        }
    }

    /** Every living entity gets the attributes. */
    private static void addAttributes(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            for (ISAttributes.Entry entry : ISAttributes.ALL) {
                if (!event.has(type, entry.holder)) {
                    event.add(type, entry.holder);
                }
            }
        }
    }
}
