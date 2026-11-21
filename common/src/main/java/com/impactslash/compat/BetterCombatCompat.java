package com.impactslash.compat;

import com.impactslash.ImpactSlash;
import com.impactslash.damage.DamageCategory;
import com.impactslash.damage.ISTags;
import com.impactslash.damage.MeleeOverride;
import net.bettercombat.api.AttackHand;
import net.bettercombat.api.EntityPlayer_BetterCombat;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.api.WeaponAttributesHelper;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Better Combat compatibility. Only loaded when Better Combat is installed.
 *
 * <h2>Damage types follow each swing</h2>
 * Better Combat gives every weapon (vanilla, modded, or matched by name through its fallback config) a
 * combo of attacks, each with a hitbox shape. While a Better Combat swing is landing, the hit's category
 * comes from that swing instead of the weapon tags:
 * <ul>
 *     <li><b>Blunt</b> weapons are always Impact: anything in {@code #impactslash:impact_weapons}, or a
 *     Better Combat category in {@link #BLUNT_CATEGORIES} (hammers, maces, staves, fists…).</li>
 *     <li><b>Pointed</b> weapons are always Puncture: {@code #impactslash:puncture_weapons} (tridents,
 *     pickaxes) or a category in {@link #POINTED_CATEGORIES}.</li>
 *     <li><b>Bladed</b> weapons, everything else: stabs ({@code FORWARD_BOX}) are Puncture, and sweeps and
 *     chops ({@code HORIZONTAL_PLANE}, {@code VERTICAL_PLANE}) are Slash. A vanilla sword's combo is
 *     slash, slash, stab.</li>
 * </ul>
 *
 * <h2>Axe overhead slam</h2>
 * Axes ({@link #SLAM_CATEGORIES}) get an overhead slam as the last hit of their combo, with Better
 * Combat's slam animation and a longer wind-up. Shield breakers that have an overhead slam only break
 * shields with it, so the quick side swings no longer do.
 * <p>
 * Other mods can add Better Combat categories to these sets during startup.
 */
public final class BetterCombatCompat implements MeleeOverride {
    public static final Set<String> BLUNT_CATEGORIES = new HashSet<>(Set.of(
            "hammer", "mace", "staff", "battlestaff", "fist", "wand", "anchor"));
    public static final Set<String> POINTED_CATEGORIES = new HashSet<>(Set.of("pickaxe"));
    /** Better Combat categories that get the overhead slam, and the slam each uses. */
    public static final Map<String, String> SLAM_CATEGORIES = new java.util.HashMap<>(Map.of(
            "axe", oneHandedSlam(), "double_axe", twoHandedSlam()));

    /** Weapon attributes with the slam added, per original. Weak so a registry reload drops old entries. */
    private static final Map<WeaponAttributes, WeaponAttributes> WITH_SLAM =
            Collections.synchronizedMap(new WeakHashMap<>());

    private BetterCombatCompat() {
    }

    /** Returns the interface type so callers never need this class (or Better Combat) to be loadable. */
    public static MeleeOverride create() {
        return new BetterCombatCompat();
    }

    @Override
    @Nullable
    public DamageCategory classifyMelee(DamageSource source) {
        // Better Combat only drives players' own melee swings.
        if (!(source.getDirectEntity() instanceof Player player) || source.getEntity() != player) {
            return null;
        }
        AttackHand hand = currentAttack(player);
        return hand == null ? null : categoryOf(hand.itemStack(), hand.attributes(), hand.attack());
    }

    @Override
    @Nullable
    public List<DamageCategory> weaponCategories(ItemStack stack) {
        WeaponAttributes attributes = WeaponRegistry.getAttributes(stack);
        if (attributes == null || attributes.attacks() == null || attributes.attacks().length == 0) {
            return null;
        }
        List<DamageCategory> categories = new ArrayList<>();
        for (WeaponAttributes.Attack attack : attributes.attacks()) {
            DamageCategory category = categoryOf(stack, attributes, attack);
            if (!categories.contains(category)) {
                categories.add(category);
            }
        }
        return categories;
    }

    @Override
    @Nullable
    public Boolean canDisableShield(LivingEntity attacker, boolean vanilla) {
        if (!vanilla || !(attacker instanceof Player player)) {
            return null;
        }
        AttackHand hand = currentAttack(player);
        if (hand == null || !hasSlam(hand.attributes())) {
            return null;
        }
        return hand.attack().hitbox() == WeaponAttributes.HitBoxShape.VERTICAL_PLANE;
    }

    /**
     * Called (through a mixin) on everything Better Combat's weapon registry returns, on client and server
     * alike, so both agree on the combo. Adds the overhead slam to axes that don't have one.
     */
    public static WeaponAttributes withSlam(WeaponAttributes attributes) {
        if (attributes == null || attributes.attacks() == null || attributes.category() == null
                || hasSlam(attributes)) {
            return attributes;
        }
        String slam = SLAM_CATEGORIES.get(attributes.category().toLowerCase(Locale.ROOT));
        if (slam == null) {
            return attributes;
        }
        return WITH_SLAM.computeIfAbsent(attributes, original -> {
            WeaponAttributes.Attack slamAttack = decodeAttack(slam);
            if (slamAttack == null) {
                return original;
            }
            WeaponAttributes.Attack[] attacks = Arrays.copyOf(original.attacks(), original.attacks().length + 1);
            attacks[attacks.length - 1] = slamAttack;
            return new WeaponAttributes(original.attackRange(), original.rangeBonus(), original.pose(),
                    original.offHandPose(), original.two_handed(), original.category(), attacks,
                    original.trailAppearance());
        });
    }

    @Nullable
    private static AttackHand currentAttack(Player player) {
        AttackHand hand = ((EntityPlayer_BetterCombat) player).getCurrentAttack();
        return hand == null || hand.attack() == null ? null : hand;
    }

    private static boolean hasSlam(@Nullable WeaponAttributes attributes) {
        if (attributes == null || attributes.attacks() == null) {
            return false;
        }
        for (WeaponAttributes.Attack attack : attributes.attacks()) {
            if (attack.hitbox() == WeaponAttributes.HitBoxShape.VERTICAL_PLANE) {
                return true;
            }
        }
        return false;
    }

    static DamageCategory categoryOf(ItemStack stack, @Nullable WeaponAttributes attributes, WeaponAttributes.Attack attack) {
        String category = attributes == null || attributes.category() == null
                ? "" : attributes.category().toLowerCase(Locale.ROOT);
        if (stack.is(ISTags.IMPACT_WEAPONS) || BLUNT_CATEGORIES.contains(category)) {
            return DamageCategory.IMPACT;
        }
        if (stack.is(ISTags.PUNCTURE_WEAPONS) || POINTED_CATEGORIES.contains(category)) {
            return DamageCategory.PUNCTURE;
        }
        return attack.hitbox() == WeaponAttributes.HitBoxShape.FORWARD_BOX ? DamageCategory.PUNCTURE : DamageCategory.SLASH;
    }

    /**
     * The slams, in Better Combat's own preset format, decoded by Better Combat so every field gets its
     * usual default. The 0.5 wind-up (side swings use 0.3) telegraphs the shield break, like the mace's slam.
     */
    private static String oneHandedSlam() {
        return slamJson("bettercombat:one_handed_slam", 90);
    }

    private static String twoHandedSlam() {
        return slamJson("bettercombat:two_handed_slam_heavy", 120);
    }

    private static String slamJson(String animation, int angle) {
        return """
                {"attributes": {"attacks": [{
                  "hitbox": "VERTICAL_PLANE",
                  "damage_multiplier": 1.0,
                  "angle": %d,
                  "upswing": 0.5,
                  "animation": "%s",
                  "swing_sound": {"id": "bettercombat:axe_slash", "pitch": 0.8}
                }]}}""".formatted(angle, animation);
    }

    @Nullable
    private static WeaponAttributes.Attack decodeAttack(String json) {
        try {
            WeaponAttributes decoded = WeaponAttributesHelper.decode(new StringReader(json)).attributes();
            return decoded.attacks()[0];
        } catch (RuntimeException e) {
            ImpactSlash.LOGGER.error("Couldn't build the axe slam for Better Combat", e);
            return null;
        }
    }
}
