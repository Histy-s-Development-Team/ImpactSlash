# Impact Slash

A Fabric + NeoForge mod for Minecraft 1.21.1 that reworks damage types. Requires [Ranged Weapon API](https://modrinth.com/mod/ranged-weapon-api) 3.0.0+.

- **Physical damage** is split into **Impact**, **Puncture** and **Slash**.
- **Frost**, **Lightning**, **Void** and **Explosive** (fireworks) are their own damage types.
- **Protection** becomes **Physical Protection**. It keeps the same ID, so existing gear, loot and trades carry over.
- New enchantments: **Magic Protection**, **Frost Protection**, **Frost Aspect** and **Frostbite**.
- Gear can carry **Void damage** and **Void resistance**.
- **Heavy Impact weapons break shields**, like axes.
- Works out of the box with **[Better Combat](https://modrinth.com/mod/better-combat)** (optional).
- **Spears** from [VanillaBackport](https://modrinth.com/mod/vanillabackport) 1.2.2+ or, as a fallback, [Barched](https://modrinth.com/mod/barched) (optional).

## Damage categories

| Category | Vanilla damage types |
|---|---|
| Impact | `fall`, `fly_into_wall`, `cramming`, `in_wall`, `falling_block`, `falling_anvil`, `thrown`, `mob_projectile`, `spit`, `wind_charge`, `explosion`, `player_explosion`, `bad_respawn_point` |
| Puncture | `arrow`, `trident`, `cactus`, `sweet_berry_bush`, `stalagmite`, `falling_stalactite`, `sting`, `thorns` |
| Slash | none on its own. It comes from weapons and claws (see below) |
| Melee (decided per hit) | `player_attack`, `mob_attack`, `mob_attack_no_aggro` |
| Magic | `magic`, `indirect_magic`, `wither`, `wither_skull`, `dragon_breath`, `sonic_boom`, `outside_border` |
| Explosive | `fireworks`, always (see below) |
| Frost | `freeze` (powder snow, Frost Aspect, Frostbite) |
| Lightning | `lightning_bolt` |
| Void | `out_of_world`, and the mod's own `impactslash:void` (from gear) |
| Other (unchanged) | fire and lava, `drown`, `dry_out`, `starve`, `generic`, `generic_kill` |

How a melee hit is categorised:
1. **The weapon**: `#impactslash:slash_weapons` (swords, axes, hoes), `#impactslash:puncture_weapons` (trident, pickaxes), `#impactslash:impact_weapons` (mace, shovels).
2. **Otherwise, the attacker**: `#impactslash:slash_attackers` (cats, ocelots, polar bears, pandas), `#impactslash:puncture_attackers` (spiders, wolves, foxes, hoglins, phantoms and other biters).
3. **Otherwise, Impact** (a punch).

Every category is a tag under `data/impactslash/tags/`, so datapacks and other mods can reassign damage types, weapons and mobs. Tagged weapons show a "Slash Damage" (or similar) line in their tooltip. Bows and crossbows show "Puncture Damage".

**Fireworks are always Explosive.** `#impactslash:is_explosive` is checked before every other category, so fireworks stay Explosive even if another tag claims them. That covers every way a firework does damage: crossbow shots, elytra boosts and rockets that go off nearby. A crossbow loaded with `#impactslash:explosive_ammo` (firework rockets) shows "Explosive Damage" in its tooltip instead of "Puncture Damage". Blast Protection still applies to fireworks, because vanilla tags them as an explosion. Other explosions (creepers, TNT, beds) stay Impact.

**Lightning** has no protection enchantment, resistance attribute or aspect. Lightning still turns pigs into zombified piglins, villagers into witches and mooshrooms into their other colour, and still charges creepers. The mod doesn't touch any of that, and a game test checks the pig and creeper cases.

## Shield breaking

When a player blocks a melee hit with a shield, the shield is disabled for 5 seconds (vanilla's axe rule) if:
- the weapon is an axe (on NeoForge, any item with the shield-disable ability), or
- the hit is **Impact** and the weapon's attack damage, the number in its tooltip, is **above 8**, or
- the weapon is in `#impactslash:disables_shields`.

The attack-damage check reads the weapon itself, so a strong mob holding a light weapon doesn't count. No vanilla Impact weapon is heavy enough (the mace is 6), so this is aimed at modded hammers and similar.

## Better Combat

Optional. Nothing changes without it, and nothing needs configuring with it.

**Damage types follow each swing.** Better Combat gives weapons a combo of attacks. That includes modded weapons, which it matches by name. While one of its swings lands, the hit's category comes from that swing:

| Weapon | Swing | Category |
|---|---|---|
| Blunt: `#impactslash:impact_weapons`, or Better Combat category hammer, mace, staff, battlestaff, fist, wand, anchor | any | Impact |
| Pointed: `#impactslash:puncture_weapons`, or category pickaxe | any | Puncture |
| Bladed: everything else | stab (`FORWARD_BOX`) | Puncture |
| Bladed | sweep or chop (`HORIZONTAL_PLANE`, `VERTICAL_PLANE`) | Slash |

A vanilla sword's combo is slash, slash, stab. Tooltips list everything a weapon's combo deals, for example "Slash / Puncture Damage".

**Axe overhead slam.** Axes and double axes get an overhead slam as the last hit of their combo. It uses Better Combat's slam animation (`one_handed_slam`, or `two_handed_slam_heavy` for double axes) and a longer wind-up than the side swings (0.5 vs 0.3), so it's telegraphed. With Better Combat, axes **only break shields with the slam**, and the shield cooldown is vanilla's 5 seconds. Heavy Impact weapons still break shields on every swing.

Other mods can extend `BetterCombatCompat.BLUNT_CATEGORIES`, `POINTED_CATEGORIES` and `SLAM_CATEGORIES` at startup.

## Spears

Both [VanillaBackport](https://modrinth.com/mod/vanillabackport) (1.2, "Mounts of Mayhem") and [Barched](https://modrinth.com/mod/barched) backport 1.21.11's spears, with the same items (`minecraft:*_spear`, `#minecraft:spears`). Both are optional.

| Hit | Category |
|---|---|
| Jab (attack) | Puncture |
| Charge on foot (hold use while moving) | Puncture |
| **Charge while riding** | **Impact**: the mount's speed and weight are behind the point |

Spear tooltips show "Puncture Damage" with "Mounted charge: Impact Damage" beneath. Because a mounted charge is Impact, it uses Impact resistance and the heavy-Impact shield rule (though no backported spear is over 8 damage). Void damage, Frost Aspect and other post-attack effects work on jabs and charges, since both mods run vanilla's post-attack effects.

**Which mod provides the charge integration:**
1. **VanillaBackport 1.2.2 or newer**, if installed.
2. Otherwise **Barched**, for packs whose VanillaBackport addons still need an older VanillaBackport.
3. VanillaBackport 1.2.0 and 1.2.1 aren't supported. Their spears are still Puncture (that part is plain data), but mounted charges stay Puncture.

The log says which one is in use (`Spears: using VanillaBackport 1.2.2`). The data part (`#minecraft:spears` in `#impactslash:puncture_weapons`, and Barched's `minecraft:spear` damage type as melee) is optional tag entries, so it costs nothing without either mod.

## Protection enchantments

Protection points (EPF) per armor piece. As in vanilla, the total is capped at 20, and each point blocks 4%. All of these share the armor exclusive set, so each piece gets one.

| Enchantment | Physical | Magic | Frost | Other (fire, lightning, void, explosive…) |
|---|---|---|---|---|
| Vanilla Protection (old) | level | level | level | level |
| **Physical Protection** | level + 0.5 | none | level ÷ 2 | level ÷ 2 |
| **Magic Protection** | none | 2 × level | none | none |
| **Frost Protection** | none | none | 2 × level | none |

- **Physical Protection**: a full set at level IV blocks 72% of physical damage, up from 64%.
- **Magic Protection**: while any worn piece has it, harmful effects last half as long. It also reduces the warden's sonic boom, which vanilla lets skip enchantments.
- **Frost Protection**: also cuts how long you stay frozen by 15% per level (the `impactslash:freezing_time` attribute), the way Fire Protection shortens burning.

## Frost enchantments

Both use vanilla freezing. A fully frozen target is slowed, takes Frost damage every 2 seconds (1 damage, or 5 for mobs that take extra freeze damage), and gets the frosted overlay. Freezing also puts out fire. As with powder snow, mobs in `#minecraft:freeze_immune_entity_types` (strays, polar bears, snow golems…) and anyone wearing leather armor can't be frozen.

| Enchantment | Goes on | Effect | Can't be combined with |
|---|---|---|---|
| **Frost Aspect** I–II | swords (same items as Fire Aspect) | Freezes the target for 4 s per level | Fire Aspect |
| **Frostbite** I | bows and crossbows | Arrows freeze the target for 5 s | Flame |

Both are driven by the `impactslash:freeze` enchantment effect, so datapacks can put freezing on other enchantments.

## Void

- `impactslash:void_damage`: gear with this attribute adds a separate Void hit after each melee hit (including sweeps), arrow or trident. Void damage ignores armor and doesn't knock back. It also doesn't use up the target's damage immunity, so it never weakens the next attack.
- `impactslash:void_resistance`: reduces Void damage like the other resistances.

Falling into the void stays lethal: `out_of_world` bypasses everything, resistances included.

### Ranged Weapon API

Arrows carry the shooter's Void damage from the moment they're shot, scaled the way Ranged Weapon API scales arrow damage:
- **Ranged damage multiplier**: the shooter's `ranged_weapon:damage` ÷ the weapon's baseline. A plain bow is ×1. Power V is ×1.4, since the API makes Power +8% ranged damage per level. Stronger bows and the Ranged Damage effect raise it too.
- **Draw**: the shot's speed ÷ the weapon's full-draw speed (from the API's weapon properties). A half-drawn bow deals half the Void damage.

Tridents carry the thrower's Void damage at full strength.

## Attributes

Every living entity has these. The resistances default to 0 and range from -1 to 1: 0.25 takes 25% less of that category, and -0.5 takes 50% more.

| Attribute | Default | Meaning |
|---|---|---|
| `impactslash:impact_resistance`, `puncture_resistance`, `slash_resistance` | 0 | Physical resistances |
| `impactslash:magic_resistance`, `frost_resistance`, `void_resistance`, `explosive_resistance` | 0 | Elemental resistances |
| `impactslash:void_damage` | 0 | Void damage added to each hit |
| `impactslash:freezing_time` | 1 | Multiplies how long Frost Aspect and Frostbite freeze you |

For example:

```
/attribute @s impactslash:void_resistance base set 0.3
```

## Building and testing

Needs JDK 21.

```bash
./gradlew build
```

```bash
./gradlew :fabric:runGametest
```

```bash
./gradlew :neoforge:runGameTestServer
```

The 15 game tests run a headless server, with no EULA needed. They cover classification, each protection's numbers, Frost Aspect, Frostbite, leather immunity, lightning conversions, a real crossbow firework shot landing as Explosive, Void melee and arrows (including Power scaling and partial draws), effect halving, the resistances, shield breaking (a real raised shield taking real hits), Better Combat swings and the axe slam, and spears (the chosen provider, Puncture jabs, the hook on the mod's real charge code, and Impact mounted charges).

Dev runs load Better Combat by default. To check the mod without it, add `-Pno_better_combat`:

```bash
./gradlew :fabric:runGametest -Pno_better_combat
```

Dev runs load VanillaBackport 1.2.2 by default. `-Pspear_mod=` picks another setup, and the tests check the right provider is chosen:

| `spear_mod` | Loads | Expected provider |
|---|---|---|
| `vanillabackport` | VanillaBackport 1.2.2 | VanillaBackport |
| `barched` | Barched | Barched |
| `legacy` | VanillaBackport 1.1.7.10 + Barched | Barched |
| `unsupported` | VanillaBackport 1.2.1 | none |
| `none` | neither | none |

On Fabric these mods go into the run's `mods` folder instead of Loom's mod dependencies, because their Fabric builds use a newer Loom than this project's, which refuses to remap them.

Damage is hooked differently on each loader. Fabric uses a mixin on `LivingEntity#getDamageAfterMagicAbsorb`. NeoForge uses `LivingDamageEvent.Pre`, because NeoForge tracks damage in its own container and ignores that method's return value. Void hits are added from `EnchantmentHelper#doPostAttackEffectsWithItemSource`, which vanilla runs after every melee, sweep, arrow and trident hit.
