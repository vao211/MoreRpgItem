package vao.morerpgitem.compat.dungeon_difficulty;

import net.dungeon_difficulty.DungeonDifficulty;
import net.dungeon_difficulty.config.Config;
import net.dungeon_difficulty.logic.DifficultyTypes;
import net.dungeon_difficulty.logic.PatternMatching;
import net.dungeon_difficulty.logic.ScalingGoal;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.Structure;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Isolated helper querying Dungeon Difficulty 3.9.2 zone difficulty and scanning its loaded
 * configuration to index structure, entity, and dimension reward levels for loot injection.
 * Only classloaded when the {@code dungeon_difficulty} mod is present.
 */
public final class DungeonDifficultyCompat {
	public static boolean isDungeonAtLeastLevel(
			ServerWorld world,
			BlockPos blockPos,
			@Nullable Identifier lootTableId,
			int minLevel,
			boolean requireDungeonZone
	) {
		var locationData = PatternMatching.LocationData.create(world, blockPos);
		var result = PatternMatching.getDifficultyResult(locationData, lootTableId, ScalingGoal.LOOT, world);
		if (result == null || result.difficulty() == null || !result.difficulty().isValid()) {
			return false;
		}

		var difficulty = result.difficulty();
		int effectiveLevel = Math.max(difficulty.level(), difficulty.rewardLevel());
		if (effectiveLevel < minLevel) {
			return false;
		}

		if (!requireDungeonZone) {
			return true;
		}

		boolean isDungeonType = DifficultyTypes.inherits(difficulty.type(), "dungeon") || difficulty.allowsLootScaling();
		boolean isStructureMatch = result.match() != null
				&& result.match().scope() == PatternMatching.LocationData.Scope.STRUCTURE;
		return isDungeonType || isStructureMatch;
	}

	/**
	 * Scans Dungeon Difficulty's active {@link Config} and the datapack's {@link RegistryKeys#STRUCTURE}
	 * registry to map loot tables, structures, and mod dimensions to their effective reward levels.
	 */
	public static HighTierLootIndex buildHighTierLootIndex(RegistryWrapper.WrapperLookup registries) {
		Map<Identifier, Integer> exactLootTableLevels = new HashMap<>();
		Map<Identifier, Integer> structureLevels = new HashMap<>();
		Map<String, Integer> dimensionNamespaceLevels = new HashMap<>();

		Config ddConfig = DungeonDifficulty.config != null ? DungeonDifficulty.config.value : null;
		if (ddConfig == null || ddConfig.dimensions == null) {
			return new HighTierLootIndex(exactLootTableLevels, structureLevels, dimensionNamespaceLevels);
		}

		List<RegistryEntry.Reference<Structure>> allStructures = registries
				.getOptionalWrapper(RegistryKeys.STRUCTURE)
				.map(wrapper -> wrapper.streamEntries().toList())
				.orElse(List.of());

		for (Config.Dimension dim : ddConfig.dimensions) {
			if (dim == null) {
				continue;
			}

			if (dim.entities != null) {
				for (Config.EntityMatcher entityMatcher : dim.entities) {
					if (entityMatcher == null || entityMatcher.difficulty == null) {
						continue;
					}
					int level = effectiveRewardLevel(entityMatcher.difficulty);
					if (level > 0 && entityMatcher.loot_table != null && !entityMatcher.loot_table.isBlank()) {
						Identifier parsed = Identifier.tryParse(entityMatcher.loot_table);
						if (parsed != null) {
							exactLootTableLevels.merge(parsed, level, Math::max);
						}
					}
				}
			}

			if (dim.difficulty != null && dim.world_matches != null && dim.world_matches.dimension != null) {
				int dimLevel = effectiveRewardLevel(dim.difficulty);
				Identifier dimId = Identifier.tryParse(dim.world_matches.dimension);
				if (dimLevel > 0 && dimId != null && !Identifier.DEFAULT_NAMESPACE.equals(dimId.getNamespace())) {
					dimensionNamespaceLevels.merge(dimId.getNamespace(), dimLevel, Math::max);
				}
			}

			if (dim.zones != null && !allStructures.isEmpty()) {
				Map<Identifier, Integer> matchedInDim = new HashMap<>();
				for (Config.Zone zone : dim.zones) {
					if (zone == null || zone.difficulty == null || zone.zone_matches == null) {
						continue;
					}
					String structurePattern = zone.zone_matches.structure;
					if (structurePattern == null || structurePattern.isBlank()) {
						continue;
					}
					int rewardLevel = effectiveRewardLevel(zone.difficulty);
					for (RegistryEntry.Reference<Structure> entry : allStructures) {
						Identifier structId = entry.registryKey().getValue();
						if (matchedInDim.containsKey(structId)) {
							continue;
						}
						if (PatternMatching.entryMatches(entry, RegistryKeys.STRUCTURE, structurePattern)) {
							matchedInDim.put(structId, rewardLevel);
						}
					}
				}
				for (var entry : matchedInDim.entrySet()) {
					structureLevels.merge(entry.getKey(), entry.getValue(), Math::max);
				}
			}
		}

		return new HighTierLootIndex(exactLootTableLevels, structureLevels, dimensionNamespaceLevels);
	}

	private static int effectiveRewardLevel(Config.DifficultyReference diff) {
		return diff.reward_level != null ? diff.reward_level : diff.level;
	}

	public record HighTierLootIndex(
			Map<Identifier, Integer> exactLootTableLevels,
			Map<Identifier, Integer> structureLevels,
			Map<String, Integer> dimensionNamespaceLevels
	) {
		/**
		 * Resolves the highest Dungeon Difficulty reward level inferred for {@code tableId}, or {@code 0} if unknown/ineligible.
		 */
		public int resolveLevel(Identifier tableId) {
			Integer exact = exactLootTableLevels.get(tableId);
			if (exact != null) {
				return exact;
			}

			String path = tableId.getPath();
			if (path.startsWith("chests/village/") || path.equals("chests/spawn_bonus_chest")) {
				return 0;
			}
			if (!(path.contains("chests/") || path.contains("vault"))) {
				return 0;
			}

			String namespace = tableId.getNamespace();
			int bestStructLevel = -1;
			for (var entry : structureLevels.entrySet()) {
				if (matchesStructureLootPath(namespace, path, entry.getKey())) {
					bestStructLevel = Math.max(bestStructLevel, entry.getValue());
				}
			}
			if (bestStructLevel >= 0) {
				return bestStructLevel;
			}

			return dimensionNamespaceLevels.getOrDefault(namespace, 0);
		}

		public boolean matches(Identifier tableId, int minLevel) {
			return resolveLevel(tableId) >= minLevel;
		}

		private static boolean matchesStructureLootPath(String tableNamespace, String tablePath, Identifier structId) {
			if (!tableNamespace.equals(structId.getNamespace())) {
				return false;
			}
			String structPath = structId.getPath();
			int slash = structPath.lastIndexOf('/');
			String structName = slash >= 0 ? structPath.substring(slash + 1) : structPath;
			if (structName.isEmpty()) {
				return false;
			}
			for (String segment : tablePath.split("/")) {
				if (segment.equals(structName) || segment.startsWith(structName + "_")) {
					return true;
				}
			}
			return structName.length() >= 5 && tablePath.contains(structName);
		}
	}

	private DungeonDifficultyCompat() {
	}
}
