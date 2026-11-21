package com.impactslash.neoforge;

import com.impactslash.ImpactSlash;
import com.impactslash.gametest.DamageReworkTests;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Only registered outside production ({@code gradlew :neoforge:runGameTestServer}). Uses the
 * {@code impactslash:empty} structure (8x5x8 of air, like Fabric's empty template), since NeoForge has no empty template of its own.
 */
@GameTestHolder(ImpactSlash.MOD_ID)
@PrefixGameTestTemplate(false)
public class ImpactSlashGameTests {
    @GameTest(template = "empty")
    public static void classification(GameTestHelper helper) {
        DamageReworkTests.classification(helper);
    }

    @GameTest(template = "empty")
    public static void physicalProtection(GameTestHelper helper) {
        DamageReworkTests.physicalProtection(helper);
    }

    @GameTest(template = "empty")
    public static void magicProtection(GameTestHelper helper) {
        DamageReworkTests.magicProtection(helper);
    }

    @GameTest(template = "empty")
    public static void frostProtection(GameTestHelper helper) {
        DamageReworkTests.frostProtection(helper);
    }

    @GameTest(template = "empty")
    public static void frostAspect(GameTestHelper helper) {
        DamageReworkTests.frostAspect(helper);
    }

    @GameTest(template = "empty")
    public static void frostbite(GameTestHelper helper) {
        DamageReworkTests.frostbite(helper);
    }

    @GameTest(template = "empty")
    public static void lightningTransmutes(GameTestHelper helper) {
        DamageReworkTests.lightningTransmutes(helper);
    }

    @GameTest(template = "empty")
    public static void fireworkCrossbow(GameTestHelper helper) {
        DamageReworkTests.fireworkCrossbow(helper);
    }

    @GameTest(template = "empty")
    public static void shieldBreaking(GameTestHelper helper) {
        DamageReworkTests.shieldBreaking(helper);
    }

    @GameTest(template = "empty")
    public static void betterCombat(GameTestHelper helper) {
        DamageReworkTests.betterCombat(helper);
    }

    @GameTest(template = "empty")
    public static void spears(GameTestHelper helper) {
        DamageReworkTests.spears(helper);
    }

    @GameTest(template = "empty")
    public static void voidMelee(GameTestHelper helper) {
        DamageReworkTests.voidMelee(helper);
    }

    @GameTest(template = "empty")
    public static void voidArrows(GameTestHelper helper) {
        DamageReworkTests.voidArrows(helper);
    }

    @GameTest(template = "empty")
    public static void harmfulEffectsHalved(GameTestHelper helper) {
        DamageReworkTests.harmfulEffectsHalved(helper);
    }

    @GameTest(template = "empty")
    public static void resistanceAttributes(GameTestHelper helper) {
        DamageReworkTests.resistanceAttributes(helper);
    }
}
