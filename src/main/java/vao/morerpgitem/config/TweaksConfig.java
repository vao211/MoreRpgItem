package vao.morerpgitem.config;

/**
 * General gameplay and compatibility tweaks matching RPG Series {@code tweaks.json}
 * ({@code config/morerpgitem/tweaks.json}).
 */
public class TweaksConfig {
	/**
	 * Registers conditional/mod-dependent items even when their required mod is not installed.
	 */
	public boolean ignore_items_required_mods = false;

	/**
	 * Enables this mod's custom Friendly Fire gamerule and FTB Teams buff/damage rules.
	 * When false, vanilla and Spell Engine targeting/damage behavior is left completely untouched.
	 */
	public boolean customFriendlyFire = true;

	/**
	 * Horizontal radius (X and Z) in blocks around the player for the Frost Relic active slow area
	 * (8.0 expands 8 blocks in all 4 directions = 16x16 area).
	 */
	public double frost_relic_horizontal_radius = 8.0;

	/**
	 * Vertical reach (Y) in blocks below and above the player for the Frost Relic active slow area
	 * (2.0 expands 2 blocks below feet and 2 blocks above).
	 */
	public double frost_relic_vertical_radius = 2.0;

	/**
	 * Horizontal radius (X and Z) in blocks around the player for the Flame Relic active burn area.
	 */
	public double flame_relic_horizontal_radius = 8.0;

	/**
	 * Vertical reach (Y) in blocks below and above the player for the Flame Relic active burn area.
	 */
	public double flame_relic_vertical_radius = 2.0;

	/**
	 * Fraction of target's CURRENT health dealt per second by the Flame Relic burn effect (0.02 = 2%).
	 */
	public double flame_relic_burn_current_health_percent = 0.02;

	/**
	 * Horizontal radius (X and Z) in blocks around the player for the Arcana Relic active target scan.
	 */
	public double arcana_relic_horizontal_radius = 8.0;

	/**
	 * Vertical reach (Y) in blocks below and above the player for the Arcana Relic active target scan.
	 */
	public double arcana_relic_vertical_radius = 2.0;

	/**
	 * Maximum number of mobs (sorted from nearest to farthest) hit by the Arcana Relic active skill.
	 */
	public int arcana_relic_max_targets = 3;

	/**
	 * Percentage of extra damage taken by entities afflicted with {@code morerpgitem:soften} (0.20 = +20%).
	 */
	public double soften_damage_taken_percent = 0.20;

	/**
	 * Default duration in seconds when applying {@code morerpgitem:soften} via helper methods.
	 */
	public double soften_default_duration_seconds = 4.0;

	/**
	 * Horizontal radius (X and Z) in blocks around the player for the Earth Relic active soften area.
	 */
	public double earth_relic_horizontal_radius = 8.0;

	/**
	 * Vertical reach (Y) in blocks below and above the player for the Earth Relic active soften area.
	 */
	public double earth_relic_vertical_radius = 2.0;

	/**
	 * Duration in seconds of the Soften effect applied by the Earth Relic active skill.
	 */
	public double earth_relic_soften_duration_seconds = 4.0;

	/**
	 * Horizontal radius (X and Z) in blocks around the player for the Water Relic active wave area.
	 */
	public double water_relic_horizontal_radius = 4.0;

	/**
	 * Vertical reach (Y) in blocks below and above the player for the Water Relic active wave area.
	 */
	public double water_relic_vertical_radius = 2.0;

	/**
	 * Knockback strength applied by the Water Relic active wave (~1.65 pushes ~4 blocks).
	 */
	public double water_relic_knockback_strength = 1.65;

	/**
	 * Duration in seconds of the Weakness effect applied by the Water Relic active wave.
	 */
	public double water_relic_weakness_duration_seconds = 4.0;

	/**
	 * Fraction of outgoing damage reduced on entities afflicted with {@code morerpgitem:water_relic_weakness} (0.60 = -60%).
	 */
	public double water_relic_weakness_damage_reduction_percent = 0.60;

	/**
	 * Horizontal radius (X and Z) in blocks around the player for the Air Relic active launch area.
	 */
	public double air_relic_horizontal_radius = 8.0;

	/**
	 * Vertical reach (Y) in blocks below and above the player for the Air Relic active launch area.
	 */
	public double air_relic_vertical_radius = 2.0;

	/**
	 * Upward velocity applied to mobs by the Air Relic (~0.80 launches ~4 blocks high).
	 */
	public double air_relic_launch_velocity = 0.80;

	/**
	 * Delay in seconds before launched mobs explode with Air damage.
	 */
	public double air_relic_explosion_delay_seconds = 3.0;

	/**
	 * Explosion radius in blocks around each launched mob for the Air Relic delayed explosion.
	 */
	public double air_relic_explosion_radius = 3.0;

	/**
	 * Air Power multiplier for the Air Relic delayed explosion damage (0.50 = 50% of Air Power).
	 */
	public double air_relic_explosion_power_coefficient = 0.50;

	/**
	 * Horizontal radius (X and Z) in blocks around the player for the Holy Relic active area.
	 */
	public double holy_relic_horizontal_radius = 8.0;

	/**
	 * Vertical reach (Y) in blocks below and above the player for the Holy Relic active area.
	 */
	public double holy_relic_vertical_radius = 2.0;

	/**
	 * Healing Power multiplier for the Holy Relic heal on caster and pets/allies.
	 */
	public double holy_relic_heal_coefficient = 0.80;

	/**
	 * Healing Power multiplier for the Holy Relic damage on surrounding enemies.
	 */
	public double holy_relic_damage_coefficient = 0.75;

	/**
	 * Horizontal radius (X and Z) in blocks around the player for Heart of Courage enemy count.
	 */
	public double heart_of_courage_horizontal_radius = 8.0;

	/**
	 * Vertical reach (Y) in blocks below and above the player for Heart of Courage enemy count.
	 */
	public double heart_of_courage_vertical_radius = 2.0;

	/**
	 * Maximum stacks (1 Armor and 1 Armor Toughness per enemy) granted by Heart of Courage.
	 */
	public int heart_of_courage_max_stacks = 6;

	/**
	 * Duration in seconds of the Courage buff granted by Heart of Courage.
	 */
	public double heart_of_courage_duration_seconds = 8.0;

	/**
	 * Duration in seconds of the Lifesteal buff granted by Heart of Warrior.
	 */
	public double heart_of_warrior_duration_seconds = 8.0;

	/**
	 * Fraction of current health sacrificed by Heart of Berserker on activation (0.20 = 20%, bypasses absorption).
	 */
	public double heart_of_berserker_health_cost_percent = 0.20;

	/**
	 * Duration in seconds of the Rage Power buff granted by Heart of Berserker.
	 */
	public double heart_of_berserker_duration_seconds = 8.0;

	/**
	 * Duration in seconds of the Draw Speed and Arrow Velocity buff granted by Archer's Charm.
	 */
	public double glove_of_archer_duration_seconds = 8.0;

	/**
	 * Max duration in seconds that Archer's Charm's next-roll distance buff lasts if unused.
	 */
	public double glove_of_archer_roll_buff_duration_seconds = 15.0;

	/**
	 * Duration in seconds of the Ranged Damage and Critical Chance buff granted by Medal of War Archer.
	 */
	public double medal_of_war_archer_duration_seconds = 8.0;

	/**
	 * Fraction of max health healed by Medal of War Archer on activation (0.20 = 20%).
	 */
	public double medal_of_war_archer_heal_max_health_percent = 0.20;

	/**
	 * Duration in seconds of the Critical Damage, Draw Speed, and Arrow Velocity buff granted by Ocular of Deadeye.
	 */
	public double ocular_of_deadeye_duration_seconds = 8.0;

	/**
	 * Duration in seconds of the Frost Power buff granted by Tundra Relic.
	 */
	public double tundra_relic_frost_power_duration_seconds = 8.0;

	/**
	 * Duration in seconds of the movement speed and frost-imbued arrow window granted by Tundra Relic.
	 */
	public double tundra_relic_arrow_buff_duration_seconds = 4.0;

	/**
	 * Duration in seconds of the Tundra Chill slow applied by Tundra Relic arrows.
	 */
	public double tundra_relic_slow_duration_seconds = 4.0;

	/**
	 * Horizontal radius (X and Z) in blocks around the player for Musical Note of Bard's anthem buff.
	 */
	public double musical_note_of_bard_horizontal_radius = 8.0;

	/**
	 * Vertical reach (Y) in blocks below and above the player for Musical Note of Bard's anthem buff.
	 */
	public double musical_note_of_bard_vertical_radius = 2.0;

	/**
	 * Duration in seconds of the Anthem buff granted by Musical Note of Bard.
	 */
	public double musical_note_of_bard_duration_seconds = 8.0;

	/**
	 * Duration in seconds of the Focus buff granted by Certificate of Force Master.
	 */
	public double certificate_of_force_master_duration_seconds = 8.0;

	/**
	 * Chance (0.15 = 15%) for attacks to stun enemies while Certificate of Force Master's Focus buff is active.
	 */
	public double certificate_of_force_master_stun_chance = 0.15;

	/**
	 * Stun duration in seconds triggered by Certificate of Force Master's Focus buff.
	 */
	public double certificate_of_force_master_stun_duration_seconds = 1.5;

	/**
	 * Duration in seconds of the Adrenaline and Spell Haste buff granted by Moon Stone of Witcher.
	 */
	public double moon_stone_of_witcher_duration_seconds = 8.0;

	/**
	 * Maximum teleport range in blocks for Poison of Rogue's ambush.
	 */
	public double poison_of_rogue_teleport_range = 12.0;

	/**
	 * Duration in seconds of the Armor Shred debuff and Lethal Ambush buff from Poison of Rogue.
	 */
	public double poison_of_rogue_duration_seconds = 5.0;

	/**
	 * Number of normal attacks guaranteed to critically strike during Lethal Ambush.
	 */
	public int poison_of_rogue_crit_attacks = 2;

	/**
	 * Percentage of total armor reduced by Armor Shred (0.30 = -30%).
	 */
	public double armor_shred_percent = 0.30;

	/**
	 * Optional flat armor reduction added by Armor Shred (0.0 = none).
	 */
	public double armor_shred_flat = 0.0;

	/**
	 * Number of Zombies summoned by Banner of Command.
	 */
	public int banner_of_command_summon_count = 3;

	/**
	 * Duration in seconds before summoned Zombies despawn.
	 */
	public double banner_of_command_duration_seconds = 15.0;

	/**
	 * Max health multiplier applied to Zombies summoned by Banner of Command (3.0 = 3x health).
	 */
	public double banner_of_command_health_multiplier = 3.0;

	/**
	 * Base attack damage of Zombies summoned by Banner of Command.
	 */
	public double banner_of_command_attack_damage = 10.0;

	/**
	 * Generic spell power bonus applied to Zombies summoned by Banner of Command.
	 */
	public double banner_of_command_spell_power = 10.0;

	/**
	 * Suppression rating (magic resistance) applied to Zombies summoned by Banner of Command.
	 */
	public double banner_of_command_suppression_rating = 5.0;

	/**
	 * Maximum range in blocks for summoned Zombies to prioritize targets attacked by the owner.
	 */
	public double banner_of_command_aggro_range = 24.0;

	/**
	 * Delay in seconds before Shadow Cloak teleports the user back to their shadow remnant.
	 */
	public double shadow_cloak_recall_delay_seconds = 6.0;

	/**
	 * Duration in seconds of the +15% Spell Haste buff from Magician Cloak.
	 */
	public double magician_cloak_duration_seconds = 8.0;

	/**
	 * Backward dash distance (~6 blocks) when activating Zephyr Cloak.
	 */
	public double zephyr_cloak_dash_distance = 6.0;

	/**
	 * Duration in seconds of the +20% Evasion buff from Zephyr Cloak.
	 */
	public double zephyr_cloak_evasion_duration_seconds = 4.0;

	/**
	 * Duration in seconds of the -15% Damage Taken buff from Wooden Back Shield.
	 */
	public double wooden_back_shield_duration_seconds = 5.0;

	/**
	 * Duration in seconds of the passive -30% Attack Speed debuff inflicted on attackers by Shield of the Lost.
	 */
	public double shield_of_the_lost_fatigue_duration_seconds = 4.0;

	/**
	 * Duration in seconds of the active reactive ward on Shield of the Lost.
	 */
	public double shield_of_the_lost_ward_duration_seconds = 8.0;

	/**
	 * Duration in seconds of the -20% Movement Speed slow inflicted on attackers during Shield of the Lost's active ward.
	 */
	public double shield_of_the_lost_slow_duration_seconds = 4.0;

	/**
	 * Duration in seconds of Demonic Mask's active frenzy buff (+20% Speed, -10% Damage Taken, on-hit Incinerate).
	 */
	public double demonic_mask_duration_seconds = 6.0;

	/**
	 * Duration in seconds of the Incinerate (-40% Healing Received) debuff inflicted by Demonic Mask.
	 */
	public double incinerate_duration_seconds = 4.0;

	/**
	 * Horizontal radius (X and Z) in blocks around the user for Flower Widget's cleanse and heal.
	 */
	public double flower_widget_horizontal_radius = 4.0;

	/**
	 * Vertical reach (Y) in blocks below and above the user for Flower Widget's cleanse and heal.
	 */
	public double flower_widget_vertical_radius = 2.0;

	/**
	 * Duration in seconds of the stacking slow debuff inflicted on normal attacks by Iceborn Gauntlet.
	 */
	public double iceborn_gauntlet_slow_duration_seconds = 4.0;

	/**
	 * Maximum stack count (-20% Movement Speed per stack) for Iceborn Gauntlet's slow.
	 */
	public int iceborn_gauntlet_max_stacks = 2;

	/**
	 * Duration in seconds of GaunBow Companion's doubled-stats buff triggered on critical hit.
	 */
	public double gaunbow_companion_buff_duration_seconds = 3.0;

	/**
	 * Internal cooldown in seconds before GaunBow Companion's critical-hit buff can trigger again.
	 */
	public double gaunbow_companion_cooldown_seconds = 5.0;

	/**
	 * Fraction of total Spell Power converted to flat Armor by Mage Armguard (0.10 = 10%).
	 */
	public double mage_armguard_spell_power_to_armor_ratio = 0.10;

	/**
	 * Horizontal XZ radius in blocks for Diadem of Song's healing-received aura.
	 */
	public double diadem_of_song_horizontal_radius = 10.0;

	/**
	 * Vertical Y radius in blocks for Diadem of Song's healing-received aura.
	 */
	public double diadem_of_song_vertical_radius = 2.0;

	/**
	 * Duration in seconds of Diadem of Song's refreshed aura effect.
	 */
	public double diadem_of_song_aura_duration_seconds = 2.0;

	/**
	 * Movement speed multiplier bonus granted by Diadem of Guardian while raising a shield.
	 */
	public double diadem_of_guardian_shield_speed_bonus = 0.20;

	/**
	 * Knockback resistance bonus granted by Diadem of Guardian while raising a shield (0.20 = 20%).
	 */
	public double diadem_of_guardian_shield_knockback_resistance_bonus = 0.20;

	/**
	 * Delay in seconds before Eternity Belt revives the wearer at their death position.
	 */
	public double eternity_belt_revive_delay_seconds = 2.0;

	/**
	 * Health restored when Eternity Belt revives the wearer (8.0 = 4 hearts).
	 */
	public double eternity_belt_revive_health = 8.0;

	/**
	 * Cooldown in seconds for Eternity Belt's death-prevention revive effect.
	 */
	public double eternity_belt_cooldown_seconds = 360.0;

	/**
	 * Fraction of target's current health dealt as bonus damage by Fafnir Red Sword (0.01 = 1%).
	 */
	public double fafnir_red_sword_current_health_damage_ratio = 0.01;

	/**
	 * Internal cooldown in seconds for Fafnir Red Sword's bonus damage passive.
	 */
	public double fafnir_red_sword_cooldown_seconds = 1.0;

	/**
	 * Duration in seconds of Longinus Glaive's Shatter armor-reduction debuff.
	 */
	public double longinus_glaive_shatter_duration_seconds = 5.0;

	/**
	 * Maximum stacks of Longinus Glaive's Shatter debuff (each stack = -6% Armor).
	 */
	public int longinus_glaive_shatter_max_stacks = 5;

	/**
	 * Internal cooldown in seconds for applying/stacking Longinus Glaive's Shatter debuff.
	 */
	public double longinus_glaive_shatter_cooldown_seconds = 0.3;

	/**
	 * Proc chance on direct hit for The Dinister's Dispel damage-reduction buff (0.20 = 20%).
	 */
	public double the_dinister_dispel_proc_chance = 0.20;

	/**
	 * Duration in seconds of The Dinister's Dispel damage-reduction buff.
	 */
	public double the_dinister_dispel_duration_seconds = 5.0;

	/**
	 * Cooldown in seconds for The Dinister's Dispel passive proc.
	 */
	public double the_dinister_dispel_cooldown_seconds = 20.0;

	/**
	 * Flat target Armor ignored on direct attacks with Rank Breaker.
	 */
	public double rank_breaker_armor_penetration = 8.5;

	/**
	 * Duration in seconds of Clave Santi's Gift of the Swift movement-speed buff after landing a critical hit.
	 */
	public double clave_santi_swift_duration_seconds = 2.0;

	/**
	 * Duration in seconds of Curse of Death's Soul Hunt mark applied by skill or spell damage.
	 */
	public double curse_of_death_soul_prison_duration_seconds = 5.0;

	/**
	 * Extra critical damage multiplier granted on critical normal attacks against Soul Hunt targets (0.20 = +20%).
	 */
	public double curse_of_death_bonus_crit_damage = 0.20;

	/**
	 * Cooldown in seconds for Curse of Death's bonus critical damage on Soul Hunt targets.
	 */
	public double curse_of_death_cooldown_seconds = 8.0;

	/**
	 * Duration in seconds of Frost Hammer's -20% enemy movement slow on hit.
	 */
	public double frost_hammer_slow_duration_seconds = 2.0;

	/**
	 * Duration in seconds of Frost Hammer's +10% wielder movement speed buff on hit.
	 */
	public double frost_hammer_speed_duration_seconds = 2.0;

	/**
	 * Fraction of attacker's Attack Damage dealt as bonus damage on Frost Hammer normal attacks (0.20 = 20%).
	 */
	public double frost_hammer_bonus_attack_damage_ratio = 0.20;

	/**
	 * Cooldown in seconds for Frost Hammer's bonus normal-attack damage.
	 */
	public double frost_hammer_bonus_damage_cooldown_seconds = 6.5;

	/**
	 * Horizontal half-extent in blocks for HullBreaker's 5x5 ally armor aura (2.5 -> 5x5 area).
	 */
	public double hullbreaker_aura_horizontal_radius = 2.5;

	/**
	 * Vertical half-extent in blocks for HullBreaker's ally armor aura.
	 */
	public double hullbreaker_aura_vertical_radius = 2.5;

	/**
	 * Duration in seconds of HullBreaker's refreshed ally aura buff.
	 */
	public double hullbreaker_aura_duration_seconds = 2.0;

	/**
	 * Number of direct hits required to trigger HullBreaker's shockwave launch and bonus damage.
	 */
	public int hullbreaker_slam_hit_interval = 5;

	/**
	 * Horizontal half-extent in blocks around the hit target for HullBreaker's 3x3 shockwave (1.5 -> 3x3 area).
	 */
	public double hullbreaker_slam_horizontal_radius = 1.5;

	/**
	 * Vertical half-extent in blocks around the hit target for HullBreaker's shockwave.
	 */
	public double hullbreaker_slam_vertical_radius = 2.0;

	/**
	 * Upward launch velocity applied by HullBreaker's 5th-hit shockwave (~0.80 launches ~4 blocks high).
	 */
	public double hullbreaker_slam_launch_velocity = 0.80;

	/**
	 * Fraction of wielder's Max Health dealt as bonus shockwave damage on HullBreaker's 5th hit (0.20 = 20%).
	 */
	public double hullbreaker_slam_max_health_damage_ratio = 0.20;

	/**
	 * Number of normal attacks required to trigger Eclipse's Rising Moon passive.
	 */
	public int eclipse_hit_interval = 3;

	/**
	 * Fraction of attacker's Attack Damage dealt as bonus damage by Eclipse's Rising Moon (0.20 = 20%).
	 */
	public double eclipse_bonus_attack_damage_ratio = 0.20;

	/**
	 * Fraction of attacker's Attack Damage granted as golden Absorption hearts by Eclipse's Rising Moon (0.10 = 10%).
	 */
	public double eclipse_absorption_attack_damage_ratio = 0.10;

	/**
	 * Duration in seconds of Eclipse's Rising Moon golden Absorption hearts.
	 */
	public double eclipse_absorption_duration_seconds = 5.0;

	/**
	 * Cooldown in seconds for Eclipse's Rising Moon passive.
	 */
	public double eclipse_cooldown_seconds = 20.0;

	/**
	 * Multiplier applied to Attack Speed to grant bonus Critical Chance and Evasion Chance while wielding Phantom Dancer
	 * (0.04 = +4% Crit Chance and +4% Evasion Chance per 1.0 Attack Speed, e.g. 2.2 AS -> +8.8%).
	 */
	public double phantom_dancer_speed_to_crit_evasion_multiplier = 0.04;

	/**
	 * Cooldown in seconds for Sundered Sky's guaranteed critical strike and missing-health heal.
	 */
	public double sundered_sky_cooldown_seconds = 4.0;

	/**
	 * Fraction of missing health healed when Sundered Sky triggers (0.20 = 20%).
	 */
	public double sundered_sky_missing_health_heal_ratio = 0.20;

	/**
	 * Bonus Attack Damage multiplier granted by Umbral Glaive's Umbra passive in darkness or under shelter (0.10 = +10%).
	 */
	public double umbral_glaive_darkness_attack_damage_bonus = 0.10;

	/**
	 * Bonus damage multiplier against Undead mobs while Umbral Glaive's Umbra passive is active (0.10 = +10%).
	 */
	public double umbral_glaive_undead_damage_bonus = 0.10;

	/**
	 * Max health execute threshold ratio for Death Sickle's Swipe weapon skill (0.10 = <=10% Max Health).
	 */
	public double death_sickle_execute_max_health_ratio = 0.10;

	/**
	 * Max execute damage cap dealt by Death Sickle's Swipe skill (200.0 = max 200 damage).
	 */
	public double death_sickle_execute_max_damage = 200.0;

	/**
	 * Fraction of active spell/skill cooldowns reduced immediately when killing a mob with Essence Reaver (0.10 = 10%).
	 */
	public double essence_reaver_cooldown_reduction_ratio = 0.10;

	/**
	 * Duration in seconds of the Incinerate debuff applied on hit by Night Harvester.
	 */
	public double night_harvester_incinerate_duration_seconds = 4.0;

	/**
	 * Stun duration in seconds inflicted by Night Harvester when hitting an Incinerated target.
	 */
	public double night_harvester_stun_duration_seconds = 1.0;

	/**
	 * Bonus Attack Range granted by Night Harvester after stunning an Incinerated target.
	 */
	public double night_harvester_reach_bonus = 1.0;

	/**
	 * Duration in seconds of Night Harvester's bonus Attack Range buff.
	 */
	public double night_harvester_reach_duration_seconds = 4.0;

	/**
	 * Cooldown in seconds for Night Harvester's stun + bonus reach passive proc.
	 */
	public double night_harvester_cooldown_seconds = 8.0;

	/**
	 * Horizontal & vertical AoE cleave radius around the hit target for Tiamat and Ravenous Hydra (1.0 = 1 block).
	 */
	public double cleave_splash_radius_blocks = 1.0;

	/**
	 * Fraction of Attack Damage dealt in the 1-block AoE by Tiamat and Ravenous Hydra (0.30 = 30% Atk Dmg).
	 */
	public double cleave_splash_attack_damage_ratio = 0.30;

	/**
	 * Cooldown in seconds for Tiamat and Ravenous Hydra's 1-block AoE cleave passive.
	 */
	public double cleave_splash_cooldown_seconds = 2.0;

	/**
	 * Proc chance on normal attack for Gallant Rapier's heal (0.10 = 10%).
	 */
	public double gallant_rapier_heal_chance = 0.10;

	/**
	 * Fraction of Max Health healed by Gallant Rapier when triggered (0.10 = 10% Max Health).
	 */
	public double gallant_rapier_heal_max_health_ratio = 0.10;

	/**
	 * Cooldown in seconds after Gallant Rapier's heal triggers.
	 */
	public double gallant_rapier_cooldown_seconds = 3.0;

	/**
	 * Normal-attack hit interval for Disciplined Rapier's bonus damage passive.
	 */
	public int disciplined_rapier_hit_interval = 4;

	/**
	 * Fraction of target's Max Health dealt as bonus damage by Disciplined Rapier (0.03 = 3% Max Health).
	 */
	public double disciplined_rapier_target_max_health_ratio = 0.03;

	/**
	 * Cooldown in seconds for Disciplined Rapier's bonus damage passive.
	 */
	public double disciplined_rapier_cooldown_seconds = 15.0;

	/**
	 * Fraction of wielder's Armor dealt in a 1-block AoE around the target by Gore Drinker (0.30 = 30% Armor).
	 */
	public double gore_drinker_armor_damage_ratio = 0.30;

	/**
	 * Radius in blocks around the target for Gore Drinker's Armor splash.
	 */
	public double gore_drinker_radius_blocks = 1.0;

	/**
	 * Cooldown in seconds for Gore Drinker's Armor splash passive.
	 */
	public double gore_drinker_cooldown_seconds = 2.0;

	/**
	 * Duration in seconds of Stripe Breaker's +50% Movement Speed buff after blocking an attack with a shield.
	 */
	public double stripe_breaker_speed_duration_seconds = 3.0;

	/**
	 * Radius in blocks around the wielder for Stripe Breaker's counter-shockwave after blocking (2.0 = 2 blocks).
	 */
	public double stripe_breaker_radius_blocks = 2.0;

	/**
	 * Fraction of wielder's Attack Damage dealt by Stripe Breaker's counter-shockwave (0.10 = 10%).
	 */
	public double stripe_breaker_attack_damage_ratio = 0.10;

	/**
	 * Cooldown in seconds for Stripe Breaker's shield-block counter passive.
	 */
	public double stripe_breaker_cooldown_seconds = 10.0;

	/**
	 * Consecutive normal-attack interval for Gnoll Cleaver to grant a Rage Power stack.
	 */
	public int gnoll_cleaver_hit_interval = 3;

	/**
	 * Maximum stacks (+1% Rage Power per stack) for Gnoll Cleaver.
	 */
	public int gnoll_cleaver_max_stacks = 5;

	/**
	 * Inactivity window in seconds before Gnoll Cleaver's stacks and hit counter reset.
	 */
	public double gnoll_cleaver_inactivity_seconds = 3.0;

	/**
	 * Duration in seconds of Hyoga Edge's -15% Movement Speed slow on enemies.
	 */
	public double hyoga_edge_slow_duration_seconds = 3.0;

	/**
	 * Maximum stacks (+0.05 Attack Speed per stack) for Hyoga Edge.
	 */
	public int hyoga_edge_max_stacks = 5;

	/**
	 * Inactivity window in seconds before Hyoga Edge's attack-speed stacks expire.
	 */
	public double hyoga_edge_inactivity_seconds = 3.0;

	/**
	 * Consecutive normal-attack interval for Black Hole Gauntlet's bonus Arcane damage proc.
	 */
	public int black_hole_gauntlet_hit_interval = 2;

	/**
	 * Fraction of (Arcane Power + Soul Power) dealt as bonus Arcane damage by Black Hole Gauntlet (0.20 = 20%).
	 */
	public double black_hole_gauntlet_power_ratio = 0.20;

	/**
	 * Maximum stacks (+5% Attack Speed & +5% Movement Speed per stack) for Devil Handshake.
	 */
	public int devil_handshake_max_stacks = 5;

	/**
	 * Inactivity window in seconds before Devil Handshake's stacks expire.
	 */
	public double devil_handshake_inactivity_seconds = 3.0;

	/**
	 * Fraction of target Max Health dealt per second by Mortal Reminder's Bleed (0.002 = 0.2%).
	 */
	public double mortal_reminder_bleed_max_health_percent = 0.002;

	/**
	 * Duration in seconds of Mortal Reminder's Bleed debuff.
	 */
	public double mortal_reminder_bleed_duration_seconds = 10.0;

	/**
	 * Cooldown in seconds for Mortal Reminder's Bleed application.
	 */
	public double mortal_reminder_bleed_cooldown_seconds = 15.0;

	/**
	 * Duration in seconds of Mortal Reminder's Incinerate debuff.
	 */
	public double mortal_reminder_incinerate_duration_seconds = 4.0;

	/**
	 * Velocity multiplier applied to Ecliping Bow's empowered arrow (1.75 = 175% speed).
	 */
	public double ecliping_bow_empowered_velocity_multiplier = 1.75;

	/**
	 * Cooldown in seconds for Ecliping Bow's empowered arrow after hitting a LivingEntity.
	 */
	public double ecliping_bow_cooldown_seconds = 5.0;

	/**
	 * Chance for Dominik's Regards to fire an extra arrow (0.20 = 20%).
	 */
	public double dominiks_regards_extra_arrow_chance = 0.20;

	/**
	 * Flat Armor Penetration gained per hit stack on Terminus.
	 */
	public double terminus_armor_pen_per_stack = 0.5;

	/**
	 * Arrow Velocity gained per hit stack on Terminus.
	 */
	public double terminus_velocity_per_stack = 0.025;

	/**
	 * Maximum stack count for Terminus.
	 */
	public int terminus_max_stacks = 20;

	/**
	 * Inactivity window in seconds before Terminus stacks reset to 0.
	 */
	public double terminus_inactivity_seconds = 5.0;

	/**
	 * Maximum lifetime in seconds for tracked empowered bow arrows before cleanup/removal.
	 */
	public double ranged_empowered_arrow_timeout_seconds = 10.0;

	/**
	 * Chance on shot for Inferno Harp Crossbow to trigger its empowered volley (1.0 = 100%).
	 */
	public double inferno_harp_crossbow_proc_chance = 1.0;

	/**
	 * Duration in seconds of Inferno Harp Crossbow's ally buff.
	 */
	public double inferno_harp_crossbow_buff_duration_seconds = 10.0;

	/**
	 * Duration in seconds of Inferno Harp Crossbow's vulnerability mark on hit targets.
	 */
	public double inferno_harp_crossbow_mark_duration_seconds = 10.0;

	/**
	 * Bonus Ranged and Spell damage taken by targets marked by Inferno Harp Crossbow (0.15 = +15%).
	 */
	public double inferno_harp_crossbow_mark_damage_bonus = 0.15;

	/**
	 * Cooldown in seconds for Inferno Harp Crossbow's empowered shot.
	 */
	public double inferno_harp_crossbow_cooldown_seconds = 20.0;

	/**
	 * Horizontal and vertical radius in blocks (4.0 = 4x4 area around shooter) for Inferno Harp Crossbow's ally buff.
	 */
	public double inferno_harp_crossbow_radius_blocks = 4.0;

	/**
	 * Divisor applied to the shooter's Arcane Spell Power for Inferno Harp Crossbow's ally attack speed bonus.
	 */
	public double inferno_harp_crossbow_arcane_attack_speed_divisor = 100.0;

	/**
	 * Duration in seconds of Poison IV applied on hit by Venominaga Harp Crossbow.
	 */
	public double venominaga_harp_crossbow_poison_duration_seconds = 5.0;

	/**
	 * Amplifier of Poison applied on hit by Venominaga Harp Crossbow (3 = Poison IV).
	 */
	public int venominaga_harp_crossbow_poison_amplifier = 3;

	/**
	 * Duration in seconds of ARMOR_SHRED applied on hit by Venominaga Harp Crossbow.
	 */
	public double venominaga_harp_crossbow_armor_shred_duration_seconds = 5.0;

	/**
	 * Duration in seconds of Venominaga Harp Crossbow's +15% healing effectiveness buff for nearby allies.
	 */
	public double venominaga_harp_crossbow_buff_duration_seconds = 10.0;

	/**
	 * Fraction of the shooter's Healing Spell Power restored as health to nearby allies (0.20 = 20%).
	 */
	public double venominaga_harp_crossbow_heal_power_ratio = 0.20;

	/**
	 * Cooldown in seconds for Venominaga Harp Crossbow's on-hit debuff, heal, and ally buff proc.
	 */
	public double venominaga_harp_crossbow_cooldown_seconds = 20.0;

	/**
	 * Horizontal and vertical radius in blocks (4.0 = 4x4 area around shooter) for Venominaga Harp Crossbow's ally buff/heal.
	 */
	public double venominaga_harp_crossbow_radius_blocks = 4.0;

	/**
	 * Burn duration in seconds applied to enemies hit by skill/spell damage while wielding Lyre of Burning Sun.
	 */
	public double lyre_of_burning_sun_burn_seconds = 2.0;

	/**
	 * Incinerate duration in seconds applied to enemies hit by skill/spell damage while wielding Lyre of Burning Sun.
	 */
	public double lyre_of_burning_sun_incinerate_seconds = 2.0;

	/**
	 * Chance on skill/spell damage for Lyre of Burning Sun to heal nearby allies (0.25 = 25%).
	 */
	public double lyre_of_burning_sun_heal_chance = 0.25;

	/**
	 * Healing Power ratio restored by Lyre of Burning Sun's heal proc (0.15 = 15%).
	 */
	public double lyre_of_burning_sun_heal_power_ratio = 0.15;

	/**
	 * Cooldown in seconds after Lyre of Burning Sun's heal proc triggers.
	 */
	public double lyre_of_burning_sun_heal_cooldown_seconds = 10.0;

	/**
	 * Horizontal and vertical radius in blocks (4.0 = 4x4 area) for Lyre of Burning Sun's heal and particles.
	 */
	public double lyre_of_burning_sun_radius_blocks = 4.0;

	/**
	 * Duration in seconds of Weakness I applied to enemies hit by skill/spell damage while wielding Lyre of Chaos.
	 */
	public double lyre_of_chaos_weakness_duration_seconds = 3.0;

	/**
	 * Chance on skill/spell damage for Lyre of Chaos to heal and grant Evasion Chance (0.25 = 25%).
	 */
	public double lyre_of_chaos_proc_chance = 0.25;

	/**
	 * Healing Power ratio restored by Lyre of Chaos's proc (0.10 = 10%).
	 */
	public double lyre_of_chaos_heal_power_ratio = 0.10;

	/**
	 * Duration in seconds of Lyre of Chaos's +15% Evasion Chance buff.
	 */
	public double lyre_of_chaos_evasion_duration_seconds = 5.0;

	/**
	 * Cooldown in seconds after Lyre of Chaos's heal/evasion proc triggers.
	 */
	public double lyre_of_chaos_proc_cooldown_seconds = 5.0;

	/**
	 * Horizontal and vertical radius in blocks (4.0 = 4x4 area) for Lyre of Chaos's heal, buff, and particles.
	 */
	public double lyre_of_chaos_radius_blocks = 4.0;

	/**
	 * Target HP threshold for Anubis's execute bonus damage (0.50 = <=50% HP).
	 */
	public double anubis_sword_execute_hp_threshold = 0.50;

	/**
	 * Bonus damage multiplier dealt by Anubis against targets at or below 50% HP (0.30 = +30%).
	 */
	public double anubis_sword_execute_bonus_ratio = 0.30;

	/**
	 * Cooldown in seconds for Anubis's <=50% HP bonus damage proc.
	 */
	public double anubis_sword_execute_cooldown_seconds = 10.0;

	/**
	 * Bonus damage ratio dealt by Anubis on normal hits against Silver Vulnerable targets (0.25 = +25%).
	 */
	public double anubis_sword_silver_vulnerable_bonus_ratio = 0.25;

	/**
	 * Cooldown in seconds for Anubis's Silver Vulnerable bonus damage proc.
	 */
	public double anubis_sword_silver_vulnerable_cooldown_seconds = 1.0;

	/**
	 * Maximum stacks for Osiris's stacking combat buff (each stack = +2% Attack Damage, +2% Lifesteal, +1% Armor Pen).
	 */
	public int osiris_sword_max_stacks = 12;

	/**
	 * Cooldown in seconds between Osiris stack gains on normal hits.
	 */
	public double osiris_sword_stack_cooldown_seconds = 1.0;

	/**
	 * Inactivity duration in seconds before Osiris's stacking buff expires.
	 */
	public double osiris_sword_inactivity_seconds = 3.0;

	/**
	 * Proc chance on skill/spell damage for Lute of Destruction's wind charge burst (0.25 = 25%).
	 */
	public double lute_of_destruction_proc_chance = 0.25;

	/**
	 * Arcane Power ratio for Lute of Destruction's wind burst Arcane damage (0.20 = 20%).
	 */
	public double lute_of_destruction_arcane_ratio = 0.20;

	/**
	 * Healing Power ratio for Lute of Destruction's wind burst Arcane damage (0.10 = 10%).
	 */
	public double lute_of_destruction_healing_ratio = 0.10;

	/**
	 * Stun duration in seconds applied by Lute of Destruction's wind burst.
	 */
	public double lute_of_destruction_stun_seconds = 0.5;

	/**
	 * Cooldown in seconds for Lute of Destruction's wind burst passive.
	 */
	public double lute_of_destruction_cooldown_seconds = 5.0;

	/**
	 * Proc chance on skill/spell damage for Lute of Heaven's magma meteor (0.25 = 25%).
	 */
	public double lute_of_heaven_proc_chance = 0.25;

	/**
	 * Arcane Power ratio for Lute of Heaven's meteor Arcane damage (0.50 = 50%).
	 */
	public double lute_of_heaven_arcane_ratio = 0.50;

	/**
	 * Healing Power ratio for Lute of Heaven's meteor Arcane damage (0.10 = 10%).
	 */
	public double lute_of_heaven_healing_ratio = 0.10;

	/**
	 * Duration in seconds of Lute of Heaven's -1 Armor / -1 Magic Resistance debuff.
	 */
	public double lute_of_heaven_shred_duration_seconds = 6.0;

	/**
	 * Cooldown in seconds for Lute of Heaven's meteor passive.
	 */
	public double lute_of_heaven_cooldown_seconds = 5.0;

	public double blackfire_torch_proc_chance = 0.20;
	public double blackfire_torch_burn_duration_seconds = 6.0;
	public double blackfire_torch_power_dps_ratio = 0.10;
	public double blackfire_torch_cooldown_seconds = 15.0;

	public double seraphs_embrace_heal_proc_chance = 0.20;
	public double seraphs_embrace_absorption_healing_ratio = 0.10;
	public double seraphs_embrace_absorption_duration_seconds = 10.0;
	public double seraphs_embrace_heal_cooldown_seconds = 30.0;
	public double seraphs_embrace_lightning_proc_chance = 0.20;
	public double seraphs_embrace_lightning_max_hp_per_power_percent = 0.25;
	public double seraphs_embrace_lightning_cooldown_seconds = 30.0;

	public double blizzard_rod_frost_proc_chance = 0.20;
	public double blizzard_rod_frost_slow_duration_seconds = 5.0;
	public double blizzard_rod_frost_bonus_ratio = 0.60;
	public double blizzard_rod_frost_cooldown_seconds = 15.0;
	public double blizzard_rod_air_proc_chance = 0.20;
	public double blizzard_rod_air_crit_duration_seconds = 5.0;
	public double blizzard_rod_air_fatigue_duration_seconds = 4.0;
	public double blizzard_rod_air_cooldown_seconds = 15.0;

	public double gaia_power_earth_proc_chance = 0.20;
	public double gaia_power_earth_duration_seconds = 5.0;
	public double gaia_power_earth_cooldown_seconds = 20.0;
	public double gaia_power_water_proc_chance = 0.20;
	public double gaia_power_water_duration_seconds = 5.0;
	public double gaia_power_water_cooldown_seconds = 20.0;

	public double radiant_shield_block_proc_chance = 0.30;
	public double radiant_shield_duration_seconds = 5.0;
	public double radiant_shield_cooldown_seconds = 10.0;
	public double radiant_shield_radius_blocks = 4.0;

	public double wildfire_genesis_shield_block_proc_chance = 0.30;
	public double wildfire_genesis_shield_duration_seconds = 5.0;
	public double wildfire_genesis_shield_cooldown_seconds = 10.0;
	public double wildfire_genesis_shield_radius_blocks = 4.0;

	public double celestial_guard_shield_block_proc_chance = 0.30;
	public double celestial_guard_shield_duration_seconds = 5.0;
	public double celestial_guard_shield_cooldown_seconds = 10.0;
	public double celestial_guard_shield_radius_blocks = 4.0;

	/**
	 * Distance in blocks at which the 5 Harp Crossbow projectiles converge when aiming into open space.
	 */
	public double harp_crossbow_convergence_distance = 24.0;

	/**
	 * Lateral spacing in blocks between adjacent projectiles in the 5-bolt Harp Crossbow volley.
	 */
	public double harp_crossbow_side_spacing = 0.65;
}
