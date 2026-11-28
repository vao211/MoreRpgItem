package vao.morerpgitem.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameter;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.compat.dungeon_difficulty.DungeonDifficultyCompat;

import java.util.Optional;
import java.util.Set;

/**
 * Codec-backed {@link LootCondition} that succeeds when the loot origin is inside
 * a Dungeon Difficulty dungeon/structure with difficulty level >= {@code minLevel}.
 */
public record DungeonDifficultyLootCondition(
		int minLevel,
		Optional<Identifier> lootTableId,
		boolean requireDungeonZone
) implements LootCondition {
	public static final Identifier ID = MoreRpgItem.id("dungeon_difficulty_level");

	public static final MapCodec<DungeonDifficultyLootCondition> CODEC = RecordCodecBuilder.mapCodec(instance ->
			instance.group(
					Codec.INT.optionalFieldOf("min_level", 4).forGetter(DungeonDifficultyLootCondition::minLevel),
					Identifier.CODEC.optionalFieldOf("loot_table_id").forGetter(DungeonDifficultyLootCondition::lootTableId),
					Codec.BOOL.optionalFieldOf("require_dungeon_zone", true).forGetter(DungeonDifficultyLootCondition::requireDungeonZone)
			).apply(instance, DungeonDifficultyLootCondition::new)
	);

	public static final LootConditionType TYPE = new LootConditionType(CODEC);

	@Override
	public LootConditionType getType() {
		return TYPE;
	}

	@Override
	public Set<LootContextParameter<?>> getRequiredParameters() {
		return Set.of();
	}

	@Override
	public boolean test(LootContext context) {
		if (!FabricLoader.getInstance().isModLoaded("dungeon_difficulty")) {
			return false;
		}
		var origin = context.get(LootContextParameters.ORIGIN);
		var world = context.getWorld();
		if (origin == null || world == null) {
			return false;
		}
		var blockPos = BlockPos.ofFloored(origin);
		return DungeonDifficultyCompat.isDungeonAtLeastLevel(
				world,
				blockPos,
				lootTableId.orElse(null),
				minLevel,
				requireDungeonZone
		);
	}

	public static LootCondition.Builder builder(int minLevel, Identifier lootTableId) {
		return () -> new DungeonDifficultyLootCondition(minLevel, Optional.of(lootTableId), true);
	}
}
