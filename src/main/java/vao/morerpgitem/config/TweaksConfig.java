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
}
