package vao.morerpgitem.loot;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.Item;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.compat.dungeon_difficulty.DungeonDifficultyCompat;
import vao.morerpgitem.config.ModLootConfig;
import vao.morerpgitem.item.ModRelics;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Registers custom loot conditions and injects configured Tier 4 item drops into
 * designated high-tier chests and Dungeon Difficulty Level 4+ structures/dimensions
 * so lower-tier chests and EMI Loot stay clean.
 */
public final class ModLootTables {
	private static final int DEFAULT_MIN_LEVEL = 4;
	private static final List<String> DEFAULT_HIGH_TIER_CHEST_TABLES = List.of(
			"minecraft:chests/end_city_treasure"
	);

	private record CachedIndex(RegistryWrapper.WrapperLookup registries, DungeonDifficultyCompat.HighTierLootIndex index) {
	}

	private static Map<String, ModLootConfig.Entry> createDefaultEntries() {
		Map<String, ModLootConfig.Entry> defaults = new LinkedHashMap<>();
		for (var relic : ModRelics.ENTRIES) {
			defaults.put(
					relic.id().toString(),
					new ModLootConfig.Entry(Math.max(1, relic.tier()), 0.15F, 0.08F)
			);
		}
		return defaults;
	}

	public static void register(ModLootConfig config) {
		Registry.register(Registries.LOOT_CONDITION_TYPE, DungeonDifficultyLootCondition.ID, DungeonDifficultyLootCondition.TYPE);

		if (config.high_tier_chest_tables == null) {
			config.high_tier_chest_tables = new java.util.ArrayList<>(DEFAULT_HIGH_TIER_CHEST_TABLES);
		}

		Set<Identifier> eligibleChestTables = new HashSet<>();
		for (String rawId : config.high_tier_chest_tables) {
			Identifier parsed = Identifier.tryParse(rawId);
			if (parsed != null) {
				eligibleChestTables.add(parsed);
			}
		}

		for (var defaultEntry : createDefaultEntries().entrySet()) {
			config.entries.putIfAbsent(defaultEntry.getKey(), defaultEntry.getValue());
		}

		boolean hasDungeonDifficulty = FabricLoader.getInstance().isModLoaded("dungeon_difficulty");
		AtomicReference<CachedIndex> cachedDdIndex = new AtomicReference<>();

		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			Identifier tableId = key.getValue();
			boolean isExplicitHighTier = eligibleChestTables.contains(tableId);
			int ddResolvedLevel = 0;

			if (hasDungeonDifficulty && config.enable_dungeon_difficulty_loot) {
				CachedIndex current = cachedDdIndex.get();
				if (current == null || current.registries() != registries) {
					var built = DungeonDifficultyCompat.buildHighTierLootIndex(registries);
					current = new CachedIndex(registries, built);
					cachedDdIndex.set(current);
					MoreRpgItem.LOGGER.info(
							"Indexed Dungeon Difficulty loot targets: {} exact tables, {} structures, {} mod dimensions",
							built.exactLootTableLevels().size(),
							built.structureLevels().size(),
							built.dimensionNamespaceLevels().size()
					);
				}
				ddResolvedLevel = current.index().resolveLevel(tableId);
			}

			if (!isExplicitHighTier && ddResolvedLevel < 3) {
				return;
			}

			for (var mapEntry : config.entries.entrySet()) {
				ModLootConfig.Entry rule = mapEntry.getValue();
				if (rule == null || !rule.enabled) {
					continue;
				}
				int minLevel = Math.max(1, rule.min_dungeon_level);
				if (!isExplicitHighTier && ddResolvedLevel < minLevel) {
					continue;
				}

				Identifier itemId = Identifier.tryParse(mapEntry.getKey());
				if (itemId == null) {
					continue;
				}

				Optional<Item> optionalItem = Registries.ITEM.getOrEmpty(itemId);
				if (optionalItem.isEmpty()) {
					continue;
				}
				Item item = optionalItem.get();

				if (hasDungeonDifficulty && config.enable_dungeon_difficulty_loot && rule.dungeon_chest_chance > 0.0F) {
					LootPool.Builder pool = LootPool.builder()
							.rolls(ConstantLootNumberProvider.create(1.0F))
							.conditionally(DungeonDifficultyLootCondition.builder(rule.min_dungeon_level, tableId))
							.conditionally(RandomChanceLootCondition.builder(rule.dungeon_chest_chance))
							.with(ItemEntry.builder(item));
					tableBuilder.pool(pool);
				} else if (!hasDungeonDifficulty && rule.vanilla_high_tier_chest_chance > 0.0F) {
					LootPool.Builder fallbackPool = LootPool.builder()
							.rolls(ConstantLootNumberProvider.create(1.0F))
							.conditionally(RandomChanceLootCondition.builder(rule.vanilla_high_tier_chest_chance))
							.with(ItemEntry.builder(item));
					tableBuilder.pool(fallbackPool);
				}
			}
		});

		MoreRpgItem.LOGGER.info(
				"Registered Tier 4+ loot injection for {} chest table(s) (Dungeon Difficulty loaded: {})",
				eligibleChestTables.size(),
				hasDungeonDifficulty
		);
	}

	private ModLootTables() {
	}
}
