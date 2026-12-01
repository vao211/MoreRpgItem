package vao.morerpgitem.effect;

import com.mrpg_lib.entity.attribute.MRPGCEntityAttributes;
import net.fabric_extras.ranged_weapon.api.EntityAttributes_RangedWeapon;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ShieldItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.UseAction;
import net.spell_engine.api.effect.ActionImpairing;
import net.spell_engine.api.effect.Effects;
import net.spell_engine.api.effect.EntityActionsAllowed;
import net.spell_engine.api.effect.Synchronized;
import net.spell_engine.api.entity.SpellEngineAttributes;
import net.spell_engine.api.tags.SpellEngineEntityTags;
import net.spell_engine.internals.casting.SpellCaster;
import net.spell_engine.internals.cost.SpellCooldownManager;
import net.spell_engine.internals.target.EntityRelations;
import net.spell_engine.internals.target.SpellTarget;
import net.spell_engine.rpg_series.config.AttributeModifier;
import net.spell_engine.rpg_series.config.ConfigFile;
import net.spell_engine.rpg_series.config.EffectConfig;
import net.spell_power.api.SpellDamageSource;
import net.spell_power.api.SpellPower;
import net.spell_power.api.SpellPowerMechanics;
import net.spell_power.api.SpellSchool;
import net.spell_power.api.SpellSchools;
import org.jetbrains.annotations.Nullable;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.mixin.SpellCooldownManagerAccessor;
import vao.morerpgitem.spell.ModSpells;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry of status effects used by More RPG Items spells, relics, and equipment.
 */
public class ModEffects {
	public record LocalizedText(String title, String description) {
	}

	public static final List<Effects.Entry> ENTRIES = new ArrayList<>();
	public static final Map<Identifier, LocalizedText> VIETNAMESE_TRANSLATIONS = new LinkedHashMap<>();

	private static Effects.Entry add(Effects.Entry entry, String titleVi, String descriptionVi) {
		ENTRIES.add(entry);
		VIETNAMESE_TRANSLATIONS.put(entry.id, new LocalizedText(titleVi, descriptionVi));
		return entry;
	}

	public static final String COMBAT_ROLL_DISTANCE_ATTR = "combat_roll:distance";
	public static final String CRITICAL_STRIKE_CHANCE_ATTR = "critical_strike:chance";
	public static final String CRITICAL_STRIKE_DAMAGE_ATTR = "critical_strike:damage";
	public static final String WITCHER_SIGN_INTENSITY_ATTR = "witcher_rpg:sign_intensity";
	public static final String WITCHER_ADRENALINE_MODIFIER_ATTR = "witcher_rpg:adrenaline_modifier";
	public static final String ESA_FORTITUDE_ATTR = "extraspellattributes:fortitude";
	public static final String ESA_SUPPRESSION_RATING_ATTR = "extraspellattributes:suppression_rating";
	public static final String ESA_RECOUP_ATTR = "extraspellattributes:recoup";

	public static final float FROST_RELIC_SLOW_AMOUNT = -0.80F;

	public static final Effects.Entry FROST_RELIC_SLOW = add(
			new Effects.Entry(
					MoreRpgItem.id("frost_relic_slow"),
					"Glacial Grip",
					"Reduces movement speed by 80%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0x5CE1FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									FROST_RELIC_SLOW_AMOUNT,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Hàn Băng Trói Buộc",
			"Giảm 80% tốc độ di chuyển."
	);

	public static final Effects.Entry FLAME_RELIC_BURN = add(
			new Effects.Entry(
					MoreRpgItem.id("flame_relic_burn"),
					"Searing Burn",
					"Burns the target for 2% of its current health as damage every second.",
					new CurrentHealthBurnStatusEffect(StatusEffectCategory.HARMFUL, 0xFF6A1A)
			),
			"Thiêu Đốt Sinh Mệnh",
			"Thiêu đốt mục tiêu, gây sát thương bằng 2% máu hiện tại mỗi giây."
	);

	/**
	 * Reusable crowd-control Stun status effect ({@code morerpgitem:stun}).
	 * Prevents movement, jumping, AI execution, and attacking.
	 */
	public static final Effects.Entry STUN = add(
			new Effects.Entry(
					MoreRpgItem.id("stun"),
					"Stunned",
					"Cannot move or attack.",
					new StunStatusEffect(StatusEffectCategory.HARMFUL, 0xFFD84D),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									-1.0F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_JUMP_STRENGTH.getIdAsString(),
									-1.0F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
							)
					))
			),
			"Choáng",
			"Không thể di chuyển và không thể tấn công."
	);

	/**
	 * Reusable Soften status effect ({@code morerpgitem:soften}).
	 * Increases all incoming damage taken by the affected entity by a configurable percentage.
	 */
	public static final Effects.Entry SOFTEN = add(
			new Effects.Entry(
					MoreRpgItem.id("soften"),
					"Softened",
					"Increases all damage taken by 20%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0xA67B5B)
			),
			"Làm Mềm",
			"Tăng 20% sát thương nhận vào."
	);

	/**
	 * Water Relic weakness status effect ({@code morerpgitem:water_relic_weakness}).
	 * Reduces all outgoing damage dealt by the affected entity by a configurable percentage.
	 */
	public static final Effects.Entry WATER_RELIC_WEAKNESS = add(
			new Effects.Entry(
					MoreRpgItem.id("water_relic_weakness"),
					"Drenched Weakness",
					"Reduces all damage dealt by 60%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0x38B6FF)
			),
			"Suy Yếu",
			"Giảm 60% sát thương gây ra."
	);

	/**
	 * Courage buff ({@code morerpgitem:courage}) granted by Heart of Courage.
	 * Grants +1 Armor and +1 Armor Toughness per stack (amplifier + 1).
	 */
	public static final Effects.Entry COURAGE = add(
			new Effects.Entry(
					MoreRpgItem.id("courage"),
					"Courage",
					"Increases Armor and Armor Toughness.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xFFB833),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR.getIdAsString(),
									1.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR_TOUGHNESS.getIdAsString(),
									1.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					))
			),
			"Dũng Cảm",
			"Tăng Giáp và Độ Cứng Giáp."
	);

	/**
	 * Lifesteal buff ({@code morerpgitem:warrior_lifesteal}) granted by Heart of Warrior.
	 * Increases Lifesteal by 20%.
	 */
	public static final Effects.Entry WARRIOR_LIFESTEAL = add(
			new Effects.Entry(
					MoreRpgItem.id("warrior_lifesteal"),
					"Bloodlust",
					"Increases Lifesteal by 20%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xC81E2B),
					new EffectConfig(List.of(
							new AttributeModifier(
									MRPGCEntityAttributes.LIFESTEAL_MODIFIER.getIdAsString(),
									0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Khát Máu",
			"Tăng 20% hút máu."
	);

	/**
	 * Rage Power buff ({@code morerpgitem:berserker_rage}) granted by Heart of Berserker.
	 * Increases Rage Power by 20%.
	 */
	public static final Effects.Entry BERSERKER_RAGE = add(
			new Effects.Entry(
					MoreRpgItem.id("berserker_rage"),
					"Berserker Frenzy",
					"Increases Rage Power by 20%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xD9381E),
					new EffectConfig(List.of(
							new AttributeModifier(
									MRPGCEntityAttributes.RAGE_MODIFIER.getIdAsString(),
									0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Cuồng Nộ",
			"Tăng 20% Rage Power."
	);

	/**
	 * Draw Speed and Arrow Velocity buff ({@code morerpgitem:archer_glove_buff}) granted by Archer's Charm.
	 */
	public static final Effects.Entry ARCHER_GLOVE_BUFF = add(
			new Effects.Entry(
					MoreRpgItem.id("archer_glove_buff"),
					"Keen Draw",
					"Increases Draw Speed by 15% and Arrow Velocity by 1.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x6EE07A),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes_RangedWeapon.HASTE.id.toString(),
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes_RangedWeapon.VELOCITY.id.toString(),
									1.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					))
			),
			"Căng Cung Thần Tốc",
			"Tăng 15% tốc độ kéo cung và 1 tốc độ mũi tên."
	);

	/**
	 * Next-roll distance buff ({@code morerpgitem:archer_roll_boost}) granted by Archer's Charm.
	 */
	public static final Effects.Entry ARCHER_ROLL_BOOST = add(
			new Effects.Entry(
					MoreRpgItem.id("archer_roll_boost"),
					"Windstep",
					"Increases next Combat Roll distance by 20%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xA6F7C5),
					new EffectConfig(List.of(
							new AttributeModifier(
									COMBAT_ROLL_DISTANCE_ATTR,
									0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Bước Gió",
			"Tăng 20% tầm lướt cho lần lướt tiếp theo."
	);

	/**
	 * Ranged Damage and Critical Chance buff ({@code morerpgitem:war_archer_valor}) granted by Medal of War Archer.
	 */
	public static final Effects.Entry WAR_ARCHER_VALOR = add(
			new Effects.Entry(
					MoreRpgItem.id("war_archer_valor"),
					"War Archer's Valor",
					"Increases Ranged Damage by 15% and Critical Chance by 10%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xF2A63B),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes_RangedWeapon.DAMAGE.id.toString(),
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									CRITICAL_STRIKE_CHANCE_ATTR,
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Khí Phách Chiến Cung",
			"Tăng 15% sát thương tầm xa và 10% tỷ lệ chí mạng."
	);

	/**
	 * Critical Damage, Draw Speed, and Arrow Velocity buff ({@code morerpgitem:deadeye_sight}) granted by Ocular of Deadeye.
	 */
	public static final Effects.Entry DEADEYE_SIGHT = add(
			new Effects.Entry(
					MoreRpgItem.id("deadeye_sight"),
					"Deadeye Focus",
					"Increases Critical Damage by 15%, Draw Speed by 10%, and Arrow Velocity by 0.25.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x9D6BFF),
					new EffectConfig(List.of(
							new AttributeModifier(
									CRITICAL_STRIKE_DAMAGE_ATTR,
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes_RangedWeapon.HASTE.id.toString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes_RangedWeapon.VELOCITY.id.toString(),
									0.25F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					))
			),
			"Tâm Nhãn Xạ Thần",
			"Tăng 15% sát thương chí mạng, 10% tốc độ kéo cung và 0.25 tốc độ mũi tên."
	);

	/**
	 * Frost Power buff ({@code morerpgitem:tundra_frost_power}) granted by Tundra Relic.
	 */
	public static final Effects.Entry TUNDRA_FROST_POWER = add(
			new Effects.Entry(
					MoreRpgItem.id("tundra_frost_power"),
					"Tundra Resonance",
					"Increases Frost Power by 5%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x5CC8FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellSchools.FROST.id.toString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Cộng Hưởng Băng Nguyên",
			"Tăng 5% sức mạnh Băng."
	);

	/**
	 * Movement speed and frost-arrow buff ({@code morerpgitem:tundra_frost_arrows}) granted by Tundra Relic.
	 */
	public static final Effects.Entry TUNDRA_FROST_ARROWS = add(
			new Effects.Entry(
					MoreRpgItem.id("tundra_frost_arrows"),
					"Tundra Hunt",
					"Increases movement speed by 10% and imbues fired arrows to slow enemies by 60% for 4 seconds.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x9BEBFF),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Săn Đuổi Băng Nguyên",
			"Tăng 10% tốc độ chạy và mũi tên bắn ra làm chậm kẻ địch 60% trong 4 giây."
	);

	/**
	 * Harmful slow ({@code morerpgitem:tundra_slow}) inflicted by Tundra Relic arrows.
	 */
	public static final Effects.Entry TUNDRA_SLOW = add(
			new Effects.Entry(
					MoreRpgItem.id("tundra_slow"),
					"Tundra Chill",
					"Reduces movement speed by 60%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0x4AC6E8),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									-0.60F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Hàn Phong Trói Chân",
			"Giảm 60% tốc độ di chuyển."
	);

	/**
	 * Bard's Anthem buff ({@code morerpgitem:bard_anthem}) granted by Musical Note of Bard.
	 * Increases movement speed, attack speed, and healing received by 15%.
	 */
	public static final Effects.Entry BARD_ANTHEM = add(
			new Effects.Entry(
					MoreRpgItem.id("bard_anthem"),
					"Bard's Anthem",
					"Increases movement speed, attack speed, and healing received by 15%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xC77DFF),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_SPEED.getIdAsString(),
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									SpellEngineAttributes.HEALING_TAKEN.id.toString(),
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Khúc Ca Thi Sĩ",
			"Tăng 15% tốc độ di chuyển, tốc độ đánh và khả năng hồi phục."
	);

	/**
	 * Force Master's Focus buff ({@code morerpgitem:force_master_focus}) granted by Certificate of Force Master.
	 * Increases armor by 10%, attack reach by 1, attack speed by 10%, and grants a 15% chance to stun on hit.
	 */
	public static final Effects.Entry FORCE_MASTER_FOCUS = add(
			new Effects.Entry(
					MoreRpgItem.id("force_master_focus"),
					"Force Master's Focus",
					"Increases Armor by 10%, Attack Range by 1, Attack Speed by 10%, and gives attacks a 15% chance to stun enemies.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x7AD7F0),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR.getIdAsString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									1.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_SPEED.getIdAsString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Khí Công Tập Trung",
			"Tăng 10% Giáp, 1 tầm đánh, 10% tốc đánh và đòn đánh có 15% tỷ lệ làm choáng địch."
	);

	/**
	 * Witcher Moon Trance buff ({@code morerpgitem:witcher_moon_trance}) granted by Moon Stone of Witcher.
	 * Increases Adrenaline gain by 15% and Spell Haste by 5%.
	 */
	public static final Effects.Entry WITCHER_MOON_TRANCE = add(
			new Effects.Entry(
					MoreRpgItem.id("witcher_moon_trance"),
					"Moon Trance",
					"Increases Adrenaline gain by 15% and Spell Haste by 5%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xC6D8FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									WITCHER_ADRENALINE_MODIFIER_ATTR,
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									SpellPowerMechanics.HASTE.id.toString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Nguyệt Thần Nhập Định",
			"Tăng 15% Adrenaline gain và 5% tốc độ thi triển phép."
	);

	/**
	 * Reusable Armor Shred debuff ({@code morerpgitem:armor_shred}).
	 * Reduces total Armor by 30%.
	 */
	public static final Effects.Entry ARMOR_SHRED = add(
			new Effects.Entry(
					MoreRpgItem.id("armor_shred"),
					"Armor Shred",
					"Reduces Armor by 30%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0x7A4988),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR.getIdAsString(),
									-0.30F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
							)
					))
			),
			"Phá Giáp",
			"Giảm 30% Giáp."
	);

	/**
	 * Rogue Lethal Ambush buff ({@code morerpgitem:rogue_assassinate}) granted by Poison of Rogue.
	 * Grants +100% Critical Chance for the next 2 normal attacks within 5 seconds.
	 */
	public static final Effects.Entry ROGUE_ASSASSINATE = add(
			new Effects.Entry(
					MoreRpgItem.id("rogue_assassinate"),
					"Lethal Ambush",
					"Grants +100% Critical Chance for your next 2 normal attacks.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xD4264E),
					new EffectConfig(List.of(
							new AttributeModifier(
									CRITICAL_STRIKE_CHANCE_ATTR,
									1.00F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Ám Sát Chí Mạng",
			"Tăng 100% tỷ lệ chí mạng cho 2 đòn đánh thường tiếp theo."
	);

	/**
	 * Shadow Cloak active countdown marker ({@code morerpgitem:shadow_cloak_mark}).
	 */
	public static final Effects.Entry SHADOW_CLOAK_MARK = add(
			new Effects.Entry(
					MoreRpgItem.id("shadow_cloak_mark"),
					"Shadow Remnant",
					"Returns you to your shadow remnant when this effect expires.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x3DDFCC)
			),
			"Ấn Tàn Ảnh",
			"Dịch chuyển bạn quay về vị trí bóng tàn ảnh sau khi hết thời gian."
	);

	/**
	 * Magician Cloak active buff ({@code morerpgitem:magician_cloak_haste}).
	 */
	public static final Effects.Entry MAGICIAN_CLOAK_HASTE = add(
			new Effects.Entry(
					MoreRpgItem.id("magician_cloak_haste"),
					"Arcane Alacrity",
					"Increases Spell Haste by 15%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xA84CE8),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellPowerMechanics.HASTE.id.toString(),
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Gia Tốc Phù Thủy",
			"Tăng 15% tốc độ thi triển phép."
	);

	/**
	 * Zephyr Cloak active evasion buff ({@code morerpgitem:zephyr_evasion}).
	 */
	public static final Effects.Entry ZEPHYR_EVASION = add(
			new Effects.Entry(
					MoreRpgItem.id("zephyr_evasion"),
					"Zephyr Veil",
					"Increases Evasion Chance by 20%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x7CF5E4),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellEngineAttributes.EVASION_CHANCE.id.toString(),
									0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Phong Vũ Linh Hộ",
			"Tăng 20% tỷ lệ né đòn."
	);

	/**
	 * Wooden Back Shield active mitigation buff ({@code morerpgitem:wooden_shield_brace}).
	 */
	public static final Effects.Entry WOODEN_SHIELD_BRACE = add(
			new Effects.Entry(
					MoreRpgItem.id("wooden_shield_brace"),
					"Wooden Brace",
					"Reduces incoming damage taken by 15%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xB8824A),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellEngineAttributes.DAMAGE_TAKEN.id.toString(),
									-0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Khiên Gỗ Thủ Thế",
			"Giảm 15% sát thương nhận vào."
	);

	/**
	 * Shield of the Lost passive on-hit attacker debuff ({@code morerpgitem:lost_shield_fatigue}).
	 */
	public static final Effects.Entry LOST_SHIELD_FATIGUE = add(
			new Effects.Entry(
					MoreRpgItem.id("lost_shield_fatigue"),
					"Frozen Fatigue",
					"Reduces Attack Speed by 30%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0x62B8F5),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_SPEED.getIdAsString(),
									-0.30F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
							)
					))
			),
			"Hàn Khiên Tê Cóng",
			"Giảm 30% tốc độ đánh."
	);

	/**
	 * Shield of the Lost active reactive ward ({@code morerpgitem:lost_shield_ward}).
	 */
	public static final Effects.Entry LOST_SHIELD_WARD = add(
			new Effects.Entry(
					MoreRpgItem.id("lost_shield_ward"),
					"Ward of the Lost",
					"Slows enemies that strike you by 20% for 4 seconds.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x8CE3FF)
			),
			"Hộ Giới Thất Truyền",
			"Làm chậm kẻ địch ra đòn vào bạn 20% trong 4 giây."
	);

	/**
	 * Shield of the Lost attacker movement slow ({@code morerpgitem:lost_shield_slow}).
	 */
	public static final Effects.Entry LOST_SHIELD_SLOW = add(
			new Effects.Entry(
					MoreRpgItem.id("lost_shield_slow"),
					"Lost Chill",
					"Reduces movement speed by 20%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0x4EA3E3),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									-0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Hàn Khiên Trì Trệ",
			"Giảm 20% tốc độ di chuyển."
	);

	/**
	 * Demonic Mask active buff ({@code morerpgitem:demonic_mask_frenzy}).
	 */
	public static final Effects.Entry DEMONIC_MASK_FRENZY = add(
			new Effects.Entry(
					MoreRpgItem.id("demonic_mask_frenzy"),
					"Demonic Pursuit",
					"Increases movement speed by 20%, reduces damage taken by 10%, and causes your attacks to inflict Incinerate.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xC92C4E),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									SpellEngineAttributes.DAMAGE_TAKEN.id.toString(),
									-0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Ác Quỷ Truy Sát",
			"Tăng 20% tốc chạy, giảm 10% sát thương nhận vào và đòn đánh gây Tróc Nã."
	);

	/**
	 * Incinerate / Tróc Nã grievous-wounds debuff ({@code morerpgitem:incinerate}).
	 * Reduces healing received by 40%.
	 */
	public static final Effects.Entry INCINERATE = add(
			new Effects.Entry(
					MoreRpgItem.id("incinerate"),
					"Incinerate",
					"Reduces healing received by 40%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0xEB4726),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellEngineAttributes.HEALING_TAKEN.id.toString(),
									-0.40F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
							)
					))
			),
			"Tróc Nã",
			"Giảm 40% khả năng hồi phục nhận vào."
	);

	public static void register(ConfigFile.Effects config) {
		ActionImpairing.configure(STUN.effect, EntityActionsAllowed.STUN);

		for (var entry : ENTRIES) {
			Synchronized.configure(entry.effect, true);
		}
		Effects.register(ENTRIES, config.effects);
	}

	/**
	 * Reusable helper to apply the {@link #STUN} status effect directly from Java code
	 * (e.g. custom weapon procs, rings, or scripted mechanics). Respects boss CC immunity.
	 *
	 * @return {@code true} if the stun was applied.
	 */
	public static boolean applyStun(LivingEntity target, @Nullable Entity source, float durationSeconds) {
		return applyStun(target, source, durationSeconds, 0);
	}

	private static boolean isHarmfulEffectAllowed(@Nullable Entity source, LivingEntity target) {
		if (source instanceof LivingEntity livingSource) {
			return EntityRelations.actionAllowed(
					SpellTarget.FocusMode.DIRECT,
					SpellTarget.Intent.HARMFUL,
					livingSource,
					target
			);
		}
		return true;
	}

	/**
	 * Reusable helper to apply the {@link #STUN} status effect with a custom amplifier.
	 *
	 * @return {@code true} if the stun was applied.
	 */
	public static boolean applyStun(LivingEntity target, @Nullable Entity source, float durationSeconds, int amplifier) {
		if (STUN.entry == null || durationSeconds <= 0.0F || !target.isAlive() || !isHarmfulEffectAllowed(source, target)) {
			return false;
		}
		if (target.getType().isIn(SpellEngineEntityTags.bosses)) {
			return false;
		}
		int durationTicks = Math.max(1, Math.round(durationSeconds * 20.0F));
		return target.addStatusEffect(new StatusEffectInstance(STUN.entry, durationTicks, Math.max(0, amplifier), false, true, true), source);
	}

	/**
	 * Checks whether the given entity currently has {@link #STUN} or any {@code USE_AI}/{@code STUN} impairment.
	 */
	public static boolean isStunned(LivingEntity entity) {
		if (STUN.entry != null && entity.hasStatusEffect(STUN.entry)) {
			return true;
		}
		return EntityActionsAllowed.isImpaired(entity, EntityActionsAllowed.Mob.USE_AI);
	}

	/**
	 * Applies {@link #SOFTEN} using the configured default duration from {@link vao.morerpgitem.config.TweaksConfig}.
	 *
	 * @return {@code true} if the effect was applied.
	 */
	public static boolean applySoften(LivingEntity target, @Nullable Entity source) {
		return applySoften(target, source, (float) MoreRpgItem.TWEAKS_CONFIG.value.soften_default_duration_seconds, 0);
	}

	/**
	 * Applies {@link #SOFTEN} for the specified duration in seconds.
	 *
	 * @return {@code true} if the effect was applied.
	 */
	public static boolean applySoften(LivingEntity target, @Nullable Entity source, float durationSeconds) {
		return applySoften(target, source, durationSeconds, 0);
	}

	/**
	 * Applies {@link #SOFTEN} for the specified duration in seconds with a custom amplifier.
	 *
	 * @return {@code true} if the effect was applied.
	 */
	public static boolean applySoften(LivingEntity target, @Nullable Entity source, float durationSeconds, int amplifier) {
		if (SOFTEN.entry == null || durationSeconds <= 0.0F || !target.isAlive() || !isHarmfulEffectAllowed(source, target)) {
			return false;
		}
		int durationTicks = Math.max(1, Math.round(durationSeconds * 20.0F));
		return target.addStatusEffect(new StatusEffectInstance(SOFTEN.entry, durationTicks, Math.max(0, amplifier), false, true, true), source);
	}

	/**
	 * Returns the incoming damage multiplier for an entity afflicted with {@link #SOFTEN}.
	 * Returns {@code 1.0F} if the entity does not have the effect.
	 */
	public static float getSoftenDamageMultiplier(LivingEntity entity) {
		if (SOFTEN.entry == null) {
			return 1.0F;
		}
		StatusEffectInstance instance = entity.getStatusEffect(SOFTEN.entry);
		if (instance == null) {
			return 1.0F;
		}
		float bonusPerLevel = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.soften_damage_taken_percent);
		return 1.0F + bonusPerLevel * (instance.getAmplifier() + 1);
	}

	/**
	 * Applies {@link #WATER_RELIC_WEAKNESS} for the specified duration in seconds.
	 *
	 * @return {@code true} if the effect was applied.
	 */
	public static boolean applyWaterWeakness(LivingEntity target, @Nullable Entity source, float durationSeconds) {
		return applyWaterWeakness(target, source, durationSeconds, 0);
	}

	/**
	 * Applies {@link #WATER_RELIC_WEAKNESS} for the specified duration in seconds with a custom amplifier.
	 *
	 * @return {@code true} if the effect was applied.
	 */
	public static boolean applyWaterWeakness(LivingEntity target, @Nullable Entity source, float durationSeconds, int amplifier) {
		if (WATER_RELIC_WEAKNESS.entry == null || durationSeconds <= 0.0F || !target.isAlive() || !isHarmfulEffectAllowed(source, target)) {
			return false;
		}
		int durationTicks = Math.max(1, Math.round(durationSeconds * 20.0F));
		return target.addStatusEffect(new StatusEffectInstance(WATER_RELIC_WEAKNESS.entry, durationTicks, Math.max(0, amplifier), false, true, true), source);
	}

	/**
	 * Returns the outgoing damage multiplier for an attacker afflicted with {@link #WATER_RELIC_WEAKNESS}.
	 * Returns {@code 1.0F} if the attacker does not have the effect.
	 */
	public static float getOutgoingDamageMultiplier(LivingEntity attacker) {
		if (WATER_RELIC_WEAKNESS.entry == null) {
			return 1.0F;
		}
		StatusEffectInstance instance = attacker.getStatusEffect(WATER_RELIC_WEAKNESS.entry);
		if (instance == null) {
			return 1.0F;
		}
		float reductionPerLevel = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.water_relic_weakness_damage_reduction_percent);
		return Math.max(0.0F, 1.0F - reductionPerLevel * (instance.getAmplifier() + 1));
	}

	/**
	 * Applies {@link #COURAGE} to the target for the specified duration and stack count (1 stack = +1 Armor & +1 Toughness).
	 *
	 * @return {@code true} if the buff was applied.
	 */
	public static boolean applyCourage(LivingEntity target, @Nullable Entity source, float durationSeconds, int stacks) {
		if (COURAGE.entry == null || durationSeconds <= 0.0F || stacks <= 0 || !target.isAlive()) {
			return false;
		}
		int durationTicks = Math.max(1, Math.round(durationSeconds * 20.0F));
		int amplifier = Math.max(0, stacks - 1);
		return target.addStatusEffect(new StatusEffectInstance(COURAGE.entry, durationTicks, amplifier, false, true, true), source);
	}

	/**
	 * Applies {@link #WARRIOR_LIFESTEAL} to the target for the specified duration in seconds.
	 */
	public static boolean applyWarriorLifesteal(LivingEntity target, @Nullable Entity source, float durationSeconds) {
		if (WARRIOR_LIFESTEAL.entry == null || durationSeconds <= 0.0F || !target.isAlive()) {
			return false;
		}
		int durationTicks = Math.max(1, Math.round(durationSeconds * 20.0F));
		return target.addStatusEffect(new StatusEffectInstance(WARRIOR_LIFESTEAL.entry, durationTicks, 0, false, true, true), source);
	}

	/**
	 * Applies {@link #BERSERKER_RAGE} to the target for the specified duration in seconds.
	 */
	public static boolean applyBerserkerRage(LivingEntity target, @Nullable Entity source, float durationSeconds) {
		return applyBeneficialEffect(BERSERKER_RAGE, target, source, durationSeconds);
	}

	/**
	 * Shared helper to apply a beneficial status effect entry for the specified duration in seconds.
	 */
	public static boolean applyBeneficialEffect(Effects.Entry entry, LivingEntity target, @Nullable Entity source, float durationSeconds) {
		if (entry.entry == null || durationSeconds <= 0.0F || !target.isAlive()) {
			return false;
		}
		int durationTicks = Math.max(1, Math.round(durationSeconds * 20.0F));
		return target.addStatusEffect(new StatusEffectInstance(entry.entry, durationTicks, 0, false, true, true), source);
	}

	/**
	 * Applies {@link #TUNDRA_SLOW} to an enemy target if harmful effects from {@code source} are allowed.
	 */
	public static boolean applyTundraSlow(LivingEntity target, @Nullable Entity source, float durationSeconds) {
		if (TUNDRA_SLOW.entry == null || durationSeconds <= 0.0F || !target.isAlive() || !isHarmfulEffectAllowed(source, target)) {
			return false;
		}
		int durationTicks = Math.max(1, Math.round(durationSeconds * 20.0F));
		return target.addStatusEffect(new StatusEffectInstance(TUNDRA_SLOW.entry, durationTicks, 0, false, true, true), source);
	}

	/**
	 * Rolls the Force Master stun proc when an attacker with {@link #FORCE_MASTER_FOCUS} hits a target.
	 */
	public static void tryApplyForceMasterStun(LivingEntity attacker, LivingEntity target) {
		if (FORCE_MASTER_FOCUS.entry == null
				|| attacker.getWorld().isClient()
				|| !attacker.isAlive()
				|| !target.isAlive()
				|| !attacker.hasStatusEffect(FORCE_MASTER_FOCUS.entry)) {
			return;
		}
		float stunChance = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.certificate_of_force_master_stun_chance);
		float stunDuration = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.certificate_of_force_master_stun_duration_seconds);
		if (stunChance > 0.0F && stunDuration > 0.0F && attacker.getRandom().nextFloat() < stunChance) {
			applyStun(target, attacker, stunDuration);
		}
	}

	/**
	 * Applies {@link #ARMOR_SHRED} to a target if harmful effects from {@code source} are allowed.
	 */
	public static boolean applyArmorShred(LivingEntity target, @Nullable Entity source, float durationSeconds) {
		return applyArmorShred(target, source, durationSeconds, 0);
	}

	/**
	 * Applies {@link #ARMOR_SHRED} with a custom amplifier.
	 */
	public static boolean applyArmorShred(LivingEntity target, @Nullable Entity source, float durationSeconds, int amplifier) {
		if (ARMOR_SHRED.entry == null || durationSeconds <= 0.0F || !target.isAlive() || !isHarmfulEffectAllowed(source, target)) {
			return false;
		}
		int durationTicks = Math.max(1, Math.round(durationSeconds * 20.0F));
		return target.addStatusEffect(new StatusEffectInstance(ARMOR_SHRED.entry, durationTicks, Math.max(0, amplifier), false, true, true), source);
	}

	/**
	 * Applies {@link #INCINERATE} (-40% healing received) when an attacker with {@link #DEMONIC_MASK_FRENZY} hits a target.
	 */
	public static void tryApplyDemonicMaskIncinerate(LivingEntity attacker, LivingEntity target) {
		if (DEMONIC_MASK_FRENZY.entry == null
				|| INCINERATE.entry == null
				|| attacker.getWorld().isClient()
				|| !attacker.isAlive()
				|| !target.isAlive()
				|| !attacker.hasStatusEffect(DEMONIC_MASK_FRENZY.entry)) {
			return;
		}
		float duration = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.incinerate_duration_seconds);
		applyHarmfulEffect(INCINERATE, target, attacker, duration);
	}

	/**
	 * Applies Shield of the Lost's passive (-30% Attack Speed) and active ward (-20% Movement Speed) to an attacker.
	 */
	public static void onDefenderHitWithLostShield(LivingEntity defender, LivingEntity attacker, boolean wearingLostShield) {
		if (defender.getWorld().isClient() || !defender.isAlive() || !attacker.isAlive()) {
			return;
		}
		if (wearingLostShield) {
			float fatigueSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.shield_of_the_lost_fatigue_duration_seconds);
			applyHarmfulEffect(LOST_SHIELD_FATIGUE, attacker, defender, fatigueSeconds);
		}
		if (LOST_SHIELD_WARD.entry != null && defender.hasStatusEffect(LOST_SHIELD_WARD.entry)) {
			float slowSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.shield_of_the_lost_slow_duration_seconds);
			applyHarmfulEffect(LOST_SHIELD_SLOW, attacker, defender, slowSeconds);
		}
	}

	/**
	 * Shared helper to apply a harmful status effect entry if allowed by friendly-fire / relation rules.
	 */
	public static boolean applyHarmfulEffect(Effects.Entry entry, LivingEntity target, @Nullable Entity source, float durationSeconds) {
		if (entry.entry == null || durationSeconds <= 0.0F || !target.isAlive() || !isHarmfulEffectAllowed(source, target)) {
			return false;
		}
		int durationTicks = Math.max(1, Math.round(durationSeconds * 20.0F));
		return target.addStatusEffect(new StatusEffectInstance(entry.entry, durationTicks, 0, false, true, true), source);
	}

	/**
	 * Iceborn Gauntlet stacking slow debuff ({@code morerpgitem:iceborn_chill}).
	 * Reduces movement speed by 20% per stack (up to 2 stacks).
	 */
	public static final Effects.Entry ICEBORN_CHILL = add(
			new Effects.Entry(
					MoreRpgItem.id("iceborn_chill"),
					"Iceborn Chill",
					"Reduces movement speed by 20% per stack.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0x5CC8FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									-0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Băng Giá Trì Trệ",
			"Giảm 20% tốc độ di chuyển mỗi tầng."
	);

	/**
	 * GaunBow Companion critical-hit overdrive buff ({@code morerpgitem:gaunbow_overdrive}).
	 * Doubles the glove's passive bonuses (+5.5% Ranged Damage and +0.25 Arrow Velocity).
	 */
	public static final Effects.Entry GAUNBOW_OVERDRIVE = add(
			new Effects.Entry(
					MoreRpgItem.id("gaunbow_overdrive"),
					"GaunBow Overdrive",
					"Increases Ranged Damage by 5.5% and Arrow Velocity by 0.25.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x62E69E),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes_RangedWeapon.DAMAGE.id,
									0.055F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes_RangedWeapon.VELOCITY.id,
									0.25F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					))
			),
			"Xạ Thủ Cộng Hưởng",
			"Tăng thêm 5.5% sát thương tầm xa và 0.25 tốc độ mũi tên."
	);

	/**
	 * Diadem of Song aura buff ({@code morerpgitem:diadem_of_song_aura}).
	 * Increases incoming healing received by 20%.
	 */
	public static final Effects.Entry DIADEM_OF_SONG_AURA = add(
			new Effects.Entry(
					MoreRpgItem.id("diadem_of_song_aura"),
					"Harmony of Song",
					"Increases healing received by 20%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x62E6FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellEngineAttributes.HEALING_TAKEN.id.toString(),
									0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Khúc Ca Hồi Sinh",
			"Tăng 20% lượng hồi phục nhận vào."
	);

	/**
	 * Mortal Reminder bleed debuff ({@code morerpgitem:bleed}).
	 * Deals 0.2% of the target's Max Health as damage every second.
	 */
	public static final Effects.Entry BLEED = add(
			new Effects.Entry(
					MoreRpgItem.id("bleed"),
					"Bleed",
					"Deals 0.2% of Max Health as damage every second.",
					new BleedStatusEffect(StatusEffectCategory.HARMFUL, 0xB81D2B)
			),
			"Chảy Máu",
			"Gây 0.2% Máu tối đa thành sát thương mỗi giây."
	);

	/**
	 * Terminus stacking buff ({@code morerpgitem:terminus_focus}).
	 * Grants +1 Armor Penetration and +0.025 Arrow Velocity per stack (up to 20 stacks).
	 */
	public static final Effects.Entry TERMINUS_FOCUS = add(
			new Effects.Entry(
					MoreRpgItem.id("terminus_focus"),
					"Terminus Focus",
					"Increases Armor Penetration and Arrow Velocity per stack.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x5CE6E0)
			),
			"Tập Trung Tận Thế",
			"Tăng Xuyên Giáp và tốc độ mũi tên theo mỗi tầng cộng dồn."
	);

	private record TrackedBowArrow(
			UUID shooterUuid,
			net.minecraft.server.world.ServerWorld world,
			long spawnTick,
			boolean eclipingBow
	) {
	}

	private static final Map<UUID, Long> MORTAL_REMINDER_BLEED_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> ECLIPING_BOW_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, TrackedBowArrow> ECLIPING_TRACKED_ARROWS = new ConcurrentHashMap<>();
	private static final Map<UUID, TrackedBowArrow> TERMINUS_TRACKED_ARROWS = new ConcurrentHashMap<>();
	private static final Map<UUID, Integer> TERMINUS_STACKS = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> TERMINUS_EXPIRES_AT = new ConcurrentHashMap<>();
	private record PendingDominikArrow(
			ServerWorld world,
			UUID shooterUuid,
			net.minecraft.item.ItemStack arrowStack,
			net.minecraft.item.ItemStack weaponStack,
			net.minecraft.util.math.Vec3d velocity,
			double damage,
			boolean critical,
			long fireAtTick
	) {
	}

	private static final java.util.Set<UUID> DOMINIK_BONUS_ARROWS = ConcurrentHashMap.newKeySet();
	private static final java.util.List<PendingDominikArrow> PENDING_DOMINIK_ARROWS = new java.util.concurrent.CopyOnWriteArrayList<>();
	private static final Identifier TERMINUS_ARMOR_PEN_MODIFIER_ID = MoreRpgItem.id("terminus_armor_penetration");
	private static final Identifier TERMINUS_VELOCITY_MODIFIER_ID = MoreRpgItem.id("terminus_arrow_velocity");

	/**
	 * Longinus Glaive stacking armor-reduction debuff ({@code morerpgitem:shatter}).
	 * Reduces target Armor by 6% per stack (up to 5 stacks = -30%).
	 */
	public static final Effects.Entry LONGINUS_SHATTER = add(
			new Effects.Entry(
					MoreRpgItem.id("shatter"),
					"Shatter",
					"Reduces Armor by 6% per stack.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0x62C8FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR.getIdAsString(),
									-0.06F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
							)
					))
			),
			"Phá Vỡ",
			"Giảm 6% Giáp mỗi tầng."
	);

	/**
	 * The Dinister on-hit proc mitigation buff ({@code morerpgitem:dinister_dispel}).
	 * Reduces incoming damage taken by 20%.
	 */
	public static final Effects.Entry DINISTER_DISPEL = add(
			new Effects.Entry(
					MoreRpgItem.id("dinister_dispel"),
					"Dispel Ward",
					"Reduces incoming damage taken by 20%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x4DA6FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellEngineAttributes.DAMAGE_TAKEN.id.toString(),
									-0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Hộ Thể Hóa Giải",
			"Giảm 20% sát thương nhận vào."
	);

	/**
	 * Clave Santi critical-hit movement speed buff ({@code morerpgitem:gift_of_the_swift}).
	 * Increases movement speed by 20%.
	 */
	public static final Effects.Entry CLAVE_SANTI_SWIFT = add(
			new Effects.Entry(
					MoreRpgItem.id("gift_of_the_swift"),
					"Gift of the Swift",
					"Increases movement speed by 20%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xFFE066),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Tốc Hành Thánh Ân",
			"Tăng 20% tốc độ di chuyển."
	);

	/**
	 * Frost Hammer on-hit slow debuff ({@code morerpgitem:frost_hammer_chill}).
	 */
	public static final Effects.Entry FROST_HAMMER_CHILL = add(
			new Effects.Entry(
					MoreRpgItem.id("frost_hammer_chill"),
					"Frostbite",
					"Reduces Movement Speed by 20%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0x62D8FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									-0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Hàn Băng Tê Cóng",
			"Giảm 20% tốc độ di chuyển."
	);

	/**
	 * Frost Hammer on-hit mobility buff ({@code morerpgitem:frost_hammer_stride}).
	 */
	public static final Effects.Entry FROST_HAMMER_STRIDE = add(
			new Effects.Entry(
					MoreRpgItem.id("frost_hammer_stride"),
					"Glacial Stride",
					"Increases Movement Speed by 10%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x99EEFF),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Băng Bộ",
			"Tăng 10% tốc độ di chuyển."
	);

	/**
	 * HullBreaker nearby ally aura ({@code morerpgitem:hullbreaker_aura}).
	 */
	public static final Effects.Entry HULLBREAKER_AURA = add(
			new Effects.Entry(
					MoreRpgItem.id("hullbreaker_aura"),
					"Boarding Bulwark",
					"Increases Armor by 2 and Armor Toughness by 2.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xD49A4A),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR.getIdAsString(),
									2.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR_TOUGHNESS.getIdAsString(),
									2.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					))
			),
			"Pháo Đài Tiên Phong",
			"Tăng 2 Giáp và 2 Độ Cứng Giáp."
	);

	/**
	 * Eclipse Rising Moon temporary shield indicator ({@code morerpgitem:rising_moon}).
	 * Tracks the 5s golden Absorption shield granted every 3rd normal attack.
	 */
	public static final Effects.Entry ECLIPSE_RISING_MOON = add(
			new Effects.Entry(
					MoreRpgItem.id("rising_moon"),
					"Rising Moon",
					"Protected by golden Absorption hearts from Eclipse.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xFF9F43)
			),
			"Trăng Khuyết Hộ Thể",
			"Nhận khiên tim vàng từ thanh đại kiếm Eclipse."
	);

	/**
	 * Night Harvester bonus reach buff ({@code morerpgitem:night_harvester_reach}).
	 */
	public static final Effects.Entry NIGHT_HARVESTER_REACH = add(
			new Effects.Entry(
					MoreRpgItem.id("night_harvester_reach"),
					"Shadow Reach",
					"Increases Attack Range by 1.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x3EF0C5),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									1.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					))
			),
			"Thu Hoạch Bóng Đêm",
			"Tăng 1 tầm đánh."
	);

	/**
	 * Stripe Breaker post-block surge buff ({@code morerpgitem:stripe_breaker_rush}).
	 */
	public static final Effects.Entry STRIPE_BREAKER_RUSH = add(
			new Effects.Entry(
					MoreRpgItem.id("stripe_breaker_rush"),
					"Halting Rush",
					"Increases Movement Speed by 50%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x62E6FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									0.50F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Chấn Xung Bứt Tốc",
			"Tăng 50% tốc độ di chuyển."
	);

	/**
	 * Gnoll Cleaver stacking Rage Power buff ({@code morerpgitem:gnoll_cleaver_frenzy}).
	 */
	public static final Effects.Entry GNOLL_CLEAVER_FRENZY = add(
			new Effects.Entry(
					MoreRpgItem.id("gnoll_cleaver_frenzy"),
					"Gnoll Fury",
					"Increases Rage Power by 1% per stack.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xFF7B2E),
					new EffectConfig(List.of(
							new AttributeModifier(
									MRPGCEntityAttributes.RAGE_MODIFIER.getIdAsString(),
									0.01F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Cuồng Nộ Linh Cẩu",
			"Tăng 1% Rage Power mỗi tầng."
	);

	/**
	 * Hyoga Edge enemy movement slow ({@code morerpgitem:hyoga_edge_chill}).
	 */
	public static final Effects.Entry HYOGA_EDGE_CHILL = add(
			new Effects.Entry(
					MoreRpgItem.id("hyoga_edge_chill"),
					"Glacial Freeze",
					"Reduces Movement Speed by 15%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0x5CE1FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									-0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Băng Hồn Trì Trệ",
			"Giảm 15% tốc độ di chuyển."
	);

	/**
	 * Hyoga Edge stacking attack speed buff ({@code morerpgitem:hyoga_edge_frenzy}).
	 */
	public static final Effects.Entry HYOGA_EDGE_FRENZY = add(
			new Effects.Entry(
					MoreRpgItem.id("hyoga_edge_frenzy"),
					"Glacial Tempo",
					"Increases Attack Speed by 0.05 per stack.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x8CF2FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_SPEED.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					))
			),
			"Nhịp Băng Gia Tốc",
			"Tăng 0.05 tốc độ đánh mỗi tầng."
	);

	/**
	 * Devil Handshake stacking Attack Speed & Movement Speed buff ({@code morerpgitem:devil_handshake_frenzy}).
	 */
	public static final Effects.Entry DEVIL_HANDSHAKE_FRENZY = add(
			new Effects.Entry(
					MoreRpgItem.id("devil_handshake_frenzy"),
					"Hellish Tempo",
					"Increases Attack Speed by 5% and Movement Speed by 5% per stack.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xD93B2B),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_SPEED.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Giao Ước Cuồng Nhiệt",
			"Tăng 5% tốc độ đánh và 5% tốc độ di chuyển mỗi tầng."
	);

	private record VanillaCritContext(UUID targetUuid, long worldTime) {
	}

	private record ActiveEclipseShield(long expireTick, float bonusAbsorption) {
	}

	private static final Map<UUID, Long> GAUNBOW_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> FAFNIR_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> LONGINUS_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> DINISTER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> CURSE_OF_DEATH_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> FROST_HAMMER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> ECLIPSE_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> SUNDERED_SKY_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> NIGHT_HARVESTER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> CLEAVE_SPLASH_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> GALLANT_RAPIER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> DISCIPLINED_RAPIER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> GORE_DRINKER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> STRIPE_BREAKER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Integer> HULLBREAKER_HIT_COUNTS = new ConcurrentHashMap<>();
	private static final Map<UUID, Integer> ECLIPSE_HIT_COUNTS = new ConcurrentHashMap<>();
	private static final Map<UUID, Integer> DISCIPLINED_RAPIER_HIT_COUNTS = new ConcurrentHashMap<>();
	private static final Map<UUID, Integer> GNOLL_CLEAVER_HIT_COUNTS = new ConcurrentHashMap<>();
	private static final Map<UUID, Integer> BLACK_HOLE_GAUNTLET_HIT_COUNTS = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> GNOLL_CLEAVER_LAST_HIT_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, ActiveEclipseShield> ECLIPSE_ACTIVE_SHIELDS = new ConcurrentHashMap<>();
	private static final java.util.Set<UUID> HULLBREAKER_SLAM_IN_PROGRESS = ConcurrentHashMap.newKeySet();
	private static final java.util.Set<UUID> WEAPON_SPLASH_IN_PROGRESS = ConcurrentHashMap.newKeySet();
	private static final Map<UUID, VanillaCritContext> PENDING_VANILLA_MELEE_CRITS = new ConcurrentHashMap<>();
	private static final Identifier ECLIPSE_MAX_ABSORPTION_MODIFIER_ID = MoreRpgItem.id("eclipse_rising_moon_absorption");
	private static final Identifier PHANTOM_DANCER_CRIT_MODIFIER_ID = MoreRpgItem.id("phantom_dancer_crit_chance");
	private static final Identifier PHANTOM_DANCER_EVASION_MODIFIER_ID = MoreRpgItem.id("phantom_dancer_evasion_chance");
	private static final Identifier UMBRAL_GLAIVE_AD_MODIFIER_ID = MoreRpgItem.id("umbral_glaive_darkness_attack_damage");
	private static final Identifier MAGE_ARMGUARD_ARMOR_MODIFIER_ID = MoreRpgItem.id("mage_armguard_armor");
	private static final Identifier DIADEM_OF_GUARDIAN_SPEED_MODIFIER_ID = MoreRpgItem.id("diadem_of_guardian_speed");
	private static final Identifier DIADEM_OF_GUARDIAN_KB_MODIFIER_ID = MoreRpgItem.id("diadem_of_guardian_knockback_resistance");

	/**
	 * Applies or stacks {@link #ICEBORN_CHILL} (up to configured max stacks) on normal attacks.
	 */
	public static void applyIcebornChill(LivingEntity attacker, LivingEntity target) {
		if (ICEBORN_CHILL.entry == null
				|| attacker.getWorld().isClient()
				|| !attacker.isAlive()
				|| !target.isAlive()
				|| !isHarmfulEffectAllowed(attacker, target)) {
			return;
		}
		float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.iceborn_gauntlet_slow_duration_seconds);
		int maxStacks = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.iceborn_gauntlet_max_stacks);
		if (durationSeconds <= 0.0F) {
			return;
		}
		var existing = target.getStatusEffect(ICEBORN_CHILL.entry);
		int nextAmplifier = existing != null ? Math.min(maxStacks - 1, existing.getAmplifier() + 1) : 0;
		int durationTicks = Math.max(1, Math.round(durationSeconds * 20.0F));
		target.addStatusEffect(new StatusEffectInstance(ICEBORN_CHILL.entry, durationTicks, nextAmplifier, false, true, true), attacker);
	}

	/**
	 * Triggers {@link #GAUNBOW_OVERDRIVE} on critical hit if off internal cooldown.
	 */
	public static void tryTriggerGaunbowCompanion(PlayerEntity player) {
		if (GAUNBOW_OVERDRIVE.entry == null || player.getWorld().isClient() || !player.isAlive()) {
			return;
		}
		long now = player.getWorld().getTime();
		long readyAt = GAUNBOW_COOLDOWN_UNTIL.getOrDefault(player.getUuid(), 0L);
		if (now < readyAt) {
			return;
		}
		float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.gaunbow_companion_buff_duration_seconds);
		float cooldownSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.gaunbow_companion_cooldown_seconds);
		if (applyBeneficialEffect(GAUNBOW_OVERDRIVE, player, player, durationSeconds)) {
			GAUNBOW_COOLDOWN_UNTIL.put(player.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}
	}

	/**
	 * Returns total magic Spell Power across all individual magic SpellSchools.
	 */
	public static double getTotalMagicSpellPower(LivingEntity entity) {
		double totalSpellPower = 0.0;
		for (SpellSchool school : SpellSchools.all()) {
			if (school.archetype == SpellSchool.Archetype.MAGIC
					&& school != SpellSchools.GENERIC
					&& school.attributeEntry != null) {
				totalSpellPower += Math.max(0.0, entity.getAttributeValue(school.attributeEntry));
			}
		}
		return totalSpellPower;
	}

	/**
	 * Updates Mage Armguard's dynamic Armor bonus equal to 10% of the sum of all magic Spell Power attributes.
	 */
	public static void updateMageArmguardArmor(LivingEntity entity, boolean equipped) {
		if (entity.getWorld().isClient()) {
			return;
		}
		var armorInstance = entity.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
		if (armorInstance == null) {
			return;
		}
		if (!equipped || !entity.isAlive()) {
			armorInstance.removeModifier(MAGE_ARMGUARD_ARMOR_MODIFIER_ID);
			return;
		}

		double totalSpellPower = getTotalMagicSpellPower(entity);
		double ratio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.mage_armguard_spell_power_to_armor_ratio);
		double bonusArmor = Math.round(totalSpellPower * ratio * 100.0) / 100.0;

		var existing = armorInstance.getModifier(MAGE_ARMGUARD_ARMOR_MODIFIER_ID);
		if (bonusArmor <= 0.0) {
			if (existing != null) {
				armorInstance.removeModifier(MAGE_ARMGUARD_ARMOR_MODIFIER_ID);
			}
			return;
		}
		if (existing == null || Math.abs(existing.value() - bonusArmor) > 1e-4) {
			armorInstance.removeModifier(MAGE_ARMGUARD_ARMOR_MODIFIER_ID);
			armorInstance.addTemporaryModifier(new EntityAttributeModifier(
					MAGE_ARMGUARD_ARMOR_MODIFIER_ID,
					bonusArmor,
					EntityAttributeModifier.Operation.ADD_VALUE
			));
		}
	}

	/**
	 * Periodically grants {@link #DIADEM_OF_SONG_AURA} to the wearer and nearby allies within configured bounds.
	 */
	public static void updateDiademOfSongAura(LivingEntity wearer) {
		if (DIADEM_OF_SONG_AURA.entry == null || wearer.getWorld().isClient() || !wearer.isAlive()) {
			return;
		}
		double radiusXZ = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.diadem_of_song_horizontal_radius);
		double radiusY = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.diadem_of_song_vertical_radius);
		double durationSeconds = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.diadem_of_song_aura_duration_seconds);
		int durationTicks = Math.max(20, (int) Math.round(durationSeconds * 20.0));
		for (LivingEntity target : ModSpells.collectHelpfulTargets(wearer.getWorld(), wearer, radiusXZ, radiusY)) {
			target.addStatusEffect(new StatusEffectInstance(DIADEM_OF_SONG_AURA.entry, durationTicks, 0, true, false, true), wearer);
		}
	}

	/**
	 * Returns true if the entity is currently using/raising a shield item.
	 */
	public static boolean isRaisingShield(LivingEntity entity) {
		if (!entity.isUsingItem()) {
			return false;
		}
		var activeItem = entity.getActiveItem();
		if (activeItem.isEmpty()) {
			return false;
		}
		return activeItem.getItem() instanceof ShieldItem || activeItem.getUseAction() == UseAction.BLOCK;
	}

	/**
	 * Applies or removes Diadem of Guardian's Movement Speed and Knockback Resistance bonuses while raising a shield.
	 */
	public static void updateDiademOfGuardianShieldBuff(LivingEntity entity, boolean equipped) {
		if (entity.getWorld().isClient()) {
			return;
		}
		boolean active = equipped && entity.isAlive() && isRaisingShield(entity);
		double speedBonus = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.diadem_of_guardian_shield_speed_bonus);
		double knockbackBonus = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.diadem_of_guardian_shield_knockback_resistance_bonus);

		setTemporaryAttributeModifier(
				entity,
				EntityAttributes.GENERIC_MOVEMENT_SPEED,
				DIADEM_OF_GUARDIAN_SPEED_MODIFIER_ID,
				speedBonus,
				EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE,
				active
		);
		setTemporaryAttributeModifier(
				entity,
				EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE,
				DIADEM_OF_GUARDIAN_KB_MODIFIER_ID,
				knockbackBonus,
				EntityAttributeModifier.Operation.ADD_VALUE,
				active
		);
	}

	private static void setTemporaryAttributeModifier(
			LivingEntity entity,
			RegistryEntry<EntityAttribute> attribute,
			Identifier modifierId,
			double value,
			EntityAttributeModifier.Operation operation,
			boolean active
	) {
		var instance = entity.getAttributeInstance(attribute);
		if (instance == null) {
			return;
		}
		var existing = instance.getModifier(modifierId);
		if (!active || value <= 0.0) {
			if (existing != null) {
				instance.removeModifier(modifierId);
			}
			return;
		}
		if (existing == null || existing.operation() != operation || Math.abs(existing.value() - value) > 1e-4) {
			instance.removeModifier(modifierId);
			instance.addTemporaryModifier(new EntityAttributeModifier(modifierId, value, operation));
		}
	}

	/**
	 * Returns bonus damage equal to a configured fraction of the target's current health
	 * when attacking with Fafnir Red Sword off internal cooldown.
	 */
	public static float getFafnirRedSwordBonusDamage(LivingEntity attacker, LivingEntity target) {
		if (attacker.getWorld().isClient() || !attacker.isAlive() || !target.isAlive()) {
			return 0.0F;
		}
		var fafnirItem = vao.morerpgitem.item.ModEquipment.FAFNIR_RED_SWORD.item();
		if (fafnirItem == null || !attacker.getMainHandStack().isOf(fafnirItem)) {
			return 0.0F;
		}
		long now = attacker.getWorld().getTime();
		long readyAt = FAFNIR_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
		if (now < readyAt) {
			return 0.0F;
		}
		double ratio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.fafnir_red_sword_current_health_damage_ratio);
		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.fafnir_red_sword_cooldown_seconds);
		float bonusDamage = (float) Math.max(0.0, target.getHealth() * ratio);
		if (bonusDamage <= 0.0F) {
			return 0.0F;
		}
		if (cooldownSeconds > 0.0) {
			FAFNIR_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}
		return bonusDamage;
	}

	/**
	 * Applies or stacks {@link #LONGINUS_SHATTER} (-6% Armor per stack, up to 5 stacks) when hitting with Longinus Glaive or Black Cleaver.
	 */
	public static void tryApplyLonginusShatter(LivingEntity attacker, LivingEntity target) {
		if (LONGINUS_SHATTER.entry == null
				|| attacker.getWorld().isClient()
				|| !attacker.isAlive()
				|| !target.isAlive()
				|| !isHarmfulEffectAllowed(attacker, target)) {
			return;
		}
		var glaiveItem = vao.morerpgitem.item.ModEquipment.LONGINUS_GLAIVE.item();
		var blackCleaverItem = vao.morerpgitem.item.ModEquipment.BLACK_CLEAVER.item();
		var stack = attacker.getMainHandStack();
		if ((glaiveItem == null || !stack.isOf(glaiveItem))
				&& (blackCleaverItem == null || !stack.isOf(blackCleaverItem))) {
			return;
		}
		long now = attacker.getWorld().getTime();
		long readyAt = LONGINUS_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
		if (now < readyAt) {
			return;
		}
		float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.longinus_glaive_shatter_duration_seconds);
		int maxStacks = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.longinus_glaive_shatter_max_stacks);
		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.longinus_glaive_shatter_cooldown_seconds);
		if (durationSeconds <= 0.0F) {
			return;
		}

		var existing = target.getStatusEffect(LONGINUS_SHATTER.entry);
		int nextAmplifier = existing != null ? Math.min(maxStacks - 1, existing.getAmplifier() + 1) : 0;
		int durationTicks = Math.max(1, Math.round(durationSeconds * 20.0F));
		if (target.addStatusEffect(new StatusEffectInstance(LONGINUS_SHATTER.entry, durationTicks, nextAmplifier, false, true, true), attacker)) {
			if (cooldownSeconds > 0.0) {
				LONGINUS_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
			}
		}
	}

	/**
	 * Rolls The Dinister's 20% Dispel proc on direct attacks, granting 20% damage reduction for 5s (20s cooldown).
	 */
	public static void tryTriggerDinisterDispel(LivingEntity attacker) {
		if (DINISTER_DISPEL.entry == null || attacker.getWorld().isClient() || !attacker.isAlive()) {
			return;
		}
		var dinisterItem = vao.morerpgitem.item.ModEquipment.THE_DINISTER.item();
		if (dinisterItem == null || !attacker.getMainHandStack().isOf(dinisterItem)) {
			return;
		}
		long now = attacker.getWorld().getTime();
		long readyAt = DINISTER_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
		if (now < readyAt) {
			return;
		}
		double procChance = Math.clamp(MoreRpgItem.TWEAKS_CONFIG.value.the_dinister_dispel_proc_chance, 0.0, 1.0);
		if (procChance <= 0.0 || attacker.getRandom().nextDouble() >= procChance) {
			return;
		}
		float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.the_dinister_dispel_duration_seconds);
		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.the_dinister_dispel_cooldown_seconds);
		if (applyBeneficialEffect(DINISTER_DISPEL, attacker, attacker, durationSeconds) && cooldownSeconds > 0.0) {
			DINISTER_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}
	}

	/**
	 * Returns effective target Armor after applying flat and percentage Armor Penetration
	 * from {@link ModAttributes} and Rank Breaker's direct melee penetration.
	 */
	public static float getAdjustedArmorAfterPenetration(
			net.minecraft.entity.damage.DamageSource source,
			LivingEntity target,
			float armor
	) {
		boolean isProjectile = source.getSource() instanceof net.minecraft.entity.projectile.PersistentProjectileEntity;
		if (armor <= 0.0F || (!source.isDirect() && !isProjectile)) {
			return armor;
		}
		if (!(source.getAttacker() instanceof LivingEntity attacker) || attacker == target) {
			return armor;
		}

		double flatPen = attacker.getAttributeInstance(ModAttributes.ARMOR_PENETRATION) != null
				? Math.max(0.0, attacker.getAttributeValue(ModAttributes.ARMOR_PENETRATION))
				: 0.0;
		var rankBreakerItem = vao.morerpgitem.item.ModEquipment.RANK_BREAKER.item();
		if (source.isDirect() && rankBreakerItem != null && attacker.getMainHandStack().isOf(rankBreakerItem)) {
			flatPen += Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.rank_breaker_armor_penetration);
		}

		double pctPen = attacker.getAttributeInstance(ModAttributes.ARMOR_PENETRATION_PERCENTAGE) != null
				? Math.max(0.0, (attacker.getAttributeValue(ModAttributes.ARMOR_PENETRATION_PERCENTAGE) - 100.0) / 100.0)
				: 0.0;

		float afterPct = armor * Math.max(0.0F, 1.0F - Math.min(1.0F, (float) pctPen));
		return Math.max(0.0F, afterPct - (float) flatPen);
	}

	/**
	 * Handles projectile spawn effects for Dominik's Regards (pierce), Ecliping Bow (empowered 2x speed),
	 * and Terminus (shot tracking).
	 */
	public static void onRangedProjectileSpawn(
			net.minecraft.entity.projectile.PersistentProjectileEntity projectile,
			net.minecraft.server.world.ServerWorld world
	) {
		var weaponStack = projectile.getWeaponStack();
		if (weaponStack.isEmpty()) {
			return;
		}
		var dominiksItem = vao.morerpgitem.item.ModEquipment.DOMINIKS_REGARDS.item();
		if (dominiksItem != null && weaponStack.isOf(dominiksItem)) {
			if (projectile.getPierceLevel() < 1) {
				((vao.morerpgitem.mixin.PersistentProjectileEntityAccessor) projectile).morerpgitem$setPierceLevel((byte) 1);
			}
			if (!DOMINIK_BONUS_ARROWS.remove(projectile.getUuid())
					&& projectile.getOwner() instanceof LivingEntity shooter) {
				double extraChance = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.dominiks_regards_extra_arrow_chance);
				if (world.random.nextFloat() < extraChance) {
					PENDING_DOMINIK_ARROWS.add(new PendingDominikArrow(
							world,
							shooter.getUuid(),
							projectile.getItemStack().copy(),
							weaponStack.copy(),
							projectile.getVelocity(),
							projectile.getDamage(),
							projectile.isCritical(),
							world.getTime() + 4L
					));
				}
			}
		}
		if (!(projectile.getOwner() instanceof LivingEntity shooter)) {
			return;
		}
		long now = world.getTime();
		var eclipingItem = vao.morerpgitem.item.ModEquipment.ECLIPING_BOW.item();
		if (eclipingItem != null
				&& weaponStack.isOf(eclipingItem)
				&& !ECLIPING_TRACKED_ARROWS.containsKey(projectile.getUuid())
				&& now >= ECLIPING_BOW_COOLDOWN_UNTIL.getOrDefault(shooter.getUuid(), 0L)) {
			double speedMult = Math.max(1.0, MoreRpgItem.TWEAKS_CONFIG.value.ecliping_bow_empowered_velocity_multiplier);
			if (speedMult > 1.0) {
				projectile.setVelocity(projectile.getVelocity().multiply(speedMult));
				projectile.velocityModified = true;
			}
			ECLIPING_TRACKED_ARROWS.put(projectile.getUuid(), new TrackedBowArrow(shooter.getUuid(), world, now, true));
		}

		var terminusItem = vao.morerpgitem.item.ModEquipment.TERMINUS.item();
		if (terminusItem != null && weaponStack.isOf(terminusItem)) {
			long inactivityTicks = Math.max(20L, Math.round(Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.terminus_inactivity_seconds) * 20.0));
			TERMINUS_EXPIRES_AT.put(shooter.getUuid(), now + inactivityTicks);
			TERMINUS_TRACKED_ARROWS.put(projectile.getUuid(), new TrackedBowArrow(shooter.getUuid(), world, now, false));
		}
	}

	/**
	 * Applies Mortal Reminder, Ecliping Bow, and Terminus on-hit LivingEntity effects.
	 */
	public static void applyRangedArrowOnHitEffects(
			LivingEntity attacker,
			LivingEntity target,
			net.minecraft.entity.projectile.PersistentProjectileEntity projectile
	) {
		if (attacker.getWorld().isClient() || !attacker.isAlive() || !target.isAlive()) {
			return;
		}
		var weaponStack = projectile.getWeaponStack();
		long now = attacker.getWorld().getTime();

		var mortalReminderItem = vao.morerpgitem.item.ModEquipment.MORTAL_REMINDER.item();
		if (mortalReminderItem != null && weaponStack.isOf(mortalReminderItem)) {
			float incinerateSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.mortal_reminder_incinerate_duration_seconds);
			applyHarmfulEffect(INCINERATE, target, attacker, incinerateSec);

			long readyAt = MORTAL_REMINDER_BLEED_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
			if (now >= readyAt) {
				float bleedSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.mortal_reminder_bleed_duration_seconds);
				double bleedCdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.mortal_reminder_bleed_cooldown_seconds);
				if (applyHarmfulEffect(BLEED, target, attacker, bleedSec) && bleedCdSec > 0.0) {
					MORTAL_REMINDER_BLEED_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(bleedCdSec * 20.0)));
				}
			}
		}

		if (ECLIPING_TRACKED_ARROWS.remove(projectile.getUuid()) != null) {
			double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.ecliping_bow_cooldown_seconds);
			if (cdSec > 0.0) {
				ECLIPING_BOW_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cdSec * 20.0)));
			}
			ECLIPING_TRACKED_ARROWS.entrySet().removeIf(e -> e.getValue().shooterUuid().equals(attacker.getUuid()));
		}

		if (TERMINUS_TRACKED_ARROWS.remove(projectile.getUuid()) != null) {
			int maxStacks = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.terminus_max_stacks);
			int nextStacks = Math.min(maxStacks, TERMINUS_STACKS.getOrDefault(attacker.getUuid(), 0) + 1);
			TERMINUS_STACKS.put(attacker.getUuid(), nextStacks);
			long inactivityTicks = Math.max(20L, Math.round(Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.terminus_inactivity_seconds) * 20.0));
			TERMINUS_EXPIRES_AT.put(attacker.getUuid(), now + inactivityTicks);
			updateTerminusBuffModifiers(attacker, nextStacks);
			if (attacker instanceof net.minecraft.server.network.ServerPlayerEntity serverPlayer) {
				serverPlayer.sendMessage(
						net.minecraft.text.Text.translatable("message.morerpgitem.terminus_stacks", nextStacks, maxStacks),
						true
				);
			}
		}
	}

	/**
	 * Cleans up tracked empowered arrows when unloaded without hitting a LivingEntity.
	 */
	public static void onRangedProjectileUnload(Entity entity) {
		if (!(entity instanceof net.minecraft.entity.projectile.PersistentProjectileEntity)) {
			return;
		}
		UUID arrowId = entity.getUuid();
		ECLIPING_TRACKED_ARROWS.remove(arrowId);
		TrackedBowArrow missedTerminus = TERMINUS_TRACKED_ARROWS.remove(arrowId);
		if (missedTerminus != null) {
			resetTerminusStacks(missedTerminus.world().getServer(), missedTerminus.shooterUuid());
		}
	}

	/**
	 * Discards any tracked empowered arrows and clears Terminus stacks when a player disconnects.
	 */
	public static void onPlayerDisconnectRangedCleanup(net.minecraft.server.network.ServerPlayerEntity player) {
		UUID playerUuid = player.getUuid();
		discardTrackedArrowsForPlayer(ECLIPING_TRACKED_ARROWS, playerUuid);
		discardTrackedArrowsForPlayer(TERMINUS_TRACKED_ARROWS, playerUuid);
		TERMINUS_STACKS.remove(playerUuid);
		TERMINUS_EXPIRES_AT.remove(playerUuid);
		updateTerminusBuffModifiers(player, 0);
	}

	private static void discardTrackedArrowsForPlayer(Map<UUID, TrackedBowArrow> map, UUID playerUuid) {
		for (var entry : List.copyOf(map.entrySet())) {
			if (entry.getValue().shooterUuid().equals(playerUuid)) {
				map.remove(entry.getKey());
				Entity arrow = entry.getValue().world().getEntity(entry.getKey());
				if (arrow != null && !arrow.isRemoved()) {
					arrow.discard();
				}
			}
		}
	}

	private static void resetTerminusStacks(@Nullable MinecraftServer server, UUID shooterUuid) {
		TERMINUS_STACKS.remove(shooterUuid);
		TERMINUS_EXPIRES_AT.remove(shooterUuid);
		if (server != null) {
			var player = server.getPlayerManager().getPlayer(shooterUuid);
			if (player != null) {
				updateTerminusBuffModifiers(player, 0);
			}
		}
	}

	private static void updateTerminusBuffModifiers(LivingEntity entity, int stacks) {
		if (entity.getWorld().isClient()) {
			return;
		}
		boolean active = stacks > 0 && entity.isAlive();
		double armorPen = active ? stacks * Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.terminus_armor_pen_per_stack) : 0.0;
		double velocityBonus = active ? stacks * Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.terminus_velocity_per_stack) : 0.0;
		setTemporaryAttributeModifier(
				entity,
				ModAttributes.ARMOR_PENETRATION,
				TERMINUS_ARMOR_PEN_MODIFIER_ID,
				armorPen,
				EntityAttributeModifier.Operation.ADD_VALUE,
				active
		);
		if (EntityAttributes_RangedWeapon.VELOCITY.entry != null) {
			setTemporaryAttributeModifier(
					entity,
					EntityAttributes_RangedWeapon.VELOCITY.entry,
					TERMINUS_VELOCITY_MODIFIER_ID,
					velocityBonus,
					EntityAttributeModifier.Operation.ADD_VALUE,
					active
			);
		}
		if (TERMINUS_FOCUS.entry != null) {
			if (active) {
				long now = entity.getWorld().getTime();
				long expiresAt = TERMINUS_EXPIRES_AT.getOrDefault(entity.getUuid(), now + 100L);
				int remainingTicks = Math.max(20, (int) (expiresAt - now));
				entity.addStatusEffect(
						new StatusEffectInstance(TERMINUS_FOCUS.entry, remainingTicks, Math.max(0, stacks - 1), false, false, true),
						entity
				);
			} else {
				entity.removeStatusEffect(TERMINUS_FOCUS.entry);
			}
		}
	}

	private static void tickTrackedRangedArrows(MinecraftServer server) {
		for (var pending : PENDING_DOMINIK_ARROWS) {
			if (pending.world().getTime() < pending.fireAtTick()) {
				continue;
			}
			PENDING_DOMINIK_ARROWS.remove(pending);
			if (pending.world().getEntity(pending.shooterUuid()) instanceof LivingEntity shooter && shooter.isAlive()) {
				var extra = new net.minecraft.entity.projectile.ArrowEntity(pending.world(), shooter, pending.arrowStack(), pending.weaponStack());
				extra.setPosition(shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ());
				var vel = pending.velocity();
				extra.setVelocity(vel.x, vel.y, vel.z, (float) vel.length(), 2.0F);
				extra.setDamage(pending.damage());
				extra.setCritical(pending.critical());
				extra.pickupType = net.minecraft.entity.projectile.PersistentProjectileEntity.PickupPermission.CREATIVE_ONLY;
				((vao.morerpgitem.mixin.PersistentProjectileEntityAccessor) extra).morerpgitem$setPierceLevel((byte) 1);
				DOMINIK_BONUS_ARROWS.add(extra.getUuid());
				pending.world().spawnEntity(extra);
				pending.world().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
						net.minecraft.sound.SoundEvents.ITEM_CROSSBOW_SHOOT, shooter.getSoundCategory(), 1.0F, 1.0F);
			}
		}
		long timeoutTicks = Math.max(20L, Math.round(Math.max(1.0, MoreRpgItem.TWEAKS_CONFIG.value.ranged_empowered_arrow_timeout_seconds) * 20.0));

		for (var entry : List.copyOf(ECLIPING_TRACKED_ARROWS.entrySet())) {
			UUID arrowId = entry.getKey();
			TrackedBowArrow tracked = entry.getValue();
			var shooter = server.getPlayerManager().getPlayer(tracked.shooterUuid());
			Entity entity = tracked.world().getEntity(arrowId);
			if (entity == null || !entity.isAlive() || entity.isRemoved()) {
				ECLIPING_TRACKED_ARROWS.remove(arrowId);
				continue;
			}
			if (entity instanceof net.minecraft.entity.projectile.PersistentProjectileEntity proj) {
				boolean timedOut = tracked.world().getTime() - tracked.spawnTick() >= timeoutTicks;
				boolean inGround = ((vao.morerpgitem.mixin.PersistentProjectileEntityAccessor) proj).morerpgitem$isInGround();
				if (shooter == null || !shooter.isAlive() || timedOut) {
					ECLIPING_TRACKED_ARROWS.remove(arrowId);
					proj.discard();
				} else if (inGround) {
					ECLIPING_TRACKED_ARROWS.remove(arrowId);
				}
			}
		}

		for (var entry : List.copyOf(TERMINUS_TRACKED_ARROWS.entrySet())) {
			UUID arrowId = entry.getKey();
			TrackedBowArrow tracked = entry.getValue();
			var shooter = server.getPlayerManager().getPlayer(tracked.shooterUuid());
			Entity entity = tracked.world().getEntity(arrowId);
			if (entity == null || !entity.isAlive() || entity.isRemoved()) {
				TERMINUS_TRACKED_ARROWS.remove(arrowId);
				resetTerminusStacks(server, tracked.shooterUuid());
				continue;
			}
			if (entity instanceof net.minecraft.entity.projectile.PersistentProjectileEntity proj) {
				boolean timedOut = tracked.world().getTime() - tracked.spawnTick() >= timeoutTicks;
				boolean inGround = ((vao.morerpgitem.mixin.PersistentProjectileEntityAccessor) proj).morerpgitem$isInGround();
				if (shooter == null || !shooter.isAlive() || timedOut) {
					TERMINUS_TRACKED_ARROWS.remove(arrowId);
					proj.discard();
					resetTerminusStacks(server, tracked.shooterUuid());
				} else if (inGround) {
					TERMINUS_TRACKED_ARROWS.remove(arrowId);
					resetTerminusStacks(server, tracked.shooterUuid());
				}
			}
		}
	}

	/**
	 * Records a vanilla melee critical hit right before {@code target.damage(...)} executes during {@code PlayerEntity.attack}.
	 */
	public static void recordVanillaMeleeCrit(PlayerEntity player, Entity target) {
		if (player.getWorld().isClient() || target == null) {
			return;
		}
		PENDING_VANILLA_MELEE_CRITS.put(
				player.getUuid(),
				new VanillaCritContext(target.getUuid(), player.getWorld().getTime())
		);
	}

	/**
	 * Checks and consumes a pending vanilla melee critical hit recorded on the same server tick for {@code target}.
	 */
	public static boolean consumeVanillaMeleeCrit(LivingEntity attacker, LivingEntity target) {
		var ctx = PENDING_VANILLA_MELEE_CRITS.remove(attacker.getUuid());
		if (ctx == null) {
			return false;
		}
		return ctx.worldTime() == attacker.getWorld().getTime() && ctx.targetUuid().equals(target.getUuid());
	}

	/**
	 * Checks whether {@code entity} holds the given weapon item in either main hand or offhand.
	 */
	public static boolean isHoldingWeapon(LivingEntity entity, @Nullable net.minecraft.item.Item weaponItem) {
		if (weaponItem == null) {
			return false;
		}
		return entity.getMainHandStack().isOf(weaponItem) || entity.getOffHandStack().isOf(weaponItem);
	}

	/**
	 * Grants Clave Santi's {@link #CLAVE_SANTI_SWIFT} (+20% Movement Speed for 2s) when landing a critical hit.
	 */
	public static void tryTriggerClaveSantiSwift(LivingEntity attacker) {
		if (CLAVE_SANTI_SWIFT.entry == null || attacker.getWorld().isClient() || !attacker.isAlive()) {
			return;
		}
		var claveSantiItem = vao.morerpgitem.item.ModEquipment.CLAVE_SANTI.item();
		if (claveSantiItem == null || !attacker.getMainHandStack().isOf(claveSantiItem)) {
			return;
		}
		float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.clave_santi_swift_duration_seconds);
		applyBeneficialEffect(CLAVE_SANTI_SWIFT, attacker, attacker, durationSeconds);
	}

	/**
	 * Inflicts Curse of Death's {@link #INCINERATE} (Tróc Nã) for 5s with no cooldown when skill/spell damage lands.
	 */
	public static void tryApplyCurseOfDeathIncinerate(LivingEntity attacker, LivingEntity target) {
		if (INCINERATE.entry == null
				|| attacker.getWorld().isClient()
				|| !attacker.isAlive()
				|| !target.isAlive()
				|| attacker == target
				|| !isHarmfulEffectAllowed(attacker, target)) {
			return;
		}
		var curseItem = vao.morerpgitem.item.ModEquipment.CURSE_OF_DEATH.item();
		if (!isHoldingWeapon(attacker, curseItem)) {
			return;
		}
		float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.curse_of_death_soul_prison_duration_seconds);
		applyHarmfulEffect(INCINERATE, target, attacker, durationSeconds);
	}

	/**
	 * Returns the damage multiplier (e.g. {@code 1.20F} for +20% Critical Damage) when landing a critical normal attack
	 * with Curse of Death against a target afflicted with {@link #INCINERATE}, respecting an 8s internal cooldown.
	 */
	public static float getCurseOfDeathCritMultiplier(LivingEntity attacker, LivingEntity target) {
		if (INCINERATE.entry == null
				|| attacker.getWorld().isClient()
				|| !attacker.isAlive()
				|| !target.isAlive()
				|| !target.hasStatusEffect(INCINERATE.entry)) {
			return 1.0F;
		}
		var curseItem = vao.morerpgitem.item.ModEquipment.CURSE_OF_DEATH.item();
		if (!isHoldingWeapon(attacker, curseItem)) {
			return 1.0F;
		}
		long now = attacker.getWorld().getTime();
		long readyAt = CURSE_OF_DEATH_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
		if (now < readyAt) {
			return 1.0F;
		}
		float bonusCritDamage = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.curse_of_death_bonus_crit_damage);
		if (bonusCritDamage <= 0.0F) {
			return 1.0F;
		}
		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.curse_of_death_cooldown_seconds);
		if (cooldownSeconds > 0.0) {
			CURSE_OF_DEATH_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}
		return 1.0F + bonusCritDamage;
	}

	/**
	 * Returns Frost Hammer's bonus normal-attack damage (+20% of attacker's Attack Damage) when off 6.5s cooldown.
	 */
	public static float getFrostHammerBonusDamage(LivingEntity attacker, LivingEntity target) {
		if (attacker.getWorld().isClient() || !attacker.isAlive() || !target.isAlive()) {
			return 0.0F;
		}
		var frostHammerItem = vao.morerpgitem.item.ModEquipment.FROST_HAMMER.item();
		if (frostHammerItem == null || !attacker.getMainHandStack().isOf(frostHammerItem)) {
			return 0.0F;
		}
		long now = attacker.getWorld().getTime();
		long readyAt = FROST_HAMMER_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
		if (now < readyAt) {
			return 0.0F;
		}
		double ratio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.frost_hammer_bonus_attack_damage_ratio);
		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.frost_hammer_bonus_damage_cooldown_seconds);
		float bonusDamage = (float) Math.max(0.0, attacker.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * ratio);
		if (bonusDamage <= 0.0F) {
			return 0.0F;
		}
		if (cooldownSeconds > 0.0) {
			FROST_HAMMER_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}
		return bonusDamage;
	}

	/**
	 * Applies Frost Hammer's on-hit effects (-20% target speed for 2s and +10% attacker speed for 2s).
	 */
	public static void tryApplyFrostHammerOnHit(LivingEntity attacker, LivingEntity target) {
		if (attacker.getWorld().isClient() || !attacker.isAlive() || !target.isAlive()) {
			return;
		}
		var frostHammerItem = vao.morerpgitem.item.ModEquipment.FROST_HAMMER.item();
		if (frostHammerItem == null || !attacker.getMainHandStack().isOf(frostHammerItem)) {
			return;
		}
		float slowSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.frost_hammer_slow_duration_seconds);
		float speedSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.frost_hammer_speed_duration_seconds);
		applyHarmfulEffect(FROST_HAMMER_CHILL, target, attacker, slowSeconds);
		applyBeneficialEffect(FROST_HAMMER_STRIDE, attacker, attacker, speedSeconds);
	}

	/**
	 * Grants {@link #HULLBREAKER_AURA} (+2 Armor, +2 Armor Toughness) to nearby allies within 5x5 blocks (excluding the wielder).
	 */
	public static void updateHullbreakerAura(LivingEntity wearer) {
		if (HULLBREAKER_AURA.entry == null || wearer.getWorld().isClient() || !wearer.isAlive()) {
			return;
		}
		double radiusXZ = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.hullbreaker_aura_horizontal_radius);
		double radiusY = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.hullbreaker_aura_vertical_radius);
		double durationSeconds = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.hullbreaker_aura_duration_seconds);
		int durationTicks = Math.max(20, (int) Math.round(durationSeconds * 20.0));
		for (LivingEntity ally : ModSpells.collectHelpfulTargets(wearer.getWorld(), wearer, radiusXZ, radiusY)) {
			if (ally != wearer) {
				ally.addStatusEffect(new StatusEffectInstance(HULLBREAKER_AURA.entry, durationTicks, 0, true, false, true), wearer);
			}
		}
	}

	/**
	 * Returns true while HullBreaker's secondary 3x3 shockwave damage is executing so it doesn't recursively count as a melee hit.
	 */
	public static boolean isHullbreakerSlamInProgress(LivingEntity attacker) {
		return HULLBREAKER_SLAM_IN_PROGRESS.contains(attacker.getUuid());
	}

	/**
	 * Advances HullBreaker's hit counter on direct attacks; on every 5th hit, returns the +20% Max HP bonus damage for
	 * the primary target, launches enemies within a 3x3 area around the target ~4 blocks upward, and damages secondary enemies.
	 */
	public static float processHullbreakerDirectHit(LivingEntity attacker, LivingEntity primaryTarget) {
		if (attacker.getWorld().isClient()
				|| !attacker.isAlive()
				|| !primaryTarget.isAlive()
				|| HULLBREAKER_SLAM_IN_PROGRESS.contains(attacker.getUuid())) {
			return 0.0F;
		}
		var hullbreakerItem = vao.morerpgitem.item.ModEquipment.HULLBREAKER.item();
		if (hullbreakerItem == null || !attacker.getMainHandStack().isOf(hullbreakerItem)) {
			return 0.0F;
		}
		int interval = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.hullbreaker_slam_hit_interval);
		int nextCount = HULLBREAKER_HIT_COUNTS.getOrDefault(attacker.getUuid(), 0) + 1;
		if (nextCount < interval) {
			HULLBREAKER_HIT_COUNTS.put(attacker.getUuid(), nextCount);
			return 0.0F;
		}
		HULLBREAKER_HIT_COUNTS.put(attacker.getUuid(), 0);

		double radiusXZ = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.hullbreaker_slam_horizontal_radius);
		double radiusY = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.hullbreaker_slam_vertical_radius);
		double launchVelocity = Math.max(0.1, MoreRpgItem.TWEAKS_CONFIG.value.hullbreaker_slam_launch_velocity);
		double maxHpRatio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.hullbreaker_slam_max_health_damage_ratio);
		float bonusDamage = (float) Math.max(0.0, attacker.getMaxHealth() * maxHpRatio);

		var world = attacker.getWorld();
		var slamBox = net.minecraft.util.math.Box.of(primaryTarget.getPos(), radiusXZ * 2.0, radiusY * 2.0, radiusXZ * 2.0)
				.offset(0.0, primaryTarget.getHeight() * 0.5, 0.0);
		java.util.Set<LivingEntity> areaTargets = new java.util.LinkedHashSet<>();
		areaTargets.add(primaryTarget);
		for (Entity raw : world.getOtherEntities(attacker, slamBox, entity -> !entity.isSpectator())) {
			Entity resolved = net.spell_engine.compat.MultipartEntityCompat.coalesce(raw);
			if (resolved instanceof LivingEntity living
					&& living.isAlive()
					&& EntityRelations.actionAllowed(SpellTarget.FocusMode.AREA, SpellTarget.Intent.HARMFUL, attacker, living)) {
				areaTargets.add(living);
			}
		}

		HULLBREAKER_SLAM_IN_PROGRESS.add(attacker.getUuid());
		try {
			var damageSource = attacker instanceof PlayerEntity player
					? world.getDamageSources().playerAttack(player)
					: world.getDamageSources().mobAttack(attacker);
			for (LivingEntity victim : areaTargets) {
				var vel = victim.getVelocity();
				victim.setVelocity(vel.x, Math.max(vel.y, launchVelocity), vel.z);
				victim.fallDistance = 0.0F;
				victim.velocityModified = true;
				if (victim instanceof net.minecraft.server.network.ServerPlayerEntity serverVictim) {
					serverVictim.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket(serverVictim));
				}
				if (victim != primaryTarget && bonusDamage > 0.0F) {
					victim.damage(damageSource, bonusDamage);
				}
			}
		} finally {
			HULLBREAKER_SLAM_IN_PROGRESS.remove(attacker.getUuid());
		}

		return bonusDamage;
	}

	/**
	 * Advances Eclipse's normal-attack counter when off 20s cooldown; on every 3rd normal hit, returns +20% Attack Damage
	 * and grants golden Absorption hearts equal to 10% of the attacker's Attack Damage for 5s.
	 */
	public static float processEclipseNormalHit(LivingEntity attacker, LivingEntity target) {
		if (attacker.getWorld().isClient() || !attacker.isAlive() || !target.isAlive()) {
			return 0.0F;
		}
		var eclipseItem = vao.morerpgitem.item.ModEquipment.ECLIPSE.item();
		if (eclipseItem == null || !attacker.getMainHandStack().isOf(eclipseItem)) {
			return 0.0F;
		}
		long now = attacker.getWorld().getTime();
		long readyAt = ECLIPSE_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
		if (now < readyAt) {
			return 0.0F;
		}
		int interval = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.eclipse_hit_interval);
		int nextCount = ECLIPSE_HIT_COUNTS.getOrDefault(attacker.getUuid(), 0) + 1;
		if (nextCount < interval) {
			ECLIPSE_HIT_COUNTS.put(attacker.getUuid(), nextCount);
			return 0.0F;
		}
		ECLIPSE_HIT_COUNTS.put(attacker.getUuid(), 0);

		double attackDamage = Math.max(0.0, attacker.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE));
		double bonusDamageRatio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.eclipse_bonus_attack_damage_ratio);
		double shieldRatio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.eclipse_absorption_attack_damage_ratio);
		double durationSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.eclipse_absorption_duration_seconds);
		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.eclipse_cooldown_seconds);

		float bonusDamage = (float) (attackDamage * bonusDamageRatio);
		float shieldAmount = (float) (attackDamage * shieldRatio);

		clearEclipseShield(attacker);
		if (shieldAmount > 0.0F && durationSeconds > 0.0) {
			setTemporaryAttributeModifier(
					attacker,
					EntityAttributes.GENERIC_MAX_ABSORPTION,
					ECLIPSE_MAX_ABSORPTION_MODIFIER_ID,
					shieldAmount,
					EntityAttributeModifier.Operation.ADD_VALUE,
					true
			);
			attacker.setAbsorptionAmount(Math.min(attacker.getMaxAbsorption(), attacker.getAbsorptionAmount() + shieldAmount));
			int durationTicks = Math.max(1, (int) Math.round(durationSeconds * 20.0));
			if (ECLIPSE_RISING_MOON.entry != null) {
				attacker.addStatusEffect(new StatusEffectInstance(ECLIPSE_RISING_MOON.entry, durationTicks, 0, false, false, true), attacker);
			}
			ECLIPSE_ACTIVE_SHIELDS.put(attacker.getUuid(), new ActiveEclipseShield(now + durationTicks, shieldAmount));
		}
		if (cooldownSeconds > 0.0) {
			ECLIPSE_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}
		return bonusDamage;
	}

	private static void clearEclipseShield(LivingEntity entity) {
		ActiveEclipseShield previous = ECLIPSE_ACTIVE_SHIELDS.remove(entity.getUuid());
		if (previous != null) {
			entity.setAbsorptionAmount(Math.max(0.0F, entity.getAbsorptionAmount() - previous.bonusAbsorption()));
		}
		setTemporaryAttributeModifier(
				entity,
				EntityAttributes.GENERIC_MAX_ABSORPTION,
				ECLIPSE_MAX_ABSORPTION_MODIFIER_ID,
				0.0,
				EntityAttributeModifier.Operation.ADD_VALUE,
				false
		);
		entity.setAbsorptionAmount(Math.min(entity.getAbsorptionAmount(), entity.getMaxAbsorption()));
	}

	/**
	 * Returns true if {@code entity} is currently wielding Phantom Dancer and should pass through other entities.
	 */
	public static boolean hasPhantomDancerPhasing(LivingEntity entity) {
		if (!entity.isAlive() || entity.isSpectator()) {
			return false;
		}
		var daggerItem = vao.morerpgitem.item.ModEquipment.PHANTOM_DANCER.item();
		return isHoldingWeapon(entity, daggerItem);
	}

	/**
	 * Updates Phantom Dancer's dynamic Critical Chance and Evasion Chance modifiers equal to 4% per Attack Speed.
	 */
	public static void updatePhantomDancerModifiers(LivingEntity entity, boolean held) {
		if (entity.getWorld().isClient()) {
			return;
		}
		boolean active = held && entity.isAlive();
		double bonus = active
				? Math.round(
						Math.max(0.0, entity.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED))
								* Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.phantom_dancer_speed_to_crit_evasion_multiplier)
								* 10000.0
				) / 10000.0
				: 0.0;
		if (SpellEngineAttributes.EVASION_CHANCE.entry != null) {
			setTemporaryAttributeModifier(
					entity,
					SpellEngineAttributes.EVASION_CHANCE.entry,
					PHANTOM_DANCER_EVASION_MODIFIER_ID,
					bonus,
					EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE,
					active && bonus > 0.0
			);
		}
		Registries.ATTRIBUTE.getEntry(Identifier.of(CRITICAL_STRIKE_CHANCE_ATTR)).ifPresent(attrEntry ->
				setTemporaryAttributeModifier(
						entity,
						attrEntry,
						PHANTOM_DANCER_CRIT_MODIFIER_ID,
						bonus,
						EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE,
						active && bonus > 0.0
				)
		);
	}

	/**
	 * Attempts to trigger Sundered Sky's guaranteed Critical Strike and 20% missing-health heal (4s cooldown).
	 * Returns {@code 1.5F} when forcing a critical hit on an un-critted strike, or {@code 1.0F} otherwise.
	 */
	public static float tryTriggerSunderedSky(
			LivingEntity attacker,
			LivingEntity target,
			net.minecraft.entity.damage.DamageSource source,
			boolean alreadyCrit
	) {
		if (attacker.getWorld().isClient() || !attacker.isAlive() || !target.isAlive()) {
			return 1.0F;
		}
		var sunderedItem = vao.morerpgitem.item.ModEquipment.SUNDERED_SKY.item();
		if (sunderedItem == null || !attacker.getMainHandStack().isOf(sunderedItem)) {
			return 1.0F;
		}
		long now = attacker.getWorld().getTime();
		long readyAt = SUNDERED_SKY_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
		if (now < readyAt) {
			return 1.0F;
		}

		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.sundered_sky_cooldown_seconds);
		double healRatio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.sundered_sky_missing_health_heal_ratio);
		if (cooldownSeconds > 0.0) {
			SUNDERED_SKY_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}

		float missingHealth = Math.max(0.0F, attacker.getMaxHealth() - attacker.getHealth());
		if (missingHealth > 0.0F && healRatio > 0.0) {
			attacker.heal((float) (missingHealth * healRatio));
		}

		if (attacker.getWorld() instanceof ServerWorld serverWorld) {
			serverWorld.spawnParticles(
					ParticleTypes.CRIT,
					target.getX(),
					target.getBodyY(0.6),
					target.getZ(),
					14,
					0.35,
					0.35,
					0.35,
					0.12
			);
			serverWorld.playSound(
					null,
					target.getX(),
					target.getY(),
					target.getZ(),
					SoundEvents.ENTITY_PLAYER_ATTACK_CRIT,
					SoundCategory.PLAYERS,
					1.0F,
					1.0F
			);
		}
		if (!alreadyCrit) {
			net.spell_engine.compat.CriticalStrikeCompat.setCriticalStrike.accept(source, 1.5F);
			return 1.5F;
		}
		return 1.0F;
	}

	/**
	 * Returns true when the entity is in darkness (night / dimensionless skylight) or sheltered from the open sky.
	 */
	public static boolean isUmbraActive(LivingEntity entity) {
		var world = entity.getWorld();
		var eyePos = net.minecraft.util.math.BlockPos.ofFloored(entity.getX(), entity.getEyeY(), entity.getZ());
		return !world.getDimension().hasSkyLight() || world.isNight() || !world.isSkyVisible(eyePos);
	}

	/**
	 * Updates Umbral Glaive's +10% Attack Damage bonus when wielded in darkness or under shelter.
	 */
	public static void updateUmbralGlaiveModifiers(LivingEntity entity, boolean held) {
		if (entity.getWorld().isClient()) {
			return;
		}
		boolean active = held && entity.isAlive() && isUmbraActive(entity);
		double bonus = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.umbral_glaive_darkness_attack_damage_bonus);
		setTemporaryAttributeModifier(
				entity,
				EntityAttributes.GENERIC_ATTACK_DAMAGE,
				UMBRAL_GLAIVE_AD_MODIFIER_ID,
				bonus,
				EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE,
				active && bonus > 0.0
		);
	}

	/**
	 * Returns the damage multiplier against Undead mobs while wielding Umbral Glaive in darkness or under shelter.
	 */
	public static float getUmbralGlaiveUndeadMultiplier(LivingEntity attacker, LivingEntity target) {
		var glaiveItem = vao.morerpgitem.item.ModEquipment.UMBRAL_GLAIVE.item();
		if (glaiveItem == null
				|| !attacker.getMainHandStack().isOf(glaiveItem)
				|| !target.getType().isIn(EntityTypeTags.UNDEAD)
				|| !isUmbraActive(attacker)) {
			return 1.0F;
		}
		float bonus = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.umbral_glaive_undead_damage_bonus);
		return 1.0F + bonus;
	}

	/**
	 * Returns true while a secondary 1-block or 2-block weapon AoE splash is executing to prevent recursive triggers.
	 */
	public static boolean isWeaponSplashInProgress(LivingEntity attacker) {
		return WEAPON_SPLASH_IN_PROGRESS.contains(attacker.getUuid());
	}

	/**
	 * Executes enemies at or below 10% Max Health (capped at 200 max execute damage) when struck by Death Sickle's Swipe skill.
	 */
	public static float tryApplyDeathSickleExecute(LivingEntity attacker, LivingEntity target, float incomingDamage) {
		if (attacker.getWorld().isClient() || !attacker.isAlive() || !target.isAlive() || target.isInvulnerable()) {
			return incomingDamage;
		}
		var deathSickleItem = vao.morerpgitem.item.ModEquipment.DEATH_SICKLE.item();
		if (deathSickleItem == null || !attacker.getMainHandStack().isOf(deathSickleItem)) {
			return incomingDamage;
		}
		float maxHealth = target.getMaxHealth();
		if (maxHealth <= 0.0F) {
			return incomingDamage;
		}
		double thresholdRatio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.death_sickle_execute_max_health_ratio);
		float maxExecuteDamage = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.death_sickle_execute_max_damage);
		float threshold = (float) (maxHealth * thresholdRatio);
		float remainingAfterHit = Math.max(0.0F, target.getHealth() - incomingDamage);
		if (target.getHealth() <= threshold || remainingAfterHit <= threshold) {
			if (attacker.getWorld() instanceof ServerWorld serverWorld) {
				serverWorld.spawnParticles(
						ParticleTypes.SWEEP_ATTACK,
						target.getX(),
						target.getBodyY(0.5),
						target.getZ(),
						3, 0.2, 0.2, 0.2, 0.0
				);
				serverWorld.playSound(null, target.getX(), target.getY(), target.getZ(),
						SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 0.9F, 0.85F);
			}
			float executeDamage = target.getHealth() + target.getAbsorptionAmount() + 10.0F;
			if (maxExecuteDamage > 0.0F) {
				executeDamage = Math.min(maxExecuteDamage, executeDamage);
			}
			return Math.max(incomingDamage, executeDamage);
		}
		return incomingDamage;
	}

	/**
	 * Immediately reduces all active Spell Engine spell/skill cooldowns by 10% when killing a mob with Essence Reaver.
	 */
	public static void onMobKilledWithEssenceReaver(LivingEntity killer, LivingEntity killed) {
		if (killer.getWorld().isClient() || !killer.isAlive() || !(killed instanceof MobEntity)) {
			return;
		}
		var essenceReaverItem = vao.morerpgitem.item.ModEquipment.ESSENCE_REAVER.item();
		if (!isHoldingWeapon(killer, essenceReaverItem) || !(killer instanceof SpellCaster.Player spellCaster)) {
			return;
		}
		double ratio = Math.max(0.0, Math.min(1.0, MoreRpgItem.TWEAKS_CONFIG.value.essence_reaver_cooldown_reduction_ratio));
		if (ratio <= 0.0) {
			return;
		}
		SpellCooldownManager cooldownManager = spellCaster.getCooldownManager();
		var accessor = (SpellCooldownManagerAccessor) cooldownManager;
		int currentTick = accessor.morerpgitem$getTick();
		boolean changed = false;
		for (Map.Entry<Identifier, SpellCooldownManager.Entry> entry : accessor.morerpgitem$getEntries().entrySet()) {
			SpellCooldownManager.Entry current = entry.getValue();
			if (current != null && current.endTick() > currentTick) {
				int remaining = current.endTick() - currentTick;
				int reduction = Math.max(1, (int) Math.round(remaining * ratio));
				int newEndTick = currentTick + Math.max(0, remaining - reduction);
				entry.setValue(new SpellCooldownManager.Entry(current.startTick(), newEndTick));
				changed = true;
			}
		}
		if (changed) {
			cooldownManager.pushSync();
		}
	}

	/**
	 * Stuns an already-Incinerated target for 1s and grants +1 Attack Range for 4s (8s CD), then applies Incinerate for 4s.
	 */
	public static void handleNightHarvesterHit(LivingEntity attacker, LivingEntity target) {
		if (attacker.getWorld().isClient()
				|| !attacker.isAlive()
				|| !target.isAlive()
				|| WEAPON_SPLASH_IN_PROGRESS.contains(attacker.getUuid())) {
			return;
		}
		var nightHarvesterItem = vao.morerpgitem.item.ModEquipment.NIGHT_HARVESTER.item();
		if (nightHarvesterItem == null || !attacker.getMainHandStack().isOf(nightHarvesterItem)) {
			return;
		}
		boolean alreadyMarked = INCINERATE.entry != null && target.hasStatusEffect(INCINERATE.entry);
		if (alreadyMarked) {
			long now = attacker.getWorld().getTime();
			long readyAt = NIGHT_HARVESTER_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
			if (now >= readyAt) {
				float stunSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.night_harvester_stun_duration_seconds);
				float reachSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.night_harvester_reach_duration_seconds);
				double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.night_harvester_cooldown_seconds);
				applyStun(target, attacker, stunSeconds, 0);
				applyBeneficialEffect(NIGHT_HARVESTER_REACH, attacker, attacker, reachSeconds);
				if (cooldownSeconds > 0.0) {
					NIGHT_HARVESTER_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
				}
			}
		}
		float incinerateSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.night_harvester_incinerate_duration_seconds);
		applyHarmfulEffect(INCINERATE, target, attacker, incinerateSeconds);
	}

	/**
	 * Shared helper that deals bonus splash damage to enemies within {@code radius} blocks of {@code primaryTarget}
	 * (and returns the bonus damage to add to the primary target) on an internal cooldown.
	 */
	private static float triggerTargetSplash1Block(
			LivingEntity attacker,
			LivingEntity primaryTarget,
			double radius,
			float splashDamage,
			Map<UUID, Long> cooldownMap,
			double cooldownSeconds) {
		if (attacker.getWorld().isClient()
				|| !attacker.isAlive()
				|| !primaryTarget.isAlive()
				|| splashDamage <= 0.0F
				|| WEAPON_SPLASH_IN_PROGRESS.contains(attacker.getUuid())) {
			return 0.0F;
		}
		long now = attacker.getWorld().getTime();
		long readyAt = cooldownMap.getOrDefault(attacker.getUuid(), 0L);
		if (now < readyAt) {
			return 0.0F;
		}
		if (cooldownSeconds > 0.0) {
			cooldownMap.put(attacker.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}

		var world = attacker.getWorld();
		var box = primaryTarget.getBoundingBox().expand(radius);
		java.util.Set<LivingEntity> secondaryTargets = new java.util.LinkedHashSet<>();
		for (Entity raw : world.getOtherEntities(attacker, box, entity -> !entity.isSpectator())) {
			Entity resolved = net.spell_engine.compat.MultipartEntityCompat.coalesce(raw);
			if (resolved instanceof LivingEntity living
					&& living != primaryTarget
					&& living.isAlive()
					&& EntityRelations.actionAllowed(SpellTarget.FocusMode.AREA, SpellTarget.Intent.HARMFUL, attacker, living)) {
				secondaryTargets.add(living);
			}
		}

		if (!secondaryTargets.isEmpty()) {
			WEAPON_SPLASH_IN_PROGRESS.add(attacker.getUuid());
			try {
				DamageSource damageSource = attacker instanceof PlayerEntity player
						? world.getDamageSources().playerAttack(player)
						: world.getDamageSources().mobAttack(attacker);
				for (LivingEntity victim : secondaryTargets) {
					victim.damage(damageSource, splashDamage);
				}
			} finally {
				WEAPON_SPLASH_IN_PROGRESS.remove(attacker.getUuid());
			}
		}

		if (world instanceof ServerWorld serverWorld) {
			serverWorld.spawnParticles(
					ParticleTypes.SWEEP_ATTACK,
					primaryTarget.getX(),
					primaryTarget.getBodyY(0.5),
					primaryTarget.getZ(),
					1, 0.1, 0.1, 0.1, 0.0
			);
		}
		return splashDamage;
	}

	/**
	 * Deals Tiamat / Ravenous Hydra's 30% Attack Damage cleave to all enemies within 1 block of the target (including primary target), 2s CD.
	 */
	public static float processTiamatOrHydraSplash(LivingEntity attacker, LivingEntity primaryTarget) {
		var tiamatItem = vao.morerpgitem.item.ModEquipment.TIAMAT.item();
		var hydraItem = vao.morerpgitem.item.ModEquipment.RAVENOUS_HYDRA.item();
		var mainHand = attacker.getMainHandStack();
		boolean holdingCleave = (tiamatItem != null && mainHand.isOf(tiamatItem))
				|| (hydraItem != null && mainHand.isOf(hydraItem));
		if (!holdingCleave) {
			return 0.0F;
		}
		double radius = Math.max(0.25, MoreRpgItem.TWEAKS_CONFIG.value.cleave_splash_radius_blocks);
		double ratio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.cleave_splash_attack_damage_ratio);
		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.cleave_splash_cooldown_seconds);
		float splashDamage = (float) Math.max(0.0, attacker.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * ratio);
		return triggerTargetSplash1Block(attacker, primaryTarget, radius, splashDamage, CLEAVE_SPLASH_COOLDOWN_UNTIL, cooldownSeconds);
	}

	/**
	 * Deals Gore Drinker's 30% Armor splash to all enemies within 1 block of the target (including primary target), 2s CD.
	 */
	public static float processGoreDrinkerSplash(LivingEntity attacker, LivingEntity primaryTarget) {
		var goreDrinkerItem = vao.morerpgitem.item.ModEquipment.GORE_DRINKER.item();
		if (goreDrinkerItem == null || !attacker.getMainHandStack().isOf(goreDrinkerItem)) {
			return 0.0F;
		}
		double radius = Math.max(0.25, MoreRpgItem.TWEAKS_CONFIG.value.gore_drinker_radius_blocks);
		double ratio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.gore_drinker_armor_damage_ratio);
		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.gore_drinker_cooldown_seconds);
		float splashDamage = (float) Math.max(0.0, attacker.getAttributeValue(EntityAttributes.GENERIC_ARMOR) * ratio);
		return triggerTargetSplash1Block(attacker, primaryTarget, radius, splashDamage, GORE_DRINKER_COOLDOWN_UNTIL, cooldownSeconds);
	}

	/**
	 * Gallant Rapier: each normal attack has a 10% chance to heal 10% Max Health (3s CD after proc).
	 */
	public static void tryTriggerGallantRapierHeal(LivingEntity attacker) {
		if (attacker.getWorld().isClient() || !attacker.isAlive()) {
			return;
		}
		var gallantRapierItem = vao.morerpgitem.item.ModEquipment.GALLANT_RAPIER.item();
		if (gallantRapierItem == null || !attacker.getMainHandStack().isOf(gallantRapierItem)) {
			return;
		}
		long now = attacker.getWorld().getTime();
		long readyAt = GALLANT_RAPIER_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
		if (now < readyAt) {
			return;
		}
		double chance = Math.max(0.0, Math.min(1.0, MoreRpgItem.TWEAKS_CONFIG.value.gallant_rapier_heal_chance));
		if (chance <= 0.0 || attacker.getRandom().nextDouble() >= chance) {
			return;
		}
		double healRatio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.gallant_rapier_heal_max_health_ratio);
		float healAmount = (float) Math.max(0.0, attacker.getMaxHealth() * healRatio);
		if (healAmount > 0.0F) {
			attacker.heal(healAmount);
			if (attacker.getWorld() instanceof ServerWorld serverWorld) {
				serverWorld.spawnParticles(ParticleTypes.HEART, attacker.getX(), attacker.getBodyY(0.8), attacker.getZ(), 4, 0.3, 0.3, 0.3, 0.0);
			}
		}
		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.gallant_rapier_cooldown_seconds);
		if (cooldownSeconds > 0.0) {
			GALLANT_RAPIER_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}
	}

	/**
	 * Disciplined Rapier: every 4th normal attack off cooldown deals 3% of the target's Max Health as bonus damage (15s CD).
	 */
	public static float getDisciplinedRapierBonusDamage(LivingEntity attacker, LivingEntity target) {
		if (attacker.getWorld().isClient() || !attacker.isAlive() || !target.isAlive()) {
			return 0.0F;
		}
		var rapierItem = vao.morerpgitem.item.ModEquipment.DISCIPLINED_RAPIER.item();
		if (rapierItem == null || !attacker.getMainHandStack().isOf(rapierItem)) {
			return 0.0F;
		}
		long now = attacker.getWorld().getTime();
		long readyAt = DISCIPLINED_RAPIER_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
		if (now < readyAt) {
			return 0.0F;
		}
		int interval = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.disciplined_rapier_hit_interval);
		int nextCount = DISCIPLINED_RAPIER_HIT_COUNTS.getOrDefault(attacker.getUuid(), 0) + 1;
		if (nextCount < interval) {
			DISCIPLINED_RAPIER_HIT_COUNTS.put(attacker.getUuid(), nextCount);
			return 0.0F;
		}
		DISCIPLINED_RAPIER_HIT_COUNTS.put(attacker.getUuid(), 0);
		double ratio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.disciplined_rapier_target_max_health_ratio);
		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.disciplined_rapier_cooldown_seconds);
		if (cooldownSeconds > 0.0) {
			DISCIPLINED_RAPIER_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}
		return (float) Math.max(0.0, target.getMaxHealth() * ratio);
	}

	/**
	 * Stripe Breaker: after blocking an attack with a shield, grants +50% Movement Speed for 3s and deals 10% Attack Damage
	 * to hostile entities within 2 blocks around the wielder (10s CD).
	 */
	public static void onPlayerShieldBlock(PlayerEntity player, DamageSource source) {
		if (player.getWorld().isClient() || !player.isAlive()) {
			return;
		}
		var stripeBreakerItem = vao.morerpgitem.item.ModEquipment.STRIPE_BREAKER.item();
		if (!isHoldingWeapon(player, stripeBreakerItem)) {
			return;
		}
		long now = player.getWorld().getTime();
		long readyAt = STRIPE_BREAKER_COOLDOWN_UNTIL.getOrDefault(player.getUuid(), 0L);
		if (now < readyAt) {
			return;
		}
		double cooldownSeconds = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.stripe_breaker_cooldown_seconds);
		if (cooldownSeconds > 0.0) {
			STRIPE_BREAKER_COOLDOWN_UNTIL.put(player.getUuid(), now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}

		float speedSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.stripe_breaker_speed_duration_seconds);
		applyBeneficialEffect(STRIPE_BREAKER_RUSH, player, player, speedSeconds);

		double radius = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.stripe_breaker_radius_blocks);
		double dmgRatio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.stripe_breaker_attack_damage_ratio);
		float shockwaveDamage = (float) Math.max(0.0, player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * dmgRatio);

		var world = player.getWorld();
		var box = player.getBoundingBox().expand(radius);
		java.util.Set<LivingEntity> areaTargets = new java.util.LinkedHashSet<>();
		for (Entity raw : world.getOtherEntities(player, box, entity -> !entity.isSpectator())) {
			Entity resolved = net.spell_engine.compat.MultipartEntityCompat.coalesce(raw);
			if (resolved instanceof LivingEntity living
					&& living.isAlive()
					&& EntityRelations.actionAllowed(SpellTarget.FocusMode.AREA, SpellTarget.Intent.HARMFUL, player, living)) {
				areaTargets.add(living);
			}
		}

		if (shockwaveDamage > 0.0F && !areaTargets.isEmpty() && !WEAPON_SPLASH_IN_PROGRESS.contains(player.getUuid())) {
			WEAPON_SPLASH_IN_PROGRESS.add(player.getUuid());
			try {
				DamageSource pulseSource = world.getDamageSources().playerAttack(player);
				for (LivingEntity victim : areaTargets) {
					victim.damage(pulseSource, shockwaveDamage);
				}
			} finally {
				WEAPON_SPLASH_IN_PROGRESS.remove(player.getUuid());
			}
		}

		if (world instanceof ServerWorld serverWorld) {
			serverWorld.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getBodyY(0.4), player.getZ(), 10, radius * 0.4, 0.2, radius * 0.4, 0.05);
			serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.0F, 1.2F);
		}
	}

	/**
	 * Gnoll Cleaver: every 3rd consecutive normal attack grants +1% Rage Power (up to 5 stacks); resets stacks and counter after 3s without attacking.
	 */
	public static void updateGnollCleaverHit(LivingEntity attacker) {
		if (attacker.getWorld().isClient() || !attacker.isAlive() || GNOLL_CLEAVER_FRENZY.entry == null) {
			return;
		}
		var gnollItem = vao.morerpgitem.item.ModEquipment.GNOLL_CLEAVER.item();
		if (gnollItem == null || !attacker.getMainHandStack().isOf(gnollItem)) {
			return;
		}
		long now = attacker.getWorld().getTime();
		double inactivitySeconds = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.gnoll_cleaver_inactivity_seconds);
		long inactivityTicks = Math.max(1L, Math.round(inactivitySeconds * 20.0));
		long lastHit = GNOLL_CLEAVER_LAST_HIT_TICK.getOrDefault(attacker.getUuid(), 0L);
		if (lastHit > 0L && now - lastHit > inactivityTicks) {
			GNOLL_CLEAVER_HIT_COUNTS.put(attacker.getUuid(), 0);
			attacker.removeStatusEffect(GNOLL_CLEAVER_FRENZY.entry);
		}
		GNOLL_CLEAVER_LAST_HIT_TICK.put(attacker.getUuid(), now);

		int interval = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.gnoll_cleaver_hit_interval);
		int maxStacks = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.gnoll_cleaver_max_stacks);
		int durationTicks = Math.max(1, (int) inactivityTicks);
		int nextCount = GNOLL_CLEAVER_HIT_COUNTS.getOrDefault(attacker.getUuid(), 0) + 1;

		StatusEffectInstance current = attacker.getStatusEffect(GNOLL_CLEAVER_FRENZY.entry);
		int currentAmp = current != null ? current.getAmplifier() : -1;
		int newAmp = currentAmp;
		if (nextCount >= interval) {
			GNOLL_CLEAVER_HIT_COUNTS.put(attacker.getUuid(), 0);
			newAmp = Math.min(maxStacks - 1, currentAmp + 1);
		} else {
			GNOLL_CLEAVER_HIT_COUNTS.put(attacker.getUuid(), nextCount);
		}
		if (newAmp >= 0) {
			attacker.addStatusEffect(
					new StatusEffectInstance(GNOLL_CLEAVER_FRENZY.entry, durationTicks, newAmp, false, false, true),
					attacker
			);
		}
	}

	/**
	 * Hyoga Edge: slows struck enemies by 15% for 3s and grants stacking +0.05 Attack Speed (up to 5 stacks, expires after 3s without attacking).
	 */
	public static void tryApplyHyogaEdgeHit(LivingEntity attacker, LivingEntity target) {
		if (attacker.getWorld().isClient()
				|| !attacker.isAlive()
				|| !target.isAlive()
				|| WEAPON_SPLASH_IN_PROGRESS.contains(attacker.getUuid())) {
			return;
		}
		var hyogaItem = vao.morerpgitem.item.ModEquipment.HYOGA_EDGE.item();
		if (hyogaItem == null || !attacker.getMainHandStack().isOf(hyogaItem)) {
			return;
		}
		float slowSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.hyoga_edge_slow_duration_seconds);
		applyHarmfulEffect(HYOGA_EDGE_CHILL, target, attacker, slowSeconds);

		if (HYOGA_EDGE_FRENZY.entry == null) {
			return;
		}
		double inactivitySeconds = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.hyoga_edge_inactivity_seconds);
		int maxStacks = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.hyoga_edge_max_stacks);
		int durationTicks = Math.max(1, (int) Math.round(inactivitySeconds * 20.0));
		StatusEffectInstance current = attacker.getStatusEffect(HYOGA_EDGE_FRENZY.entry);
		int nextAmp = current == null ? 0 : Math.min(maxStacks - 1, current.getAmplifier() + 1);
		attacker.addStatusEffect(
				new StatusEffectInstance(HYOGA_EDGE_FRENZY.entry, durationTicks, nextAmp, false, false, true),
				attacker
		);
	}

	/**
	 * Black Hole Gauntlet: every 2nd consecutive normal attack deals 20% of combined Arcane Power and Soul Power as bonus Arcane damage.
	 */
	public static void processBlackHoleGauntletHit(LivingEntity attacker, LivingEntity target) {
		if (attacker.getWorld().isClient()
				|| !attacker.isAlive()
				|| !target.isAlive()
				|| WEAPON_SPLASH_IN_PROGRESS.contains(attacker.getUuid())) {
			return;
		}
		var gauntletItem = vao.morerpgitem.item.ModEquipment.BLACK_HOLE_GAUNTLET.item();
		if (gauntletItem == null || !attacker.getMainHandStack().isOf(gauntletItem)) {
			return;
		}
		int interval = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.black_hole_gauntlet_hit_interval);
		int nextCount = BLACK_HOLE_GAUNTLET_HIT_COUNTS.getOrDefault(attacker.getUuid(), 0) + 1;
		if (nextCount < interval) {
			BLACK_HOLE_GAUNTLET_HIT_COUNTS.put(attacker.getUuid(), nextCount);
			return;
		}
		BLACK_HOLE_GAUNTLET_HIT_COUNTS.put(attacker.getUuid(), 0);

		double ratio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.black_hole_gauntlet_power_ratio);
		double arcanePower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.ARCANE, attacker).baseValue());
		double soulPower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.SOUL, attacker).baseValue());
		float bonusArcane = (float) ((arcanePower + soulPower) * ratio);
		if (bonusArcane <= 0.0F) {
			return;
		}

		WEAPON_SPLASH_IN_PROGRESS.add(attacker.getUuid());
		int prevTimeUntilRegen = target.timeUntilRegen;
		try {
			// Clear the melee hit's i-frames briefly so the secondary Arcane proc always lands reliably.
			target.timeUntilRegen = 0;
			DamageSource arcaneSource = SpellDamageSource.create(SpellSchools.ARCANE, attacker);
			target.damage(arcaneSource, bonusArcane);
		} finally {
			target.timeUntilRegen = Math.max(prevTimeUntilRegen, target.timeUntilRegen);
			WEAPON_SPLASH_IN_PROGRESS.remove(attacker.getUuid());
		}
		if (attacker.getWorld() instanceof ServerWorld serverWorld) {
			serverWorld.spawnParticles(ParticleTypes.WITCH, target.getX(), target.getBodyY(0.5), target.getZ(), 8, 0.3, 0.3, 0.3, 0.05);
		}
	}

	/**
	 * Devil Handshake: grants stacking +5% Attack Speed and +5% Movement Speed per normal attack (max 5 stacks; resets after 3s without normal attacking).
	 */
	public static void updateDevilHandshakeHit(LivingEntity attacker) {
		if (attacker.getWorld().isClient() || !attacker.isAlive() || DEVIL_HANDSHAKE_FRENZY.entry == null) {
			return;
		}
		var handshakeItem = vao.morerpgitem.item.ModEquipment.DEVIL_HANDSHAKE.item();
		if (handshakeItem == null || !attacker.getMainHandStack().isOf(handshakeItem)) {
			return;
		}
		double inactivitySeconds = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.devil_handshake_inactivity_seconds);
		int maxStacks = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.devil_handshake_max_stacks);
		int durationTicks = Math.max(1, (int) Math.round(inactivitySeconds * 20.0));
		StatusEffectInstance current = attacker.getStatusEffect(DEVIL_HANDSHAKE_FRENZY.entry);
		int nextAmp = current == null ? 0 : Math.min(maxStacks - 1, current.getAmplifier() + 1);
		attacker.addStatusEffect(
				new StatusEffectInstance(DEVIL_HANDSHAKE_FRENZY.entry, durationTicks, nextAmp, false, false, true),
				attacker
		);
	}

	/**
	 * Synchronizes dynamic held-weapon passives and expires timed weapon shields/counters for all online players.
	 */
	public static void tickServerWeaponPassives(MinecraftServer server) {
		tickTrackedRangedArrows(server);
		var phantomDancerItem = vao.morerpgitem.item.ModEquipment.PHANTOM_DANCER.item();
		var umbralGlaiveItem = vao.morerpgitem.item.ModEquipment.UMBRAL_GLAIVE.item();
		var blackHoleItem = vao.morerpgitem.item.ModEquipment.BLACK_HOLE_GAUNTLET.item();
		double gnollInactivitySeconds = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.gnoll_cleaver_inactivity_seconds);
		long gnollInactivityTicks = Math.max(1L, Math.round(gnollInactivitySeconds * 20.0));
		for (var player : server.getPlayerManager().getPlayerList()) {
			updatePhantomDancerModifiers(player, isHoldingWeapon(player, phantomDancerItem));
			updateUmbralGlaiveModifiers(player, isHoldingWeapon(player, umbralGlaiveItem));
			int terminusStacks = TERMINUS_STACKS.getOrDefault(player.getUuid(), 0);
			if (terminusStacks > 0) {
				long expiresAt = TERMINUS_EXPIRES_AT.getOrDefault(player.getUuid(), 0L);
				if (!player.isAlive() || player.getWorld().getTime() >= expiresAt) {
					resetTerminusStacks(server, player.getUuid());
				} else {
					updateTerminusBuffModifiers(player, terminusStacks);
				}
			}
			if (!isHoldingWeapon(player, blackHoleItem)) {
				BLACK_HOLE_GAUNTLET_HIT_COUNTS.remove(player.getUuid());
			}

			ActiveEclipseShield shield = ECLIPSE_ACTIVE_SHIELDS.get(player.getUuid());
			if (shield != null && (!player.isAlive() || player.getWorld().getTime() >= shield.expireTick())) {
				clearEclipseShield(player);
			}

			long lastGnollHit = GNOLL_CLEAVER_LAST_HIT_TICK.getOrDefault(player.getUuid(), 0L);
			if (lastGnollHit > 0L && (!player.isAlive() || player.getWorld().getTime() - lastGnollHit > gnollInactivityTicks)) {
				GNOLL_CLEAVER_HIT_COUNTS.remove(player.getUuid());
				GNOLL_CLEAVER_LAST_HIT_TICK.remove(player.getUuid());
				if (GNOLL_CLEAVER_FRENZY.entry != null) {
					player.removeStatusEffect(GNOLL_CLEAVER_FRENZY.entry);
				}
			}
		}
	}
}
