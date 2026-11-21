package com.impactslash.gametest;

import com.impactslash.compat.SpearCompat;
import com.impactslash.damage.DamageCategory;
import com.impactslash.damage.DamageClassifier;
import com.impactslash.damage.ISTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Spear checks. The run's build sets {@code impactslash.test.spearProvider} to the provider it expects
 * from the mods it loaded (see spear_mod in gradle.properties).
 */
final class SpearTests {
    private static final BlockPos SPAWN = new BlockPos(1, 1, 1);

    private SpearTests() {
    }

    static void run(GameTestHelper helper) {
        String expected = System.getProperty("impactslash.test.spearProvider", "");
        SpearCompat.Provider provider = SpearCompat.provider();
        if (!expected.isEmpty() && !provider.name().equals(expected)) {
            throw new GameTestAssertException("spear provider: expected " + expected + ", got " + provider);
        }
        Optional<Item> spearItem = BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace("iron_spear"));
        if (spearItem.isEmpty()) {
            // No spear mod with spears in this run.
            helper.succeed();
            return;
        }

        // Data: spears are Puncture with any provider, even an unsupported one.
        ItemStack spear = new ItemStack(spearItem.get());
        if (!spear.is(ISTags.SPEARS) || DamageClassifier.ofWeapon(spear) != DamageCategory.PUNCTURE) {
            throw new GameTestAssertException("iron spear should be a #minecraft:spears Puncture weapon");
        }
        Mob footman = spearman(helper);
        expect(DamageCategory.PUNCTURE, footman, "spear jab");
        if (provider == SpearCompat.Provider.NONE) {
            helper.succeed();
            return;
        }

        // The charge hook is wired to the real mod: drive its charge code once.
        Mob rider = spearman(helper);
        Horse horse = helper.spawnWithNoFreeWill(EntityType.HORSE, SPAWN);
        rider.startRiding(horse, true);
        int before = SpearCompat.chargesSeen();
        if (provider == SpearCompat.Provider.VANILLA_BACKPORT) {
            VanillaBackportSpears.charge(rider.getMainHandItem(), rider);
        } else {
            BarchedSpears.charge(rider.getMainHandItem(), rider);
        }
        if (SpearCompat.chargesSeen() == before) {
            throw new GameTestAssertException(provider + "'s charge code ran without the hook seeing it");
        }

        // Hits during a charge: Impact when mounted, Puncture on foot.
        SpearCompat.beginCharge(provider, rider);
        try {
            expect(DamageCategory.IMPACT, rider, "mounted charge");
            expect(DamageCategory.PUNCTURE, footman, "someone else's hit during a charge");
        } finally {
            SpearCompat.endCharge(provider);
        }
        SpearCompat.beginCharge(provider, footman);
        try {
            expect(DamageCategory.PUNCTURE, footman, "charge on foot");
        } finally {
            SpearCompat.endCharge(provider);
        }
        expect(DamageCategory.PUNCTURE, rider, "mounted jab, after the charge");
        helper.succeed();
    }

    private static Mob spearman(GameTestHelper helper) {
        Mob mob = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        mob.setItemSlot(EquipmentSlot.MAINHAND,
                new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace("iron_spear"))));
        return mob;
    }

    private static void expect(DamageCategory expected, Mob attacker, String what) {
        DamageCategory actual = DamageClassifier.classify(attacker.damageSources().mobAttack(attacker));
        if (actual != expected) {
            throw new GameTestAssertException(what + ": expected " + expected + ", got " + actual);
        }
    }

    /** Only loaded when VanillaBackport 1.2.2+ is the provider. */
    private static final class VanillaBackportSpears {
        static void charge(ItemStack spear, Mob rider) {
            var kinetic = com.blackgear.vanillabackport.common.level.components.KineticWeapon.get(spear);
            if (kinetic == null) {
                throw new GameTestAssertException("VanillaBackport's iron spear has no kinetic weapon component");
            }
            kinetic.damageEntities(spear, 0, rider, EquipmentSlot.MAINHAND);
        }
    }

    /** Only loaded when Barched is the provider. */
    private static final class BarchedSpears {
        static void charge(ItemStack spear, Mob rider) {
            var kinetic = spear.get(zzik2.barched.Barched.DataComponents.KINETIC_WEAPON);
            if (kinetic == null) {
                throw new GameTestAssertException("Barched's iron spear has no kinetic weapon component");
            }
            kinetic.damageEntities(spear, 0, rider, EquipmentSlot.MAINHAND);
        }
    }
}
