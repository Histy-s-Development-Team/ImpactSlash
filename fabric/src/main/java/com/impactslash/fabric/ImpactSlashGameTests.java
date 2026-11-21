package com.impactslash.fabric;

import com.impactslash.gametest.DamageReworkTests;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** Only loaded by the game test server ({@code gradlew :fabric:runGametest}). */
public class ImpactSlashGameTests implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
    public void classification(GameTestHelper helper) {
        DamageReworkTests.classification(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void physicalProtection(GameTestHelper helper) {
        DamageReworkTests.physicalProtection(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void magicProtection(GameTestHelper helper) {
        DamageReworkTests.magicProtection(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void frostProtection(GameTestHelper helper) {
        DamageReworkTests.frostProtection(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void frostAspect(GameTestHelper helper) {
        DamageReworkTests.frostAspect(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void frostbite(GameTestHelper helper) {
        DamageReworkTests.frostbite(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void lightningTransmutes(GameTestHelper helper) {
        DamageReworkTests.lightningTransmutes(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void fireworkCrossbow(GameTestHelper helper) {
        DamageReworkTests.fireworkCrossbow(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void shieldBreaking(GameTestHelper helper) {
        DamageReworkTests.shieldBreaking(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void betterCombat(GameTestHelper helper) {
        DamageReworkTests.betterCombat(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void spears(GameTestHelper helper) {
        DamageReworkTests.spears(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void voidMelee(GameTestHelper helper) {
        DamageReworkTests.voidMelee(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void voidArrows(GameTestHelper helper) {
        DamageReworkTests.voidArrows(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void harmfulEffectsHalved(GameTestHelper helper) {
        DamageReworkTests.harmfulEffectsHalved(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void resistanceAttributes(GameTestHelper helper) {
        DamageReworkTests.resistanceAttributes(helper);
    }
}
