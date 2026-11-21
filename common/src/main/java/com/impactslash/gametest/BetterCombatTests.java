package com.impactslash.gametest;

import com.impactslash.damage.DamageCategory;
import com.impactslash.damage.DamageClassifier;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.logic.PlayerAttackProperties;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import java.util.List;

/**
 * Better Combat checks. Only loaded when Better Combat is installed (see
 * {@link DamageReworkTests#betterCombat}), since it uses Better Combat's classes directly.
 */
final class BetterCombatTests {
    private BetterCombatTests() {
    }

    static void run(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        // A vanilla sword's Better Combat combo is slash, slash, stab.
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        expectSwing(helper, player, 0, DamageCategory.SLASH, "sword swing 1");
        expectSwing(helper, player, 1, DamageCategory.SLASH, "sword swing 2");
        expectSwing(helper, player, 2, DamageCategory.PUNCTURE, "sword stab");
        expectCategories(new ItemStack(Items.IRON_SWORD), List.of(DamageCategory.SLASH, DamageCategory.PUNCTURE), "sword tooltip");

        // The mace is blunt whatever the swing.
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.MACE));
        expectSwing(helper, player, 0, DamageCategory.IMPACT, "mace");

        // Axes gain an overhead slam as the last hit of their combo, and it's still a Slash.
        WeaponAttributes axe = WeaponRegistry.getAttributes(new ItemStack(Items.IRON_AXE));
        if (axe == null || axe.attacks().length != 3
                || axe.attacks()[2].hitbox() != WeaponAttributes.HitBoxShape.VERTICAL_PLANE
                || !"bettercombat:one_handed_slam".equals(axe.attacks()[2].animation())) {
            throw new GameTestAssertException("iron axe should have a 3-hit combo ending in the slam, got " + axe);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        expectSwing(helper, player, 2, DamageCategory.SLASH, "axe slam");

        // Only the slam breaks a raised shield. PvP is off on the test server, so turn it on for this.
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        server.setPvpAllowed(true);
        ServerPlayer victim = DamageReworkTests.shieldBearer(helper);
        try {
            DamageReworkTests.placeInFront(helper, player);
            setCombo(player, 0);
            DamageReworkTests.expectShieldDisabled(victim, helper.getLevel().damageSources().playerAttack(player),
                    false, "axe side swing");
            setCombo(player, 2);
            DamageReworkTests.expectShieldDisabled(victim, helper.getLevel().damageSources().playerAttack(player),
                    true, "axe overhead slam");
        } finally {
            server.setPvpAllowed(pvp);
            server.getPlayerList().remove(victim);
        }
        helper.succeed();
    }

    private static void setCombo(Player player, int combo) {
        ((PlayerAttackProperties) player).setComboCount(combo);
    }

    private static void expectSwing(GameTestHelper helper, Player player, int combo, DamageCategory expected, String what) {
        setCombo(player, combo);
        DamageCategory actual = DamageClassifier.classify(helper.getLevel().damageSources().playerAttack(player));
        if (actual != expected) {
            throw new GameTestAssertException(what + ": expected " + expected + ", got " + actual);
        }
    }

    private static void expectCategories(ItemStack stack, List<DamageCategory> expected, String what) {
        List<DamageCategory> actual = DamageClassifier.meleeOverride().weaponCategories(stack);
        if (!expected.equals(actual)) {
            throw new GameTestAssertException(what + ": expected " + expected + ", got " + actual);
        }
    }
}
