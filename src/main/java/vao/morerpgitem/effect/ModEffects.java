package vao.morerpgitem.effect;

import com.mrpg_lib.entity.attribute.MRPGCEntityAttributes;
import net.fabric_extras.ranged_weapon.api.EntityAttributes_RangedWeapon;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ShieldItem;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.util.UseAction;
import net.spell_engine.api.effect.ActionImpairing;
import net.spell_engine.api.effect.Effects;
import net.spell_engine.api.effect.EntityActionsAllowed;
import net.spell_engine.api.effect.Synchronized;
import net.spell_engine.api.entity.SpellEngineAttributes;
import net.spell_engine.api.tags.SpellEngineEntityTags;
import net.spell_engine.internals.target.EntityRelations;
import net.spell_engine.internals.target.SpellTarget;
import net.spell_engine.rpg_series.config.AttributeModifier;
import net.spell_engine.rpg_series.config.ConfigFile;
import net.spell_engine.rpg_series.config.EffectConfig;
import net.spell_power.api.SpellPowerMechanics;
import net.spell_power.api.SpellSchool;
import net.spell_power.api.SpellSchools;
import org.jetbrains.annotations.Nullable;
import vao.morerpgitem.MoreRpgItem;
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

	private static final Map<UUID, Long> GAUNBOW_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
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

		double totalSpellPower = 0.0;
		for (SpellSchool school : SpellSchools.all()) {
			if (school.archetype == SpellSchool.Archetype.MAGIC
					&& school != SpellSchools.GENERIC
					&& school.attributeEntry != null) {
				totalSpellPower += Math.max(0.0, entity.getAttributeValue(school.attributeEntry));
			}
		}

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
}
