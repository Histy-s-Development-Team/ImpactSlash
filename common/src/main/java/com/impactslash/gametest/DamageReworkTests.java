package com.impactslash.gametest;

import com.impactslash.ImpactSlash;
import com.impactslash.damage.DamageCategory;
import com.impactslash.damage.DamageClassifier;
import com.impactslash.damage.ISAttributes;
import com.impactslash.damage.ISTags;
import com.impactslash.damage.VoidProjectile;
import com.impactslash.enchantment.MagicProtection;
import com.impactslash.mixin.LivingEntityAccessor;
import com.impactslash.mixin.ServerPlayerAccessor;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Game test bodies, shared by both loaders' test classes. Run them headless with
 * {@code gradlew :fabric:runGametest} or {@code gradlew :neoforge:runGameTestServer}.
 */
public final class DamageReworkTests {
    private static final BlockPos SPAWN = new BlockPos(1, 1, 1);
    private static final ResourceKey<Enchantment> FROST_PROTECTION = key("frost_protection");
    private static final ResourceKey<Enchantment> FROST_ASPECT = key("frost_aspect");
    private static final ResourceKey<Enchantment> FROSTBITE = key("frostbite");
    /** Frozen ticks needed before an entity counts as fully frozen. */
    private static final int FREEZE_THRESHOLD = 140;

    private DamageReworkTests() {
    }

    public static void classification(GameTestHelper helper) {
        DamageSources sources = helper.getLevel().damageSources();
        expect(DamageCategory.IMPACT, sources.fall(), "fall");
        expect(DamageCategory.IMPACT, typed(helper, DamageTypes.EXPLOSION), "explosion");
        expect(DamageCategory.PUNCTURE, sources.cactus(), "cactus");
        expect(DamageCategory.PUNCTURE, typed(helper, DamageTypes.ARROW), "arrow");
        expect(DamageCategory.MAGIC, sources.magic(), "magic");
        expect(DamageCategory.MAGIC, sources.wither(), "wither");
        expect(DamageCategory.MAGIC, typed(helper, DamageTypes.SONIC_BOOM), "sonic boom");
        expect(DamageCategory.FROST, sources.freeze(), "freeze");
        expect(DamageCategory.LIGHTNING, sources.lightningBolt(), "lightning");
        expect(DamageCategory.VOID, sources.fellOutOfWorld(), "out of world");
        expect(DamageCategory.VOID, typed(helper, ISTags.VOID_DAMAGE_TYPE), "void from gear");
        expect(DamageCategory.EXPLOSIVE, typed(helper, DamageTypes.FIREWORKS), "fireworks");
        expect(DamageCategory.IMPACT, typed(helper, DamageTypes.PLAYER_EXPLOSION), "player explosion");
        expect(DamageCategory.OTHER, sources.lava(), "lava");

        Mob attacker = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        expect(DamageCategory.IMPACT, sources.mobAttack(attacker), "unarmed mob");
        attacker.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        expect(DamageCategory.SLASH, sources.mobAttack(attacker), "sword");
        attacker.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
        expect(DamageCategory.PUNCTURE, sources.mobAttack(attacker), "trident");
        attacker.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.MACE));
        expect(DamageCategory.IMPACT, sources.mobAttack(attacker), "mace");
        expect(DamageCategory.PUNCTURE, sources.mobAttack(helper.spawnWithNoFreeWill(EntityType.WOLF, SPAWN)), "wolf");
        expect(DamageCategory.SLASH, sources.mobAttack(helper.spawnWithNoFreeWill(EntityType.CAT, SPAWN)), "cat");
        helper.succeed();
    }

    /** Physical Protection: level + 0.5 points against physical, level / 2 against other non-magic, none against magic. */
    public static void physicalProtection(GameTestHelper helper) {
        DamageSources sources = helper.getLevel().damageSources();
        ItemStack protection4 = enchanted(helper, Items.GOLDEN_CHESTPLATE, Enchantments.PROTECTION, 4);
        // 4.5 points = 18%, 2 = 8%. Test armor gives no armor points, so only enchantments count.
        expectTaken(helper, ItemStack.EMPTY, sources.fall(), 10.0F, "fall, no enchantment");
        expectTaken(helper, protection4, sources.fall(), 8.2F, "fall, Physical Protection IV");
        expectTaken(helper, protection4, sources.onFire(), 9.2F, "burning, Physical Protection IV");
        expectTaken(helper, protection4, sources.freeze(), 9.2F, "freezing, Physical Protection IV");
        expectTaken(helper, protection4, sources.magic(), 10.0F, "magic, Physical Protection IV");
        helper.succeed();
    }

    /** Magic Protection: 2 points per level against magic, including sonic booms, and nothing against lightning. */
    public static void magicProtection(GameTestHelper helper) {
        DamageSources sources = helper.getLevel().damageSources();
        ItemStack magic4 = enchanted(helper, Items.GOLDEN_CHESTPLATE, MagicProtection.KEY, 4);
        expectTaken(helper, magic4, sources.magic(), 6.8F, "magic, Magic Protection IV");
        expectTaken(helper, magic4, typed(helper, DamageTypes.SONIC_BOOM), 6.8F, "sonic boom, Magic Protection IV");
        expectTaken(helper, magic4, sources.lightningBolt(), 10.0F, "lightning, Magic Protection IV");
        expectTaken(helper, magic4, sources.freeze(), 10.0F, "freezing, Magic Protection IV");
        expectTaken(helper, magic4, sources.fall(), 10.0F, "fall, Magic Protection IV");
        helper.succeed();
    }

    /** Frost Protection: 2 points per level against frost, and -15% freezing time per level. */
    public static void frostProtection(GameTestHelper helper) {
        DamageSources sources = helper.getLevel().damageSources();
        ItemStack frost4 = enchanted(helper, Items.GOLDEN_CHESTPLATE, FROST_PROTECTION, 4);
        expectTaken(helper, frost4, sources.freeze(), 6.8F, "freezing, Frost Protection IV");
        expectTaken(helper, frost4, sources.magic(), 10.0F, "magic, Frost Protection IV");

        Mob victim = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        victim.setItemSlot(EquipmentSlot.CHEST, frost4.copy());
        Mob attacker = attackerWith(helper, enchanted(helper, Items.IRON_SWORD, FROST_ASPECT, 2));
        // The armor's freezing_time modifier applies once the victim has ticked.
        helper.runAfterDelay(2, () -> {
            meleeHit(helper, attacker, victim, 1.0F);
            // Frost Aspect II is 8 seconds; 60% shorter is 3.2 seconds, 128 ticks above the threshold.
            expectFrozen(victim, FREEZE_THRESHOLD + 128, "Frost Aspect II on Frost Protection IV");
            helper.succeed();
        });
    }

    public static void frostAspect(GameTestHelper helper) {
        Mob attacker = attackerWith(helper, enchanted(helper, Items.IRON_SWORD, FROST_ASPECT, 2));
        Mob victim = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        victim.igniteForSeconds(5.0F);
        meleeHit(helper, attacker, victim, 1.0F);
        // 8 seconds fully frozen: 2 frozen ticks melt per tick.
        expectFrozen(victim, FREEZE_THRESHOLD + 320, "Frost Aspect II");
        if (victim.isOnFire()) {
            throw new GameTestAssertException("Frost Aspect should put out fire");
        }

        Mob leatherVictim = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        leatherVictim.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
        meleeHit(helper, attacker, leatherVictim, 1.0F);
        expectFrozen(leatherVictim, 0, "Frost Aspect II on leather boots");
        helper.succeed();
    }

    public static void frostbite(GameTestHelper helper) {
        ItemStack bow = enchanted(helper, Items.BOW, FROSTBITE, 1);
        Mob shooter = attackerWith(helper, bow);
        Mob victim = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        Arrow arrow = new Arrow(helper.getLevel(), shooter, new ItemStack(Items.ARROW), bow);
        DamageSource source = helper.getLevel().damageSources().arrow(arrow, shooter);
        victim.hurt(source, 1.0F);
        EnchantmentHelper.doPostAttackEffectsWithItemSource(helper.getLevel(), victim, source, arrow.getWeaponItem());
        expectFrozen(victim, FREEZE_THRESHOLD + 200, "Frostbite arrow");

        // Melee with a Frostbite bow does nothing: Frostbite is for projectiles.
        Mob meleeVictim = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        meleeHit(helper, shooter, meleeVictim, 1.0F);
        expectFrozen(meleeVictim, 0, "Frostbite bow used in melee");
        helper.succeed();
    }

    /** Lightning still converts pigs and charges creepers. */
    public static void lightningTransmutes(GameTestHelper helper) {
        helper.spawnWithNoFreeWill(EntityType.PIG, SPAWN);
        Creeper creeper = helper.spawnWithNoFreeWill(EntityType.CREEPER, SPAWN);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(helper.getLevel());
        bolt.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(SPAWN)));
        helper.getLevel().addFreshEntity(bolt);
        helper.succeedWhen(() -> {
            helper.assertEntityPresent(EntityType.ZOMBIFIED_PIGLIN);
            helper.assertEntityNotPresent(EntityType.PIG);
            if (!creeper.isPowered()) {
                throw new GameTestAssertException("creeper wasn't charged");
            }
        });
    }

    /** A crossbow loaded with a firework reads as Explosive, and its shot really deals Explosive damage. */
    public static void fireworkCrossbow(GameTestHelper helper) {
        ItemStack crossbow = new ItemStack(Items.CROSSBOW);
        expectRanged(DamageCategory.PUNCTURE, crossbow, "unloaded crossbow");
        crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(new ItemStack(Items.ARROW)));
        expectRanged(DamageCategory.PUNCTURE, crossbow, "crossbow loaded with an arrow");

        ItemStack firework = new ItemStack(Items.FIREWORK_ROCKET);
        firework.set(DataComponents.FIREWORKS, new Fireworks(0, List.of(new FireworkExplosion(
                FireworkExplosion.Shape.SMALL_BALL, IntList.of(0xFF0000), IntList.of(), false, false))));
        crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(firework));
        expectRanged(DamageCategory.EXPLOSIVE, crossbow, "crossbow loaded with a firework");

        // Fire it with vanilla's crossbow code, from one side of the test area at a mob on the other.
        Mob shooter = attackerWith(helper, crossbow);
        shooter.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 4))), -90.0F, 0.0F);
        shooter.setYHeadRot(-90.0F);
        Mob victim = helper.spawnWithNoFreeWill(EntityType.PILLAGER, new BlockPos(5, 1, 4));
        ((CrossbowItem) Items.CROSSBOW).performShooting(helper.getLevel(), shooter, InteractionHand.MAIN_HAND,
                crossbow, 1.6F, 0.0F, null);
        helper.succeedWhen(() -> {
            DamageSource hit = victim.getLastDamageSource();
            if (hit == null) {
                throw new GameTestAssertException("firework hasn't hit yet");
            }
            expect(DamageCategory.EXPLOSIVE, hit, "crossbow firework hit (" + hit.typeHolder().getRegisteredName() + ")");
        });
    }

    /** Heavy Impact weapons break raised shields like axes; lighter or non-Impact weapons don't. */
    public static void shieldBreaking(GameTestHelper helper) {
        ServerPlayer victim = shieldBearer(helper);
        try {
            Mob attacker = attackerWith(helper, new ItemStack(Items.IRON_AXE));
            placeInFront(helper, attacker);
            DamageSource hit = helper.getLevel().damageSources().mobAttack(attacker);
            expectShieldDisabled(victim, hit, true, "iron axe (vanilla)");

            attacker.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.MACE));
            expectShieldDisabled(victim, hit, false, "mace, 6 Impact");
            attacker.setItemSlot(EquipmentSlot.MAINHAND, withAttackDamage(Items.MACE, 8.0));
            expectShieldDisabled(victim, hit, true, "heavy mace, 9 Impact");
            attacker.setItemSlot(EquipmentSlot.MAINHAND, withAttackDamage(Items.IRON_SWORD, 8.0));
            expectShieldDisabled(victim, hit, false, "heavy sword, 9 Slash");
        } finally {
            helper.getLevel().getServer().getPlayerList().remove(victim);
        }
        helper.succeed();
    }

    /** Better Combat: damage types follow each swing, and axes break shields with their overhead slam. */
    public static void betterCombat(GameTestHelper helper) {
        if (DamageClassifier.meleeOverride() == null) {
            // Better Combat isn't installed in this run; nothing to check.
            helper.succeed();
            return;
        }
        BetterCombatTests.run(helper);
    }

    /** Spears from VanillaBackport 1.2.2+ or Barched: Puncture, and Impact on a mounted charge. */
    public static void spears(GameTestHelper helper) {
        SpearTests.run(helper);
    }

    /** A survival player in the test area, facing +Z with a shield raised. */
    static ServerPlayer shieldBearer(GameTestHelper helper) {
        ServerPlayer victim = helper.makeMockServerPlayerInLevel();
        victim.setGameMode(GameType.SURVIVAL);
        ((ServerPlayerAccessor) victim).impactslash$setSpawnInvulnerableTime(0);
        victim.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(SPAWN)), 0.0F, 0.0F);
        victim.setYHeadRot(0.0F);
        return victim;
    }

    /** Puts an attacker two blocks in front of {@link #shieldBearer}, where the shield covers it. */
    static void placeInFront(GameTestHelper helper, net.minecraft.world.entity.Entity attacker) {
        attacker.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(SPAWN.south(2))), 180.0F, 0.0F);
    }

    /** Raises the victim's shield (already past vanilla's 5-tick raise), lands the hit, and checks the shield cooldown. */
    static void expectShieldDisabled(ServerPlayer victim, DamageSource hit, boolean expected, String what) {
        victim.getCooldowns().removeCooldown(Items.SHIELD);
        victim.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
        victim.stopUsingItem();
        victim.startUsingItem(InteractionHand.OFF_HAND);
        ((LivingEntityAccessor) victim).impactslash$setUseItemRemaining(victim.getUseItem().getUseDuration(victim) - 10);
        victim.invulnerableTime = 0;
        if (!victim.isBlocking()) {
            throw new GameTestAssertException(what + ": the victim's shield isn't raised");
        }
        ItemStack shield = victim.getOffhandItem();
        float health = victim.getHealth();
        victim.hurt(hit, 4.0F);
        // A blocked hit costs the shield durability and no health.
        if (victim.getHealth() != health || shield.getDamageValue() == 0) {
            throw new GameTestAssertException(what + ": the shield didn't block the hit");
        }
        boolean disabled = victim.getCooldowns().isOnCooldown(Items.SHIELD);
        if (disabled != expected) {
            throw new GameTestAssertException(what + ": expected the shield " + (expected ? "" : "not ") + "to be disabled");
        }
    }

    /** A weapon whose only main-hand bonus is +{@code bonus} attack damage, so its tooltip shows 1 + bonus. */
    private static ItemStack withAttackDamage(Item item, double bonus) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, bonus,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build());
        return stack;
    }

    public static void voidMelee(GameTestHelper helper) {
        Mob attacker = attackerWith(helper, new ItemStack(Items.IRON_SWORD));
        attacker.getAttribute(ISAttributes.VOID_DAMAGE.holder).setBaseValue(4.0);

        Mob victim = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        float before = victim.getHealth();
        meleeHit(helper, attacker, victim, 2.0F);
        checkHealthLost(victim, before, 6.0F, "2 slash + 4 void");
        // The Void hit mustn't use up the victim's damage immunity from the main hit.
        if (victim.invulnerableTime != 20) {
            throw new GameTestAssertException("invulnerability frames changed to " + victim.invulnerableTime);
        }

        Mob resistant = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        resistant.getAttribute(ISAttributes.VOID_RESISTANCE.holder).setBaseValue(0.5);
        float resistantBefore = resistant.getHealth();
        meleeHit(helper, attacker, resistant, 2.0F);
        checkHealthLost(resistant, resistantBefore, 4.0F, "2 slash + 4 void at 50% void resistance");
        helper.succeed();
    }

    /** Arrows carry the shooter's Void damage, scaled by Ranged Weapon API's damage multiplier and the draw. */
    public static void voidArrows(GameTestHelper helper) {
        ItemStack powerBow = enchanted(helper, Items.BOW, Enchantments.POWER, 5);
        Mob shooter = attackerWith(helper, powerBow);
        shooter.getAttribute(ISAttributes.VOID_DAMAGE.holder).setBaseValue(4.0);
        // The bow's ranged_weapon:damage modifiers apply once the shooter has ticked.
        helper.runAfterDelay(2, () -> {
            Arrow full = new Arrow(helper.getLevel(), shooter, new ItemStack(Items.ARROW), powerBow);
            full.shoot(0, 0, 1, 3.0F, 0);
            // Power V is +40% ranged damage, so 4 void becomes 5.6.
            expectVoid(full, 5.6F, "full draw, Power V");

            Arrow half = new Arrow(helper.getLevel(), shooter, new ItemStack(Items.ARROW), powerBow);
            half.shoot(0, 0, 1, 1.5F, 0);
            expectVoid(half, 2.8F, "half draw, Power V");

            Mob victim = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
            DamageSource source = helper.getLevel().damageSources().arrow(full, shooter);
            float before = victim.getHealth();
            victim.hurt(source, 1.0F);
            EnchantmentHelper.doPostAttackEffectsWithItemSource(helper.getLevel(), victim, source, full.getWeaponItem());
            checkHealthLost(victim, before, 6.6F, "1 arrow + 5.6 void");
            helper.succeed();
        });
    }

    public static void harmfulEffectsHalved(GameTestHelper helper) {
        Mob plain = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        plain.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
        expectDuration(plain, MobEffects.POISON, 200, "poison, unprotected");

        Mob protectedMob = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        protectedMob.setItemSlot(EquipmentSlot.FEET, enchanted(helper, Items.GOLDEN_BOOTS, MagicProtection.KEY, 1));
        protectedMob.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
        protectedMob.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200));
        expectDuration(protectedMob, MobEffects.POISON, 100, "poison, Magic Protection");
        expectDuration(protectedMob, MobEffects.REGENERATION, 200, "regeneration, Magic Protection");
        helper.succeed();
    }

    public static void resistanceAttributes(GameTestHelper helper) {
        Mob attacker = attackerWith(helper, new ItemStack(Items.IRON_SWORD));
        Mob victim = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        victim.getAttribute(ISAttributes.SLASH_RESISTANCE.holder).setBaseValue(0.5);
        checkTaken(victim, helper.getLevel().damageSources().mobAttack(attacker), 10.0F, 5.0F,
                "slash at 50% slash resistance");

        Mob victim2 = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        victim2.getAttribute(ISAttributes.IMPACT_RESISTANCE.holder).setBaseValue(-0.5);
        checkTaken(victim2, helper.getLevel().damageSources().fall(), 6.0F, 9.0F, "fall at -50% impact resistance");

        Mob victim3 = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        victim3.getAttribute(ISAttributes.FROST_RESISTANCE.holder).setBaseValue(0.25);
        checkTaken(victim3, helper.getLevel().damageSources().freeze(), 8.0F, 6.0F, "freezing at 25% frost resistance");
        helper.succeed();
    }

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, ImpactSlash.id(name));
    }

    private static void expect(DamageCategory expected, DamageSource source, String what) {
        DamageCategory actual = DamageClassifier.classify(source);
        if (actual != expected) {
            throw new GameTestAssertException(what + ": expected " + expected + ", got " + actual);
        }
    }

    private static void expectRanged(DamageCategory expected, ItemStack weapon, String what) {
        DamageCategory actual = DamageClassifier.ofRangedWeapon(weapon);
        if (actual != expected) {
            throw new GameTestAssertException(what + ": expected " + expected + ", got " + actual);
        }
    }

    /** A plain source of a damage type. DamageSources#source is private outside NeoForge. */
    private static DamageSource typed(GameTestHelper helper, ResourceKey<DamageType> type) {
        return new DamageSource(helper.getLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(type));
    }

    /** An enchanted item. Armor and swords lose their attribute modifiers, so only the enchantment counts. */
    private static ItemStack enchanted(GameTestHelper helper, Item item, ResourceKey<Enchantment> key, int level) {
        Holder<Enchantment> enchantment = helper.getLevel().registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key);
        ItemStack stack = new ItemStack(item);
        if (item != Items.BOW) {
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        }
        stack.enchant(enchantment, level);
        return stack;
    }

    private static Mob attackerWith(GameTestHelper helper, ItemStack weapon) {
        Mob attacker = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        attacker.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        return attacker;
    }

    /** A melee hit the way Mob#doHurtTarget does it: damage, then post-attack effects. */
    private static void meleeHit(GameTestHelper helper, Mob attacker, Mob victim, float amount) {
        ServerLevel level = helper.getLevel();
        DamageSource source = level.damageSources().mobAttack(attacker);
        victim.hurt(source, amount);
        EnchantmentHelper.doPostAttackEffects(level, victim, source);
    }

    private static void expectTaken(GameTestHelper helper, ItemStack chest, DamageSource source, float expected, String what) {
        Mob victim = helper.spawnWithNoFreeWill(EntityType.PILLAGER, SPAWN);
        if (!chest.isEmpty()) {
            victim.setItemSlot(EquipmentSlot.CHEST, chest.copy());
        }
        checkTaken(victim, source, 10.0F, expected, what);
    }

    private static void checkTaken(Mob victim, DamageSource source, float amount, float expected, String what) {
        float before = victim.getHealth();
        victim.hurt(source, amount);
        checkHealthLost(victim, before, expected, what);
        victim.discard();
    }

    private static void checkHealthLost(Mob victim, float before, float expected, String what) {
        float taken = before - victim.getHealth();
        if (Math.abs(taken - expected) > 0.01F) {
            throw new GameTestAssertException(what + ": expected " + expected + " damage, took " + taken);
        }
    }

    private static void expectFrozen(Mob mob, int expected, String what) {
        if (mob.getTicksFrozen() != expected) {
            throw new GameTestAssertException(what + ": expected " + expected + " frozen ticks, got " + mob.getTicksFrozen());
        }
    }

    private static void expectVoid(Arrow arrow, float expected, String what) {
        VoidProjectile projectile = (VoidProjectile) arrow;
        float actual = projectile.impactslash$getVoidDamage() * projectile.impactslash$getDrawFactor();
        if (Math.abs(actual - expected) > 0.01F) {
            throw new GameTestAssertException(what + ": expected " + expected + " void damage, got " + actual);
        }
    }

    private static void expectDuration(Mob mob, Holder<MobEffect> effect, int expected, String what) {
        MobEffectInstance instance = mob.getEffect(effect);
        int actual = instance == null ? -1 : instance.getDuration();
        if (actual != expected) {
            throw new GameTestAssertException(what + ": expected " + expected + " ticks, got " + actual);
        }
    }
}
