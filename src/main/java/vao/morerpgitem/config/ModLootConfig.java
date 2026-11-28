package vao.morerpgitem.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Configuration model for Tier 4+ dungeon chest loot injection and Dungeon Difficulty integration
 * ({@code config/morerpgitem/loot_v1.json}).
 */
public class ModLootConfig {
	/**
	 * Master toggle for applying the Dungeon Difficulty level condition on injected chest loot tables.
	 */
	public boolean enable_dungeon_difficulty_loot = true;

	/**
	 * Explicit list of Tier 4+ chest loot table IDs eligible for direct relic loot injection.
	 * RPG Series Tier 4 boss/endgame loot is also handled via {@code #rpg_series:loot_tier/tier_4_relics}.
	 */
	public List<String> high_tier_chest_tables = new ArrayList<>(List.of(
			"minecraft:chests/end_city_treasure"
	));

	/**
	 * Per-item dungeon chest drop rules keyed by full item identifier (e.g. "morerpgitem:frost_relic").
	 */
	public LinkedHashMap<String, Entry> entries = new LinkedHashMap<>();

	public static class Entry {
		public boolean enabled = true;
		public int min_dungeon_level = 4;
		public float dungeon_chest_chance = 0.15F;
		public float vanilla_high_tier_chest_chance = 0.08F;

		public Entry() {
		}

		public Entry(int minDungeonLevel, float dungeonChestChance, float vanillaHighTierChestChance) {
			this.min_dungeon_level = minDungeonLevel;
			this.dungeon_chest_chance = dungeonChestChance;
			this.vanilla_high_tier_chest_chance = vanillaHighTierChestChance;
		}
	}
}
