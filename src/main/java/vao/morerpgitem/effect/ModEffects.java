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
import net.minecraft.util.math.Vec3d;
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

	/**
	 * Inferno Harp Crossbow ally buff ({@code morerpgitem:inferno_harp_tempo}).
	 * Increases Spell Haste by 10%, Spell Power by 10%, and Attack Speed based on caster's Arcane Power.
	 */
	public static final Effects.Entry INFERNO_HARP_TEMPO = add(
			new Effects.Entry(
					MoreRpgItem.id("inferno_harp_tempo"),
					"Inferno Tempo",
					"Increases Spell Haste by 10%, Spell Power by 10%, and Attack Speed.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xE066FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellPowerMechanics.HASTE.id.toString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									SpellSchools.GENERIC.id.toString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Nhịp Điệu Hỏa Ngục",
			"Tăng 10% Tốc Độ Thi Triển, 10% Sức Mạnh Phép Thuật và Tốc Độ Đánh."
	);

	/**
	 * Inferno Harp Crossbow enemy mark ({@code morerpgitem:inferno_harp_mark}).
	 * Causes the target to take 15% increased Ranged and Spell damage.
	 */
	public static final Effects.Entry INFERNO_HARP_MARK = add(
			new Effects.Entry(
					MoreRpgItem.id("inferno_harp_mark"),
					"Inferno Brand",
					"Increases Ranged and Spell damage taken by 15%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0xD93BFF)
			),
			"Dấu Ấn Hỏa Ngục",
			"Chịu thêm 15% sát thương Tầm Xa và Phép Thuật."
	);

	/**
	 * Venominaga Harp Crossbow ally buff ({@code morerpgitem:venominaga_harp_grace}).
	 * Increases incoming healing effectiveness by 15%.
	 */
	public static final Effects.Entry VENOMINAGA_HARP_GRACE = add(
			new Effects.Entry(
					MoreRpgItem.id("venominaga_harp_grace"),
					"Venomous Grace",
					"Increases healing effectiveness by 15%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x39E69B),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellEngineAttributes.HEALING_TAKEN.id.toString(),
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Ân Sủng Độc Xà",
			"Tăng 15% hiệu quả hồi máu nhận vào."
	);

	/**
	 * Lyre of Chaos buff ({@code morerpgitem:chaos_melody}).
	 * Increases Evasion Chance by 15%.
	 */
	public static final Effects.Entry CHAOS_MELODY = add(
			new Effects.Entry(
					MoreRpgItem.id("chaos_melody"),
					"Chaos Melody",
					"Increases Evasion Chance by 15%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xB85CFF),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellEngineAttributes.EVASION_CHANCE.id.toString(),
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Giai Điệu Hỗn Mang",
			"Tăng 15% Tỉ Lệ Né Tránh."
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
	private static final Map<UUID, Long> INFERNO_HARP_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> INFERNO_HARP_EMPOWERED_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> VENOMINAGA_HARP_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, TrackedBowArrow> ECLIPING_TRACKED_ARROWS = new ConcurrentHashMap<>();
	private static final Map<UUID, TrackedBowArrow> TERMINUS_TRACKED_ARROWS = new ConcurrentHashMap<>();
	private static final Map<UUID, Integer> TERMINUS_STACKS = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> TERMINUS_EXPIRES_AT = new ConcurrentHashMap<>();
	private record TimedAttackSpeedBuff(ServerWorld world, long expireTick) {
	}

	private static final Map<UUID, TimedAttackSpeedBuff> INFERNO_HARP_ATTACK_SPEED_BUFFS = new ConcurrentHashMap<>();
	private static final Identifier INFERNO_HARP_ATTACK_SPEED_MODIFIER_ID = MoreRpgItem.id("inferno_harp_attack_speed");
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

	private static final String RANGED_PROJECTILE_PROCESSED_TAG = "morerpgitem_ranged_processed";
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

	/**
	 * Osiris stacking combat buff ({@code morerpgitem:osiris_ascension}):
	 * +2% Attack Damage, +2% Lifesteal, +1% Armor Penetration per stack (up to 12 stacks).
	 */
	public static final Effects.Entry OSIRIS_ASCENSION = add(
			new Effects.Entry(
					MoreRpgItem.id("osiris_ascension"),
					"Osiris's Ascension",
					"Increases Attack Damage by 2%, Lifesteal by 2%, and Armor Penetration by 1% per stack.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x3FD689),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_DAMAGE.getIdAsString(),
									0.02F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									MRPGCEntityAttributes.LIFESTEAL_MODIFIER.getIdAsString(),
									0.02F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									ModAttributes.ARMOR_PENETRATION_PERCENTAGE_ID.toString(),
									0.01F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Thăng Hoa Osiris",
			"Tăng 2% sát thương đòn đánh, 2% hút máu và 1% xuyên giáp mỗi tầng."
	);

	/**
	 * Lute of Heaven meteor debuff ({@code morerpgitem:heaven_meteor_shred}):
	 * Reduces Armor by 1 and Magic Resistance (Suppression Rating) by 1.
	 */
	public static final Effects.Entry HEAVEN_METEOR_SHRED = add(
			new Effects.Entry(
					MoreRpgItem.id("heaven_meteor_shred"),
					"Celestial Sunder",
					"Reduces Armor by 1 and Magic Resistance by 1.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0xFFAA33),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR.getIdAsString(),
									-1.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							),
							new AttributeModifier(
									ESA_SUPPRESSION_RATING_ATTR,
									-1.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					))
			),
			"Thiên Thạch Phá Giáp",
			"Giảm 1 Giáp và 1 Kháng Phép."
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
	private static final Map<UUID, Long> LYRE_OF_BURNING_SUN_HEAL_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> LYRE_OF_CHAOS_PROC_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> ANUBIS_EXECUTE_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> ANUBIS_SILVER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> OSIRIS_STACK_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	public static final Effects.Entry LUTE_OF_HEAVEN_SHRED_PLACEHOLDER_END = null;

	public static final Effects.Entry BLACKFIRE_BURN = add(
			new Effects.Entry(
					MoreRpgItem.id("blackfire_burn"),
					"BlackFire Burn",
					"Burns for Arcane or Fire damage every second.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0xA838E0)
			),
			"Hỏa Ngục Hắc Ám",
			"Đốt máu mỗi giây theo Arcane hoặc Fire Power."
	);

	public static final Effects.Entry SERAPHS_AEGIS = add(
			new Effects.Entry(
					MoreRpgItem.id("seraphs_aegis"),
					"Seraph's Embrace",
					"Grants bonus golden Absorption hearts.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xFFD147)
			),
			"Vòng Tay Thiên Sứ",
			"Nhận thêm tim vàng hấp thụ sát thương."
	);

	public static final Effects.Entry BLIZZARD_WIND_CRIT = add(
			new Effects.Entry(
					MoreRpgItem.id("blizzard_wind_crit"),
					"Gale Precision",
					"Increases Spell Critical Chance by 15%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x7CEBFF),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellPowerMechanics.CRITICAL_CHANCE.id.toString(),
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Cuồng Phong Chí Mạng",
			"Tăng 15% tỉ lệ chí mạng phép."
	);

	public static final Effects.Entry GAIA_WATER_HASTE = add(
			new Effects.Entry(
					MoreRpgItem.id("gaia_water_haste"),
					"Tidal Surge",
					"Increases Spell Haste by 20%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x38B6FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellPowerMechanics.HASTE.id.toString(),
									0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Thủy Triều Dâng",
			"Tăng 20% tốc độ thi triển phép."
	);

	public static final Effects.Entry RADIANT_SLOW_ATK = add(
			new Effects.Entry(
					MoreRpgItem.id("radiant_slow_atk"),
					"Dazzled Strike",
					"Reduces Attack Speed by 20%.",
					new CustomStatusEffect(StatusEffectCategory.HARMFUL, 0x8FA8FF),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_SPEED.getIdAsString(),
									-0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Chói Mắt",
			"Giảm 20% tốc độ đánh."
	);

	public static final Effects.Entry RADIANT_VITALITY = add(
			new Effects.Entry(
					MoreRpgItem.id("radiant_vitality"),
					"Radiant Vitality",
					"Increases healing received by 10%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xFFE678),
					new EffectConfig(List.of(
							new AttributeModifier(
									SpellEngineAttributes.HEALING_TAKEN.id.toString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Hào Quang Sinh Lực",
			"Tăng 10% khả năng hồi phục."
	);

	public static final Effects.Entry CELESTIAL_BULWARK = add(
			new Effects.Entry(
					MoreRpgItem.id("celestial_bulwark"),
					"Celestial Bulwark",
					"Grants +3 Armor Toughness and reduces damage taken by 25%.",
					new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0xFFD04A),
					new EffectConfig(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR_TOUGHNESS.getIdAsString(),
									3.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							),
							new AttributeModifier(
									SpellEngineAttributes.DAMAGE_TAKEN.id.toString(),
									-0.25F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					))
			),
			"Pháo Đài Thiên Giới",
			"Tăng 3 Độ Cứng Giáp và giảm 25% sát thương nhận vào."
	);

	private static final Map<UUID, Long> LUTE_OF_DESTRUCTION_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> LUTE_OF_DESTRUCTION_LAST_ROLL_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> LUTE_OF_DESTRUCTION_PROC_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> LUTE_OF_HEAVEN_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> LUTE_OF_HEAVEN_LAST_ROLL_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> LUTE_OF_HEAVEN_PROC_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> BLACKFIRE_TORCH_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> BLACKFIRE_TORCH_LAST_ROLL_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> BLACKFIRE_TORCH_PROC_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> SERAPHS_HEAL_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> SERAPHS_HEAL_LAST_ROLL_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> SERAPHS_HEAL_PROC_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> SERAPHS_LIGHTNING_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> SERAPHS_LIGHTNING_LAST_ROLL_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> SERAPHS_LIGHTNING_PROC_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> BLIZZARD_FROST_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> BLIZZARD_FROST_LAST_ROLL_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> BLIZZARD_FROST_PROC_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> BLIZZARD_AIR_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> BLIZZARD_AIR_LAST_ROLL_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> BLIZZARD_AIR_PROC_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> GAIA_EARTH_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> GAIA_EARTH_LAST_ROLL_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> GAIA_EARTH_PROC_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> GAIA_WATER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> GAIA_WATER_LAST_ROLL_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> GAIA_WATER_PROC_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> RADIANT_SHIELD_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> WILDFIRE_GENESIS_SHIELD_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> CELESTIAL_GUARD_SHIELD_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final Identifier SERAPH_MAX_ABSORPTION_MODIFIER_ID = MoreRpgItem.id("seraphs_embrace_absorption");
	private record ActiveSeraphShield(ServerWorld world, long expireTick, float bonusAbsorption) {
	}
	private static final Map<UUID, ActiveSeraphShield> SERAPH_ACTIVE_SHIELDS = new ConcurrentHashMap<>();
	private static final class PendingBlackfireBurn {
		final ServerWorld world;
		final UUID attackerUuid;
		final UUID targetUuid;
		final float damagePerSecond;
		final boolean isFire;
		int remainingSeconds;
		long nextTickAt;

		PendingBlackfireBurn(ServerWorld world, UUID attackerUuid, UUID targetUuid, float damagePerSecond, boolean isFire, int remainingSeconds, long nextTickAt) {
			this.world = world;
			this.attackerUuid = attackerUuid;
			this.targetUuid = targetUuid;
			this.damagePerSecond = damagePerSecond;
			this.isFire = isFire;
			this.remainingSeconds = remainingSeconds;
			this.nextTickAt = nextTickAt;
		}
	}
	private static final java.util.List<PendingBlackfireBurn> PENDING_BLACKFIRE_BURNS = new java.util.concurrent.CopyOnWriteArrayList<>();
	private static final java.util.Set<UUID> LUTE_PROC_IN_PROGRESS = ConcurrentHashMap.newKeySet();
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
		if (projectile.age > 0
				|| ((vao.morerpgitem.mixin.PersistentProjectileEntityAccessor) projectile).morerpgitem$isInGround()
				|| projectile.getCommandTags().contains(RANGED_PROJECTILE_PROCESSED_TAG)
				|| projectile.getVelocity().lengthSquared() < 1.0E-4) {
			return;
		}
		var weaponStack = projectile.getWeaponStack();
		if (weaponStack == null || weaponStack.isEmpty()) {
			return;
		}
		projectile.addCommandTag(RANGED_PROJECTILE_PROCESSED_TAG);
		var dominiksItem = vao.morerpgitem.item.ModEquipment.DOMINIKS_REGARDS.item();
		if (dominiksItem != null && weaponStack.isOf(dominiksItem)) {
			if (projectile.getPierceLevel() < 1) {
				((vao.morerpgitem.mixin.PersistentProjectileEntityAccessor) projectile).morerpgitem$setPierceLevel((byte) 1);
			}
			if (!DOMINIK_BONUS_ARROWS.remove(projectile.getUuid())
					&& projectile.getOwner() instanceof LivingEntity shooter) {
				double extraChance = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.dominiks_regards_extra_arrow_chance);
				if (world.random.nextFloat() < extraChance) {
					var arrowStack = projectile.getItemStack();
					PENDING_DOMINIK_ARROWS.add(new PendingDominikArrow(
							world,
							shooter.getUuid(),
							arrowStack != null && !arrowStack.isEmpty() ? arrowStack.copy() : new net.minecraft.item.ItemStack(net.minecraft.item.Items.ARROW),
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
	 * Handles Inferno Harp Crossbow's 20% on-shot ally buff (10% Spell Haste, 10% Spell Power,
	 * and Attack Speed scaled by Arcane Power / 100) within 4x4 for 5s (15s cooldown).
	 */
	public static void onHarpCrossbowShot(
			ServerWorld world,
			LivingEntity shooter,
			net.minecraft.item.ItemStack weaponStack
	) {
		if (world.isClient() || !shooter.isAlive()) {
			return;
		}
		var infernoItem = vao.morerpgitem.item.ModEquipment.INFERNO_HARP_CROSSBOW.item();
		if (infernoItem == null || !weaponStack.isOf(infernoItem)) {
			return;
		}
		long now = world.getTime();
		if (now < INFERNO_HARP_COOLDOWN_UNTIL.getOrDefault(shooter.getUuid(), 0L)) {
			return;
		}
		double chance = Math.clamp(MoreRpgItem.TWEAKS_CONFIG.value.inferno_harp_crossbow_proc_chance, 0.0, 1.0);
		if (chance <= 0.0 || world.random.nextDouble() >= chance) {
			return;
		}

		float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.inferno_harp_crossbow_buff_duration_seconds);
		long durationTicks = Math.max(1L, Math.round(durationSeconds * 20.0F));
		double radius = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.inferno_harp_crossbow_radius_blocks);
		double arcanePower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.ARCANE, shooter).baseValue());
		double divisor = Math.max(1.0, MoreRpgItem.TWEAKS_CONFIG.value.inferno_harp_crossbow_arcane_attack_speed_divisor);
		double attackSpeedBonus = arcanePower / divisor;

		for (LivingEntity ally : ModSpells.collectHelpfulTargets(world, shooter, radius, radius)) {
			if (durationSeconds > 0.0F) {
				applyBeneficialEffect(INFERNO_HARP_TEMPO, ally, shooter, durationSeconds);
			}
			if (attackSpeedBonus > 0.0 && durationSeconds > 0.0F) {
				setTemporaryAttributeModifier(
						ally,
						EntityAttributes.GENERIC_ATTACK_SPEED,
						INFERNO_HARP_ATTACK_SPEED_MODIFIER_ID,
						attackSpeedBonus,
						EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE,
						true
				);
				INFERNO_HARP_ATTACK_SPEED_BUFFS.put(ally.getUuid(), new TimedAttackSpeedBuff(world, now + durationTicks));
			}
		}
		spawnHarpAuraParticles(world, shooter, radius, ParticleTypes.WITCH, ParticleTypes.NOTE);

		double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.inferno_harp_crossbow_cooldown_seconds);
		if (cdSec > 0.0) {
			INFERNO_HARP_COOLDOWN_UNTIL.put(shooter.getUuid(), now + Math.max(1L, Math.round(cdSec * 20.0)));
		}
		INFERNO_HARP_EMPOWERED_TICK.put(shooter.getUuid(), now);
	}

	/**
	 * Returns incoming damage multiplier for targets affected by {@link #INFERNO_HARP_MARK}
	 * when hit by Ranged or Spell damage (+15%).
	 */
	public static float getInfernoMarkDamageMultiplier(LivingEntity target, DamageSource source) {
		if (INFERNO_HARP_MARK.entry == null || !target.hasStatusEffect(INFERNO_HARP_MARK.entry)) {
			return 1.0F;
		}
		boolean isRanged = source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_PROJECTILE)
				|| source.getSource() instanceof net.minecraft.entity.projectile.PersistentProjectileEntity;
		boolean isSpell = isSpellDamage(source);
		if (!isRanged && !isSpell) {
			return 1.0F;
		}
		double bonus = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.inferno_harp_crossbow_mark_damage_bonus);
		return (float) (1.0 + bonus);
	}

	/**
	 * Returns true if {@code source} represents spell damage (Spell Power / Spell Engine / magic).
	 */
	public static boolean isSpellDamage(DamageSource source) {
		return source.isIn(net.minecraft.registry.tag.DamageTypeTags.WITCH_RESISTANT_TO)
				|| source.getTypeRegistryEntry().getKey()
						.map(k -> k.getValue().getNamespace().equals("spell_power")
								|| k.getValue().getNamespace().equals("spell_engine")
								|| k.getValue().getPath().contains("spell"))
						.orElse(false);
	}

	/**
	 * Applies Lyre of Burning Sun, Lyre of Chaos, Lute of Destruction, and Lute of Heaven passives
	 * when dealing skill or spell damage.
	 */
	public static void onLyreSkillOrSpellDamage(LivingEntity attacker, LivingEntity target, DamageSource source) {
		if (!(attacker.getWorld() instanceof ServerWorld serverWorld) || !attacker.isAlive() || !target.isAlive()) {
			return;
		}
		if (LUTE_PROC_IN_PROGRESS.contains(attacker.getUuid())) {
			return;
		}
		var stack = attacker.getMainHandStack();
		if (stack.isEmpty()) {
			return;
		}
		long now = serverWorld.getTime();

		var burningSunItem = vao.morerpgitem.item.ModEquipment.LYRE_OF_BURNING_SUN.item();
		if (burningSunItem != null && stack.isOf(burningSunItem)) {
			if (isHarmfulEffectAllowed(attacker, target)) {
				float burnSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_burning_sun_burn_seconds);
				if (burnSec > 0.0F) {
					target.setOnFireFor(burnSec);
				}
				float incinerateSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_burning_sun_incinerate_seconds);
				applyHarmfulEffect(INCINERATE, target, attacker, incinerateSec);
			}
			long readyAt = LYRE_OF_BURNING_SUN_HEAL_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
			double healChance = Math.clamp(MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_burning_sun_heal_chance, 0.0, 1.0);
			if (now >= readyAt && healChance > 0.0 && serverWorld.random.nextDouble() < healChance) {
				double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_burning_sun_heal_cooldown_seconds);
				if (cdSec > 0.0) {
					LYRE_OF_BURNING_SUN_HEAL_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cdSec * 20.0)));
				}
				double radius = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_burning_sun_radius_blocks);
				double healingPower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.HEALING, attacker).baseValue());
				float healAmount = (float) (healingPower * Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_burning_sun_heal_power_ratio));
				for (LivingEntity ally : ModSpells.collectHelpfulTargets(serverWorld, attacker, radius, radius)) {
					if (healAmount > 0.0F) {
						ally.heal(healAmount);
					}
				}
				spawnHarpAuraParticles(serverWorld, attacker, radius, ParticleTypes.FLAME, ParticleTypes.NOTE);
			}
			return;
		}

		var chaosItem = vao.morerpgitem.item.ModEquipment.LYRE_OF_CHAOS.item();
		if (chaosItem != null && stack.isOf(chaosItem)) {
			if (isHarmfulEffectAllowed(attacker, target)) {
				float weaknessSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_chaos_weakness_duration_seconds);
				if (weaknessSec > 0.0F) {
					target.addStatusEffect(
							new StatusEffectInstance(
									net.minecraft.entity.effect.StatusEffects.WEAKNESS,
									Math.max(1, Math.round(weaknessSec * 20.0F)),
									0,
									false,
									true,
									true
							),
							attacker
					);
				}
			}
			long readyAt = LYRE_OF_CHAOS_PROC_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
			double procChance = Math.clamp(MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_chaos_proc_chance, 0.0, 1.0);
			if (now >= readyAt && procChance > 0.0 && serverWorld.random.nextDouble() < procChance) {
				double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_chaos_proc_cooldown_seconds);
				if (cdSec > 0.0) {
					LYRE_OF_CHAOS_PROC_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cdSec * 20.0)));
				}
				double radius = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_chaos_radius_blocks);
				double healingPower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.HEALING, attacker).baseValue());
				float healAmount = (float) (healingPower * Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_chaos_heal_power_ratio));
				float evasionSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lyre_of_chaos_evasion_duration_seconds);
				for (LivingEntity ally : ModSpells.collectHelpfulTargets(serverWorld, attacker, radius, radius)) {
					if (healAmount > 0.0F) {
						ally.heal(healAmount);
					}
					if (evasionSec > 0.0F) {
						applyBeneficialEffect(CHAOS_MELODY, ally, attacker, evasionSec);
					}
				}
				spawnHarpAuraParticles(serverWorld, attacker, radius, ParticleTypes.PORTAL, ParticleTypes.NOTE);
			}
			return;
		}

		var destructionLute = vao.morerpgitem.item.ModEquipment.LUTE_OF_DESTRUCTION.item();
		if (destructionLute != null && stack.isOf(destructionLute) && isHarmfulEffectAllowed(attacker, target)) {
			UUID attackerUuid = attacker.getUuid();
			boolean shouldProc = LUTE_OF_DESTRUCTION_PROC_TICK.getOrDefault(attackerUuid, -1L) == now;
			if (!shouldProc) {
				long readyAt = LUTE_OF_DESTRUCTION_COOLDOWN_UNTIL.getOrDefault(attackerUuid, 0L);
				double procChance = Math.clamp(MoreRpgItem.TWEAKS_CONFIG.value.lute_of_destruction_proc_chance, 0.0, 1.0);
				if (now >= readyAt && procChance > 0.0 && LUTE_OF_DESTRUCTION_LAST_ROLL_TICK.getOrDefault(attackerUuid, -1L) != now) {
					LUTE_OF_DESTRUCTION_LAST_ROLL_TICK.put(attackerUuid, now);
					if (serverWorld.random.nextDouble() < procChance) {
						shouldProc = true;
						LUTE_OF_DESTRUCTION_PROC_TICK.put(attackerUuid, now);
						double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lute_of_destruction_cooldown_seconds);
						if (cdSec > 0.0) {
							LUTE_OF_DESTRUCTION_COOLDOWN_UNTIL.put(attackerUuid, now + Math.max(1L, Math.round(cdSec * 20.0)));
						}
					}
				}
			}
			if (shouldProc) {
				double arcanePower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.ARCANE, attacker).baseValue());
				double healingPower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.HEALING, attacker).baseValue());
				float arcaneDmg = (float) (arcanePower * Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lute_of_destruction_arcane_ratio)
						+ healingPower * Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lute_of_destruction_healing_ratio));
				float stunSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lute_of_destruction_stun_seconds);
				Vec3d startPos = new Vec3d(attacker.getX(), attacker.getBodyY(0.6), attacker.getZ());
				Vec3d targetPos = new Vec3d(target.getX(), target.getBodyY(0.5), target.getZ());
				PENDING_LUTE_WIND_CHARGES.add(new PendingLuteWindCharge(
						serverWorld,
						attackerUuid,
						target.getUuid(),
						startPos,
						startPos,
						targetPos,
						arcaneDmg,
						stunSec,
						40
				));
				serverWorld.playSound(null, startPos.x, startPos.y, startPos.z,
						net.minecraft.sound.SoundEvents.ENTITY_WIND_CHARGE_THROW,
						net.minecraft.sound.SoundCategory.PLAYERS, 0.85F, 1.15F);
			}
			return;
		}

		var heavenLute = vao.morerpgitem.item.ModEquipment.LUTE_OF_HEAVEN.item();
		if (heavenLute != null && stack.isOf(heavenLute) && isHarmfulEffectAllowed(attacker, target)) {
			UUID attackerUuid = attacker.getUuid();
			boolean shouldProc = LUTE_OF_HEAVEN_PROC_TICK.getOrDefault(attackerUuid, -1L) == now;
			if (!shouldProc) {
				long readyAt = LUTE_OF_HEAVEN_COOLDOWN_UNTIL.getOrDefault(attackerUuid, 0L);
				double procChance = Math.clamp(MoreRpgItem.TWEAKS_CONFIG.value.lute_of_heaven_proc_chance, 0.0, 1.0);
				if (now >= readyAt && procChance > 0.0 && LUTE_OF_HEAVEN_LAST_ROLL_TICK.getOrDefault(attackerUuid, -1L) != now) {
					LUTE_OF_HEAVEN_LAST_ROLL_TICK.put(attackerUuid, now);
					if (serverWorld.random.nextDouble() < procChance) {
						shouldProc = true;
						LUTE_OF_HEAVEN_PROC_TICK.put(attackerUuid, now);
						double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lute_of_heaven_cooldown_seconds);
						if (cdSec > 0.0) {
							LUTE_OF_HEAVEN_COOLDOWN_UNTIL.put(attackerUuid, now + Math.max(1L, Math.round(cdSec * 20.0)));
						}
					}
				}
			}
			if (shouldProc) {
				double arcanePower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.ARCANE, attacker).baseValue());
				double healingPower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.HEALING, attacker).baseValue());
				float arcaneDmg = (float) (arcanePower * Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lute_of_heaven_arcane_ratio)
						+ healingPower * Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lute_of_heaven_healing_ratio));
				float shredSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.lute_of_heaven_shred_duration_seconds);
				Vec3d startPos = new Vec3d(target.getX(), target.getY() + target.getHeight() + 5.0, target.getZ());
				Vec3d targetPos = new Vec3d(target.getX(), target.getY(), target.getZ());
				UUID displayUuid = null;
				var display = net.minecraft.entity.EntityType.BLOCK_DISPLAY.create(serverWorld);
				if (display != null) {
					var nbt = new net.minecraft.nbt.NbtCompound();
					var blockStateNbt = new net.minecraft.nbt.NbtCompound();
					blockStateNbt.putString("Name", "minecraft:magma_block");
					nbt.put("block_state", blockStateNbt);
					display.readNbt(nbt);
					display.refreshPositionAndAngles(startPos.x - 0.5, startPos.y, startPos.z - 0.5, 0.0F, 0.0F);
					if (serverWorld.spawnEntity(display)) {
						displayUuid = display.getUuid();
					}
				}
				PENDING_LUTE_METEORS.add(new PendingLuteMeteor(
						serverWorld,
						attackerUuid,
						target.getUuid(),
						displayUuid,
						startPos,
						targetPos,
						arcaneDmg,
						shredSec,
						25
				));
				serverWorld.playSound(null, startPos.x, startPos.y, startPos.z,
						net.minecraft.sound.SoundEvents.ENTITY_BLAZE_SHOOT,
						net.minecraft.sound.SoundCategory.PLAYERS, 0.85F, 0.85F);
			}
		}
	}

	/**
	 * Computes Anubis Sword's damage multiplier:
	 * (1) +30% damage against targets at or below 50% HP (10s CD).
	 * (2) Bonus damage on normal hits against Silver Vulnerable targets (1s CD).
	 */
	public static float getAnubisSwordBonusMultiplier(LivingEntity attacker, LivingEntity target, boolean isNormalHit) {
		if (!(attacker.getWorld() instanceof ServerWorld serverWorld) || !attacker.isAlive() || !target.isAlive()) {
			return 1.0F;
		}
		var anubisItem = vao.morerpgitem.item.ModEquipment.ANUBIS_SWORD.item();
		if (anubisItem == null || !attacker.getMainHandStack().isOf(anubisItem)) {
			return 1.0F;
		}
		long now = serverWorld.getTime();
		float multiplier = 1.0F;

		double hpThreshold = Math.clamp(MoreRpgItem.TWEAKS_CONFIG.value.anubis_sword_execute_hp_threshold, 0.0, 1.0);
		float maxHp = Math.max(1.0F, target.getMaxHealth());
		if (target.getHealth() / maxHp <= hpThreshold) {
			long readyAt = ANUBIS_EXECUTE_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
			if (now >= readyAt) {
				double bonus = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.anubis_sword_execute_bonus_ratio);
				double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.anubis_sword_execute_cooldown_seconds);
				if (cdSec > 0.0) {
					ANUBIS_EXECUTE_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cdSec * 20.0)));
				}
				multiplier += (float) bonus;
			}
		}

		if (isNormalHit && hasSilverVulnerable(target)) {
			long readyAt = ANUBIS_SILVER_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
			if (now >= readyAt) {
				double bonus = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.anubis_sword_silver_vulnerable_bonus_ratio);
				double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.anubis_sword_silver_vulnerable_cooldown_seconds);
				if (cdSec > 0.0) {
					ANUBIS_SILVER_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cdSec * 20.0)));
				}
				multiplier += (float) bonus;
			}
		}

		return multiplier;
	}

	private static boolean hasSilverVulnerable(LivingEntity target) {
		for (StatusEffectInstance inst : target.getStatusEffects()) {
			var keyOpt = inst.getEffectType().getKey();
			if (keyOpt.isPresent()) {
				String path = keyOpt.get().getValue().getPath();
				if (path.contains("silver_vulnerable")) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Updates Osiris Sword's stacking buff on normal hits:
	 * +2% Attack Damage, +2% Lifesteal, +1% Armor Penetration per stack (max 12 stacks, 1s CD between stacks,
	 * expires after 3s without hitting).
	 */
	public static void updateOsirisSwordHit(LivingEntity attacker) {
		if (!(attacker.getWorld() instanceof ServerWorld serverWorld) || !attacker.isAlive() || OSIRIS_ASCENSION.entry == null) {
			return;
		}
		var osirisItem = vao.morerpgitem.item.ModEquipment.OSIRIS_SWORD.item();
		if (osirisItem == null || !attacker.getMainHandStack().isOf(osirisItem)) {
			return;
		}
		long now = serverWorld.getTime();
		double inactivitySec = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.osiris_sword_inactivity_seconds);
		int durationTicks = Math.max(1, (int) Math.round(inactivitySec * 20.0));
		int maxStacks = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.osiris_sword_max_stacks);

		StatusEffectInstance current = attacker.getStatusEffect(OSIRIS_ASCENSION.entry);
		int currentAmp = current != null ? current.getAmplifier() : -1;
		int nextAmp = currentAmp;

		long readyAt = OSIRIS_STACK_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
		if (now >= readyAt) {
			nextAmp = Math.min(maxStacks - 1, currentAmp + 1);
			double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.osiris_sword_stack_cooldown_seconds);
			if (cdSec > 0.0) {
				OSIRIS_STACK_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cdSec * 20.0)));
			}
		}
		if (nextAmp >= 0) {
			attacker.addStatusEffect(
					new StatusEffectInstance(OSIRIS_ASCENSION.entry, durationTicks, nextAmp, false, false, true),
					attacker
			);
		}
	}

	private static void spawnHarpAuraParticles(
			ServerWorld world,
			LivingEntity center,
			double radius,
			net.minecraft.particle.ParticleEffect primary,
			net.minecraft.particle.ParticleEffect secondary
	) {
		double y = center.getY() + 0.9;
		int points = 24;
		for (int i = 0; i < points; i++) {
			double angle = (2.0 * Math.PI * i) / points;
			double px = center.getX() + Math.cos(angle) * radius;
			double pz = center.getZ() + Math.sin(angle) * radius;
			world.spawnParticles(primary, px, y, pz, 1, 0.08, 0.15, 0.08, 0.02);
			if (i % 3 == 0) {
				world.spawnParticles(secondary, px, y + 0.35, pz, 1, 0.12, 0.2, 0.12, 0.02);
			}
		}
		world.spawnParticles(primary, center.getX(), y, center.getZ(), 18, radius * 0.45, 0.35, radius * 0.45, 0.03);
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
		if (weaponStack == null || weaponStack.isEmpty()) {
			return;
		}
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

		var infernoItem = vao.morerpgitem.item.ModEquipment.INFERNO_HARP_CROSSBOW.item();
		if (infernoItem != null && weaponStack.isOf(infernoItem)) {
			long empoweredTick = INFERNO_HARP_EMPOWERED_TICK.getOrDefault(attacker.getUuid(), -100L);
			if (now - empoweredTick <= 200L) {
				float markSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.inferno_harp_crossbow_mark_duration_seconds);
				applyHarmfulEffect(INFERNO_HARP_MARK, target, attacker, markSec);
			}
		}

		var venominagaItem = vao.morerpgitem.item.ModEquipment.VENOMINAGA_HARP_CROSSBOW.item();
		if (venominagaItem != null && weaponStack.isOf(venominagaItem) && attacker.getWorld() instanceof ServerWorld serverWorld) {
			long readyAt = VENOMINAGA_HARP_COOLDOWN_UNTIL.getOrDefault(attacker.getUuid(), 0L);
			if (now >= readyAt && isHarmfulEffectAllowed(attacker, target)) {
				float poisonSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.venominaga_harp_crossbow_poison_duration_seconds);
				int poisonAmp = Math.max(0, MoreRpgItem.TWEAKS_CONFIG.value.venominaga_harp_crossbow_poison_amplifier);
				if (poisonSec > 0.0F) {
					target.addStatusEffect(
							new StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.POISON, Math.max(1, Math.round(poisonSec * 20.0F)), poisonAmp, false, true, true),
							attacker
					);
				}
				float shredSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.venominaga_harp_crossbow_armor_shred_duration_seconds);
				applyArmorShred(target, attacker, shredSec, 0);

				double radius = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.venominaga_harp_crossbow_radius_blocks);
				float buffSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.venominaga_harp_crossbow_buff_duration_seconds);
				double healingPower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.HEALING, attacker).baseValue());
				float healAmount = (float) (healingPower * Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.venominaga_harp_crossbow_heal_power_ratio));
				for (LivingEntity ally : ModSpells.collectHelpfulTargets(serverWorld, attacker, radius, radius)) {
					if (buffSec > 0.0F) {
						applyBeneficialEffect(VENOMINAGA_HARP_GRACE, ally, attacker, buffSec);
					}
					if (healAmount > 0.0F) {
						ally.heal(healAmount);
					}
				}
				spawnHarpAuraParticles(serverWorld, attacker, radius, ParticleTypes.HAPPY_VILLAGER, ParticleTypes.NOTE);

				double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.venominaga_harp_crossbow_cooldown_seconds);
				if (cdSec > 0.0) {
					VENOMINAGA_HARP_COOLDOWN_UNTIL.put(attacker.getUuid(), now + Math.max(1L, Math.round(cdSec * 20.0)));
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
				var vel = pending.velocity();
				if (vel.lengthSquared() < 1.0E-4) {
					continue;
				}
				var extra = new net.minecraft.entity.projectile.ArrowEntity(pending.world(), shooter, pending.arrowStack(), pending.weaponStack());
				extra.setPosition(shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ());
				extra.setVelocity(vel.x, vel.y, vel.z, (float) vel.length(), 2.0F);
				extra.setDamage(pending.damage());
				extra.setCritical(pending.critical());
				extra.pickupType = net.minecraft.entity.projectile.PersistentProjectileEntity.PickupPermission.DISALLOWED;
				((vao.morerpgitem.mixin.PersistentProjectileEntityAccessor) extra).morerpgitem$setPierceLevel((byte) 1);
				extra.addCommandTag(RANGED_PROJECTILE_PROCESSED_TAG);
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

	private static final java.util.List<PendingLuteWindCharge> PENDING_LUTE_WIND_CHARGES = new java.util.concurrent.CopyOnWriteArrayList<>();
	private static final java.util.List<PendingLuteMeteor> PENDING_LUTE_METEORS = new java.util.concurrent.CopyOnWriteArrayList<>();

	private static final class PendingLuteWindCharge {
		final ServerWorld world;
		final UUID attackerUuid;
		final UUID targetUuid;
		final Vec3d launchPos;
		Vec3d currentPos;
		Vec3d lastTargetPos;
		final float arcaneDamage;
		final float stunSeconds;
		int ticksRemaining;

		PendingLuteWindCharge(
				ServerWorld world,
				UUID attackerUuid,
				UUID targetUuid,
				Vec3d launchPos,
				Vec3d currentPos,
				Vec3d lastTargetPos,
				float arcaneDamage,
				float stunSeconds,
				int ticksRemaining
		) {
			this.world = world;
			this.attackerUuid = attackerUuid;
			this.targetUuid = targetUuid;
			this.launchPos = launchPos;
			this.currentPos = currentPos;
			this.lastTargetPos = lastTargetPos;
			this.arcaneDamage = arcaneDamage;
			this.stunSeconds = stunSeconds;
			this.ticksRemaining = ticksRemaining;
		}
	}

	private static final class PendingLuteMeteor {
		final ServerWorld world;
		final UUID attackerUuid;
		final UUID targetUuid;
		final UUID displayUuid;
		Vec3d currentPos;
		Vec3d lastTargetPos;
		final float arcaneDamage;
		final float shredSeconds;
		int ticksRemaining;

		PendingLuteMeteor(
				ServerWorld world,
				UUID attackerUuid,
				UUID targetUuid,
				UUID displayUuid,
				Vec3d currentPos,
				Vec3d lastTargetPos,
				float arcaneDamage,
				float shredSeconds,
				int ticksRemaining
		) {
			this.world = world;
			this.attackerUuid = attackerUuid;
			this.targetUuid = targetUuid;
			this.displayUuid = displayUuid;
			this.currentPos = currentPos;
			this.lastTargetPos = lastTargetPos;
			this.arcaneDamage = arcaneDamage;
			this.shredSeconds = shredSeconds;
			this.ticksRemaining = ticksRemaining;
		}
	}

	private static void tickPendingLuteProjectiles() {
		if (!PENDING_LUTE_WIND_CHARGES.isEmpty()) {
			for (PendingLuteWindCharge proj : PENDING_LUTE_WIND_CHARGES) {
				proj.ticksRemaining--;
				Entity targetEntity = proj.world.getEntity(proj.targetUuid);
				if (targetEntity instanceof LivingEntity livingTarget && livingTarget.isAlive() && !livingTarget.isRemoved()) {
					proj.lastTargetPos = new Vec3d(livingTarget.getX(), livingTarget.getBodyY(0.5), livingTarget.getZ());
				}
				Vec3d toTarget = proj.lastTargetPos.subtract(proj.currentPos);
				double dist = toTarget.length();
				double step = 1.35;
				boolean arrived = dist <= step || proj.ticksRemaining <= 0;
				if (!arrived) {
					proj.currentPos = proj.currentPos.add(toTarget.normalize().multiply(step));
					proj.world.spawnParticles(ParticleTypes.CLOUD, proj.currentPos.x, proj.currentPos.y, proj.currentPos.z, 2, 0.08, 0.08, 0.08, 0.01);
					proj.world.spawnParticles(ParticleTypes.SMALL_GUST, proj.currentPos.x, proj.currentPos.y, proj.currentPos.z, 1, 0.04, 0.04, 0.04, 0.0);
					continue;
				}
				PENDING_LUTE_WIND_CHARGES.remove(proj);
				Vec3d impactPos = proj.lastTargetPos;
				proj.world.spawnParticles(ParticleTypes.GUST_EMITTER_SMALL, impactPos.x, impactPos.y, impactPos.z, 1, 0.0, 0.0, 0.0, 0.0);
				proj.world.playSound(null, impactPos.x, impactPos.y, impactPos.z,
						net.minecraft.sound.SoundEvents.ENTITY_WIND_CHARGE_WIND_BURST.value(),
						net.minecraft.sound.SoundCategory.PLAYERS, 0.9F, 1.1F);
				if (targetEntity instanceof LivingEntity livingTarget && livingTarget.isAlive() && !livingTarget.isRemoved()) {
					double dx = proj.launchPos.x - livingTarget.getX();
					double dz = proj.launchPos.z - livingTarget.getZ();
					livingTarget.takeKnockback(0.45, dx, dz);
					Entity attackerEntity = proj.world.getEntity(proj.attackerUuid);
					if (attackerEntity instanceof LivingEntity livingAttacker && livingAttacker.isAlive() && !livingAttacker.isRemoved()
							&& isHarmfulEffectAllowed(livingAttacker, livingTarget)) {
						if (proj.stunSeconds > 0.0F) {
							applyHarmfulEffect(STUN, livingTarget, livingAttacker, proj.stunSeconds);
						}
						if (proj.arcaneDamage > 0.0F) {
							LUTE_PROC_IN_PROGRESS.add(livingAttacker.getUuid());
							try {
								livingTarget.damage(net.spell_power.api.SpellDamageSource.create(SpellSchools.ARCANE, livingAttacker), proj.arcaneDamage);
							} finally {
								LUTE_PROC_IN_PROGRESS.remove(livingAttacker.getUuid());
							}
						}
					}
				}
			}
		}

		if (!PENDING_LUTE_METEORS.isEmpty()) {
			var magmaParticle = new net.minecraft.particle.BlockStateParticleEffect(
					ParticleTypes.FALLING_DUST,
					net.minecraft.block.Blocks.MAGMA_BLOCK.getDefaultState()
			);
			for (PendingLuteMeteor meteor : PENDING_LUTE_METEORS) {
				meteor.ticksRemaining--;
				Entity targetEntity = meteor.world.getEntity(meteor.targetUuid);
				if (targetEntity instanceof LivingEntity livingTarget && livingTarget.isAlive() && !livingTarget.isRemoved()) {
					meteor.lastTargetPos = new Vec3d(livingTarget.getX(), livingTarget.getY(), livingTarget.getZ());
				}
				double fallSpeed = 0.65;
				meteor.currentPos = new Vec3d(meteor.lastTargetPos.x, meteor.currentPos.y - fallSpeed, meteor.lastTargetPos.z);
				Entity displayEntity = meteor.displayUuid != null ? meteor.world.getEntity(meteor.displayUuid) : null;
				boolean impacted = meteor.currentPos.y <= meteor.lastTargetPos.y + 0.4 || meteor.ticksRemaining <= 0;
				if (!impacted) {
					if (displayEntity != null && !displayEntity.isRemoved()) {
						displayEntity.setPosition(meteor.currentPos.x - 0.5, meteor.currentPos.y, meteor.currentPos.z - 0.5);
					}
					meteor.world.spawnParticles(magmaParticle, meteor.currentPos.x, meteor.currentPos.y + 0.5, meteor.currentPos.z, 4, 0.25, 0.15, 0.25, 0.02);
					meteor.world.spawnParticles(ParticleTypes.FLAME, meteor.currentPos.x, meteor.currentPos.y + 0.5, meteor.currentPos.z, 3, 0.2, 0.15, 0.2, 0.02);
					continue;
				}
				PENDING_LUTE_METEORS.remove(meteor);
				if (displayEntity != null && !displayEntity.isRemoved()) {
					displayEntity.discard();
				}
				Vec3d impactPos = meteor.lastTargetPos;
				meteor.world.spawnParticles(ParticleTypes.LAVA, impactPos.x, impactPos.y + 0.5, impactPos.z, 10, 0.4, 0.3, 0.4, 0.05);
				meteor.world.spawnParticles(ParticleTypes.EXPLOSION, impactPos.x, impactPos.y + 0.5, impactPos.z, 1, 0.0, 0.0, 0.0, 0.0);
				meteor.world.playSound(null, impactPos.x, impactPos.y, impactPos.z,
						net.minecraft.sound.SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
						net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 1.2F);
				if (targetEntity instanceof LivingEntity livingTarget && livingTarget.isAlive() && !livingTarget.isRemoved()) {
					Entity attackerEntity = meteor.world.getEntity(meteor.attackerUuid);
					if (attackerEntity instanceof LivingEntity livingAttacker && livingAttacker.isAlive() && !livingAttacker.isRemoved()
							&& isHarmfulEffectAllowed(livingAttacker, livingTarget)) {
						if (meteor.shredSeconds > 0.0F) {
							applyHarmfulEffect(HEAVEN_METEOR_SHRED, livingTarget, livingAttacker, meteor.shredSeconds);
						}
						if (meteor.arcaneDamage > 0.0F) {
							LUTE_PROC_IN_PROGRESS.add(livingAttacker.getUuid());
							try {
								livingTarget.damage(net.spell_power.api.SpellDamageSource.create(SpellSchools.ARCANE, livingAttacker), meteor.arcaneDamage);
							} finally {
								LUTE_PROC_IN_PROGRESS.remove(livingAttacker.getUuid());
							}
						}
					}
				}
			}
		}
	}

	/**
	 * Clears all static runtime cooldowns, tracked projectiles, and world references when a server stops,
	 * preventing cross-world cooldown lockouts and ServerWorld memory leaks in singleplayer.
	 */
	public static void clearServerRuntimeState() {
		MORTAL_REMINDER_BLEED_COOLDOWN_UNTIL.clear();
		ECLIPING_BOW_COOLDOWN_UNTIL.clear();
		INFERNO_HARP_COOLDOWN_UNTIL.clear();
		INFERNO_HARP_EMPOWERED_TICK.clear();
		VENOMINAGA_HARP_COOLDOWN_UNTIL.clear();
		ECLIPING_TRACKED_ARROWS.clear();
		TERMINUS_TRACKED_ARROWS.clear();
		TERMINUS_STACKS.clear();
		TERMINUS_EXPIRES_AT.clear();
		INFERNO_HARP_ATTACK_SPEED_BUFFS.clear();
		DOMINIK_BONUS_ARROWS.clear();
		PENDING_DOMINIK_ARROWS.clear();
		GAUNBOW_COOLDOWN_UNTIL.clear();
		FAFNIR_COOLDOWN_UNTIL.clear();
		LONGINUS_COOLDOWN_UNTIL.clear();
		DINISTER_COOLDOWN_UNTIL.clear();
		CURSE_OF_DEATH_COOLDOWN_UNTIL.clear();
		FROST_HAMMER_COOLDOWN_UNTIL.clear();
		ECLIPSE_COOLDOWN_UNTIL.clear();
		SUNDERED_SKY_COOLDOWN_UNTIL.clear();
		NIGHT_HARVESTER_COOLDOWN_UNTIL.clear();
		CLEAVE_SPLASH_COOLDOWN_UNTIL.clear();
		GALLANT_RAPIER_COOLDOWN_UNTIL.clear();
		DISCIPLINED_RAPIER_COOLDOWN_UNTIL.clear();
		GORE_DRINKER_COOLDOWN_UNTIL.clear();
		STRIPE_BREAKER_COOLDOWN_UNTIL.clear();
		LYRE_OF_BURNING_SUN_HEAL_COOLDOWN_UNTIL.clear();
		LYRE_OF_CHAOS_PROC_COOLDOWN_UNTIL.clear();
		ANUBIS_EXECUTE_COOLDOWN_UNTIL.clear();
		ANUBIS_SILVER_COOLDOWN_UNTIL.clear();
		OSIRIS_STACK_COOLDOWN_UNTIL.clear();
		LUTE_OF_DESTRUCTION_COOLDOWN_UNTIL.clear();
		LUTE_OF_DESTRUCTION_LAST_ROLL_TICK.clear();
		LUTE_OF_DESTRUCTION_PROC_TICK.clear();
		LUTE_OF_HEAVEN_COOLDOWN_UNTIL.clear();
		LUTE_OF_HEAVEN_LAST_ROLL_TICK.clear();
		LUTE_OF_HEAVEN_PROC_TICK.clear();
		BLACKFIRE_TORCH_COOLDOWN_UNTIL.clear();
		BLACKFIRE_TORCH_LAST_ROLL_TICK.clear();
		BLACKFIRE_TORCH_PROC_TICK.clear();
		SERAPHS_HEAL_COOLDOWN_UNTIL.clear();
		SERAPHS_HEAL_LAST_ROLL_TICK.clear();
		SERAPHS_HEAL_PROC_TICK.clear();
		SERAPHS_LIGHTNING_COOLDOWN_UNTIL.clear();
		SERAPHS_LIGHTNING_LAST_ROLL_TICK.clear();
		SERAPHS_LIGHTNING_PROC_TICK.clear();
		BLIZZARD_FROST_COOLDOWN_UNTIL.clear();
		BLIZZARD_FROST_LAST_ROLL_TICK.clear();
		BLIZZARD_FROST_PROC_TICK.clear();
		BLIZZARD_AIR_COOLDOWN_UNTIL.clear();
		BLIZZARD_AIR_LAST_ROLL_TICK.clear();
		BLIZZARD_AIR_PROC_TICK.clear();
		GAIA_EARTH_COOLDOWN_UNTIL.clear();
		GAIA_EARTH_LAST_ROLL_TICK.clear();
		GAIA_EARTH_PROC_TICK.clear();
		GAIA_WATER_COOLDOWN_UNTIL.clear();
		GAIA_WATER_LAST_ROLL_TICK.clear();
		GAIA_WATER_PROC_TICK.clear();
		RADIANT_SHIELD_COOLDOWN_UNTIL.clear();
		WILDFIRE_GENESIS_SHIELD_COOLDOWN_UNTIL.clear();
		CELESTIAL_GUARD_SHIELD_COOLDOWN_UNTIL.clear();
		SERAPH_ACTIVE_SHIELDS.clear();
		PENDING_BLACKFIRE_BURNS.clear();
		LUTE_PROC_IN_PROGRESS.clear();
		HULLBREAKER_HIT_COUNTS.clear();
		ECLIPSE_HIT_COUNTS.clear();
		DISCIPLINED_RAPIER_HIT_COUNTS.clear();
		GNOLL_CLEAVER_HIT_COUNTS.clear();
		BLACK_HOLE_GAUNTLET_HIT_COUNTS.clear();
		GNOLL_CLEAVER_LAST_HIT_TICK.clear();
		ECLIPSE_ACTIVE_SHIELDS.clear();
		HULLBREAKER_SLAM_IN_PROGRESS.clear();
		WEAPON_SPLASH_IN_PROGRESS.clear();
		PENDING_VANILLA_MELEE_CRITS.clear();
		PENDING_LUTE_WIND_CHARGES.clear();
		PENDING_LUTE_METEORS.clear();
	}

	private static boolean tryRollTickProc(
			ServerWorld world,
			UUID attackerUuid,
			long now,
			Map<UUID, Long> cooldownMap,
			Map<UUID, Long> lastRollMap,
			Map<UUID, Long> procTickMap,
			double procChance,
			double cooldownSeconds
	) {
		if (procTickMap.getOrDefault(attackerUuid, -1L) == now) {
			return true;
		}
		long readyAt = cooldownMap.getOrDefault(attackerUuid, 0L);
		double clampedChance = Math.clamp(procChance, 0.0, 1.0);
		if (now < readyAt || clampedChance <= 0.0 || lastRollMap.getOrDefault(attackerUuid, -1L) == now) {
			return false;
		}
		lastRollMap.put(attackerUuid, now);
		if (world.random.nextDouble() >= clampedChance) {
			return false;
		}
		procTickMap.put(attackerUuid, now);
		if (cooldownSeconds > 0.0) {
			cooldownMap.put(attackerUuid, now + Math.max(1L, Math.round(cooldownSeconds * 20.0)));
		}
		return true;
	}

	private static String getDamageTypePath(DamageSource source) {
		return source.getTypeRegistryEntry().getKey()
				.map(k -> k.getValue().getPath())
				.orElse("");
	}

	/**
	 * Applies passives for BlackFire Torch, Seraph's Embrace (damage), Blizzard Rod, and Gaia's Power.
	 */
	public static void onStaffSpellOrSkillDamage(LivingEntity attacker, LivingEntity target, DamageSource source) {
		if (!(attacker.getWorld() instanceof ServerWorld serverWorld) || !attacker.isAlive() || !target.isAlive()) {
			return;
		}
		if (LUTE_PROC_IN_PROGRESS.contains(attacker.getUuid())) {
			return;
		}
		var stack = attacker.getMainHandStack();
		if (stack.isEmpty()) {
			return;
		}
		long now = serverWorld.getTime();
		UUID attackerUuid = attacker.getUuid();
		String typePath = getDamageTypePath(source);

		var blackfireTorch = vao.morerpgitem.item.ModEquipment.BLACKFIRE_TORCH.item();
		if (blackfireTorch != null && stack.isOf(blackfireTorch) && isHarmfulEffectAllowed(attacker, target)) {
			boolean isArcane = typePath.contains("arcane");
			boolean isFire = source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_FIRE) || typePath.contains("fire");
			if ((isArcane || isFire) && tryRollTickProc(
					serverWorld,
					attackerUuid,
					now,
					BLACKFIRE_TORCH_COOLDOWN_UNTIL,
					BLACKFIRE_TORCH_LAST_ROLL_TICK,
					BLACKFIRE_TORCH_PROC_TICK,
					MoreRpgItem.TWEAKS_CONFIG.value.blackfire_torch_proc_chance,
					MoreRpgItem.TWEAKS_CONFIG.value.blackfire_torch_cooldown_seconds
			)) {
				double durationSec = Math.max(1.0, MoreRpgItem.TWEAKS_CONFIG.value.blackfire_torch_burn_duration_seconds);
				int totalSeconds = Math.max(1, (int) Math.round(durationSec));
				double ratio = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.blackfire_torch_power_dps_ratio);
				var school = isFire ? SpellSchools.FIRE : SpellSchools.ARCANE;
				double power = Math.max(0.0, SpellPower.getSpellPower(school, attacker).baseValue());
				float dps = (float) (power * ratio);
				applyHarmfulEffect(BLACKFIRE_BURN, target, attacker, (float) durationSec);
				if (dps > 0.0F) {
					PENDING_BLACKFIRE_BURNS.add(new PendingBlackfireBurn(
							serverWorld, attackerUuid, target.getUuid(), dps, isFire, totalSeconds, now + 20L
					));
				}
				serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getBodyY(0.5), target.getZ(), 10, 0.3, 0.4, 0.3, 0.03);
				serverWorld.spawnParticles(ParticleTypes.WITCH, target.getX(), target.getBodyY(0.5), target.getZ(), 8, 0.3, 0.4, 0.3, 0.02);
			}
			return;
		}

		var seraphsEmbrace = vao.morerpgitem.item.ModEquipment.SERAPHS_EMBRACE.item();
		if (seraphsEmbrace != null && stack.isOf(seraphsEmbrace) && isHarmfulEffectAllowed(attacker, target)) {
			if (tryRollTickProc(
					serverWorld,
					attackerUuid,
					now,
					SERAPHS_LIGHTNING_COOLDOWN_UNTIL,
					SERAPHS_LIGHTNING_LAST_ROLL_TICK,
					SERAPHS_LIGHTNING_PROC_TICK,
					MoreRpgItem.TWEAKS_CONFIG.value.seraphs_embrace_lightning_proc_chance,
					MoreRpgItem.TWEAKS_CONFIG.value.seraphs_embrace_lightning_cooldown_seconds
			)) {
				double lightningPower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.LIGHTNING, attacker).baseValue());
				double pctPerPower = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.seraphs_embrace_lightning_max_hp_per_power_percent);
				double maxHpFraction = Math.clamp((lightningPower * pctPerPower) / 100.0, 0.0, 1.0);
				float boltDmg = (float) (target.getMaxHealth() * maxHpFraction);
				var bolt = net.minecraft.entity.EntityType.LIGHTNING_BOLT.create(serverWorld);
				if (bolt != null) {
					bolt.refreshPositionAfterTeleport(target.getX(), target.getY(), target.getZ());
					bolt.setCosmetic(true);
					serverWorld.spawnEntity(bolt);
				}
				if (boltDmg > 0.0F) {
					LUTE_PROC_IN_PROGRESS.add(attackerUuid);
					try {
						target.damage(SpellDamageSource.create(SpellSchools.LIGHTNING, attacker), boltDmg);
					} finally {
						LUTE_PROC_IN_PROGRESS.remove(attackerUuid);
					}
				}
			}
			return;
		}

		var blizzardRod = vao.morerpgitem.item.ModEquipment.BLIZZARD_ROD.item();
		if (blizzardRod != null && stack.isOf(blizzardRod) && isHarmfulEffectAllowed(attacker, target)) {
			boolean isFrost = source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_FREEZING) || typePath.contains("frost");
			boolean isAir = typePath.contains("air") || typePath.contains("wind");
			if (isFrost && tryRollTickProc(
					serverWorld,
					attackerUuid,
					now,
					BLIZZARD_FROST_COOLDOWN_UNTIL,
					BLIZZARD_FROST_LAST_ROLL_TICK,
					BLIZZARD_FROST_PROC_TICK,
					MoreRpgItem.TWEAKS_CONFIG.value.blizzard_rod_frost_proc_chance,
					MoreRpgItem.TWEAKS_CONFIG.value.blizzard_rod_frost_cooldown_seconds
			)) {
				double slowSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.blizzard_rod_frost_slow_duration_seconds);
				if (slowSec > 0.0) {
					target.addStatusEffect(new StatusEffectInstance(
							net.minecraft.entity.effect.StatusEffects.SLOWNESS,
							Math.max(1, (int) Math.round(slowSec * 20.0)),
							2
					), attacker);
				}
				double frostPower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.FROST, attacker).baseValue());
				float bonusDmg = (float) (frostPower * Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.blizzard_rod_frost_bonus_ratio));
				serverWorld.spawnParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getBodyY(0.5), target.getZ(), 14, 0.35, 0.4, 0.35, 0.04);
				if (bonusDmg > 0.0F) {
					LUTE_PROC_IN_PROGRESS.add(attackerUuid);
					try {
						target.damage(SpellDamageSource.create(SpellSchools.FROST, attacker), bonusDmg);
					} finally {
						LUTE_PROC_IN_PROGRESS.remove(attackerUuid);
					}
				}
			}
			if (isAir && tryRollTickProc(
					serverWorld,
					attackerUuid,
					now,
					BLIZZARD_AIR_COOLDOWN_UNTIL,
					BLIZZARD_AIR_LAST_ROLL_TICK,
					BLIZZARD_AIR_PROC_TICK,
					MoreRpgItem.TWEAKS_CONFIG.value.blizzard_rod_air_proc_chance,
					MoreRpgItem.TWEAKS_CONFIG.value.blizzard_rod_air_cooldown_seconds
			)) {
				float critSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.blizzard_rod_air_crit_duration_seconds);
				if (critSec > 0.0F) {
					applyBeneficialEffect(BLIZZARD_WIND_CRIT, attacker, attacker, critSec);
				}
				double fatigueSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.blizzard_rod_air_fatigue_duration_seconds);
				if (fatigueSec > 0.0) {
					target.addStatusEffect(new StatusEffectInstance(
							net.minecraft.entity.effect.StatusEffects.MINING_FATIGUE,
							Math.max(1, (int) Math.round(fatigueSec * 20.0)),
							2
					), attacker);
				}
				// Knock target ~5 blocks upward
				var vel = target.getVelocity();
				target.setVelocity(vel.x, Math.max(vel.y, 1.02), vel.z);
				target.velocityModified = true;
				serverWorld.spawnParticles(ParticleTypes.CLOUD, target.getX(), target.getY() + 0.3, target.getZ(), 12, 0.3, 0.2, 0.3, 0.06);
			}
			return;
		}

		var gaiaPower = vao.morerpgitem.item.ModEquipment.GAIA_POWER.item();
		if (gaiaPower != null && stack.isOf(gaiaPower) && isHarmfulEffectAllowed(attacker, target)) {
			boolean isEarth = typePath.contains("earth") || typePath.contains("terra");
			boolean isWater = typePath.contains("water") || typePath.contains("aqua");
			if (isEarth && tryRollTickProc(
					serverWorld,
					attackerUuid,
					now,
					GAIA_EARTH_COOLDOWN_UNTIL,
					GAIA_EARTH_LAST_ROLL_TICK,
					GAIA_EARTH_PROC_TICK,
					MoreRpgItem.TWEAKS_CONFIG.value.gaia_power_earth_proc_chance,
					MoreRpgItem.TWEAKS_CONFIG.value.gaia_power_earth_cooldown_seconds
			)) {
				double durSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.gaia_power_earth_duration_seconds);
				if (durSec > 0.0) {
					target.addStatusEffect(new StatusEffectInstance(
							net.minecraft.entity.effect.StatusEffects.POISON,
							Math.max(1, (int) Math.round(durSec * 20.0)),
							2
					), attacker);
					applyHarmfulEffect(SOFTEN, target, attacker, (float) durSec);
				}
				serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getBodyY(0.5), target.getZ(), 10, 0.35, 0.4, 0.35, 0.04);
			}
			if (isWater && tryRollTickProc(
					serverWorld,
					attackerUuid,
					now,
					GAIA_WATER_COOLDOWN_UNTIL,
					GAIA_WATER_LAST_ROLL_TICK,
					GAIA_WATER_PROC_TICK,
					MoreRpgItem.TWEAKS_CONFIG.value.gaia_power_water_proc_chance,
					MoreRpgItem.TWEAKS_CONFIG.value.gaia_power_water_cooldown_seconds
			)) {
				float durSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.gaia_power_water_duration_seconds);
				if (durSec > 0.0F) {
					applyBeneficialEffect(GAIA_WATER_HASTE, attacker, attacker, durSec);
					target.addStatusEffect(new StatusEffectInstance(
							net.minecraft.entity.effect.StatusEffects.WEAKNESS,
							Math.max(1, (int) Math.round(durSec * 20.0)),
							2
					), attacker);
				}
				double dx = attacker.getX() - target.getX();
				double dz = attacker.getZ() - target.getZ();
				target.takeKnockback(1.15, dx, dz);
				serverWorld.spawnParticles(ParticleTypes.SPLASH, target.getX(), target.getBodyY(0.5), target.getZ(), 14, 0.35, 0.4, 0.35, 0.08);
			}
		}
	}

	/**
	 * Applies Seraph's Embrace healing passive: 20% chance on healing an ally to grant (10% Healing Power) Absorption hearts (30s CD).
	 */
	public static void onSeraphEmbraceSpellHeal(LivingEntity healer, LivingEntity ally) {
		if (!(healer.getWorld() instanceof ServerWorld serverWorld) || !healer.isAlive() || !ally.isAlive()) {
			return;
		}
		if (healer == ally) {
			return;
		}
		var seraphsEmbrace = vao.morerpgitem.item.ModEquipment.SERAPHS_EMBRACE.item();
		if (seraphsEmbrace == null || !isHoldingWeapon(healer, seraphsEmbrace)) {
			return;
		}
		long now = serverWorld.getTime();
		if (!tryRollTickProc(
				serverWorld,
				healer.getUuid(),
				now,
				SERAPHS_HEAL_COOLDOWN_UNTIL,
				SERAPHS_HEAL_LAST_ROLL_TICK,
				SERAPHS_HEAL_PROC_TICK,
				MoreRpgItem.TWEAKS_CONFIG.value.seraphs_embrace_heal_proc_chance,
				MoreRpgItem.TWEAKS_CONFIG.value.seraphs_embrace_heal_cooldown_seconds
		)) {
			return;
		}
		double healingPower = Math.max(0.0, SpellPower.getSpellPower(SpellSchools.HEALING, healer).baseValue());
		float absorption = (float) (healingPower * Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.seraphs_embrace_absorption_healing_ratio));
		double durationSec = Math.max(1.0, MoreRpgItem.TWEAKS_CONFIG.value.seraphs_embrace_absorption_duration_seconds);
		if (absorption > 0.0F) {
			clearSeraphShield(ally);
			setTemporaryAttributeModifier(
					ally,
					EntityAttributes.GENERIC_MAX_ABSORPTION,
					SERAPH_MAX_ABSORPTION_MODIFIER_ID,
					absorption,
					EntityAttributeModifier.Operation.ADD_VALUE,
					true
			);
			ally.setAbsorptionAmount(Math.min(ally.getMaxAbsorption(), ally.getAbsorptionAmount() + absorption));
			int durationTicks = Math.max(1, (int) Math.round(durationSec * 20.0));
			applyBeneficialEffect(SERAPHS_AEGIS, ally, healer, (float) durationSec);
			SERAPH_ACTIVE_SHIELDS.put(ally.getUuid(), new ActiveSeraphShield(serverWorld, now + durationTicks, absorption));
			serverWorld.spawnParticles(ParticleTypes.HEART, ally.getX(), ally.getBodyY(0.8), ally.getZ(), 6, 0.3, 0.3, 0.3, 0.02);
		}
	}

	private static void clearSeraphShield(LivingEntity entity) {
		ActiveSeraphShield previous = SERAPH_ACTIVE_SHIELDS.remove(entity.getUuid());
		if (previous != null) {
			entity.setAbsorptionAmount(Math.max(0.0F, entity.getAbsorptionAmount() - previous.bonusAbsorption()));
		}
		setTemporaryAttributeModifier(
				entity,
				EntityAttributes.GENERIC_MAX_ABSORPTION,
				SERAPH_MAX_ABSORPTION_MODIFIER_ID,
				0.0,
				EntityAttributeModifier.Operation.ADD_VALUE,
				false
		);
		entity.setAbsorptionAmount(Math.min(entity.getAbsorptionAmount(), entity.getMaxAbsorption()));
	}

	private static void tickSeraphActiveShields() {
		if (SERAPH_ACTIVE_SHIELDS.isEmpty()) {
			return;
		}
		for (var entry : List.copyOf(SERAPH_ACTIVE_SHIELDS.entrySet())) {
			UUID uuid = entry.getKey();
			ActiveSeraphShield shield = entry.getValue();
			Entity entity = shield.world().getEntity(uuid);
			if (!(entity instanceof LivingEntity living) || !living.isAlive() || shield.world().getTime() >= shield.expireTick()) {
				if (entity instanceof LivingEntity living) {
					clearSeraphShield(living);
				} else {
					SERAPH_ACTIVE_SHIELDS.remove(uuid);
				}
			}
		}
	}

	private static void tickPendingBlackfireBurns() {
		if (PENDING_BLACKFIRE_BURNS.isEmpty()) {
			return;
		}
		for (PendingBlackfireBurn burn : PENDING_BLACKFIRE_BURNS) {
			long now = burn.world.getTime();
			if (now < burn.nextTickAt) {
				continue;
			}
			Entity targetEntity = burn.world.getEntity(burn.targetUuid);
			if (!(targetEntity instanceof LivingEntity livingTarget) || !livingTarget.isAlive() || livingTarget.isRemoved()) {
				PENDING_BLACKFIRE_BURNS.remove(burn);
				continue;
			}
			Entity attackerEntity = burn.world.getEntity(burn.attackerUuid);
			if (attackerEntity instanceof LivingEntity livingAttacker && livingAttacker.isAlive() && !livingAttacker.isRemoved()
					&& isHarmfulEffectAllowed(livingAttacker, livingTarget)) {
				var school = burn.isFire ? SpellSchools.FIRE : SpellSchools.ARCANE;
				LUTE_PROC_IN_PROGRESS.add(livingAttacker.getUuid());
				try {
					livingTarget.damage(SpellDamageSource.create(school, livingAttacker), burn.damagePerSecond);
				} finally {
					LUTE_PROC_IN_PROGRESS.remove(livingAttacker.getUuid());
				}
				burn.world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, livingTarget.getX(), livingTarget.getBodyY(0.5), livingTarget.getZ(), 4, 0.25, 0.3, 0.25, 0.02);
			}
			burn.remainingSeconds--;
			burn.nextTickAt = now + 20L;
			if (burn.remainingSeconds <= 0) {
				PENDING_BLACKFIRE_BURNS.remove(burn);
			}
		}
	}

	/**
	 * Handles shield-block passives for Radiant, WildFire Genesis, and Celestial Guard.
	 */
	public static void onShieldBlock(LivingEntity defender, net.minecraft.item.ItemStack activeShield, DamageSource source) {
		if (!(defender.getWorld() instanceof ServerWorld serverWorld)
				|| !defender.isAlive()
				|| activeShield == null
				|| activeShield.isEmpty()) {
			return;
		}
		long now = serverWorld.getTime();
		UUID defenderUuid = defender.getUuid();

		var radiantItem = vao.morerpgitem.item.ModEquipment.RADIANT_SHIELD.item();
		if (radiantItem != null && activeShield.isOf(radiantItem)) {
			long readyAt = RADIANT_SHIELD_COOLDOWN_UNTIL.getOrDefault(defenderUuid, 0L);
			double chance = Math.clamp(MoreRpgItem.TWEAKS_CONFIG.value.radiant_shield_block_proc_chance, 0.0, 1.0);
			if (now >= readyAt && chance > 0.0 && serverWorld.random.nextDouble() < chance) {
				double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.radiant_shield_cooldown_seconds);
				if (cdSec > 0.0) {
					RADIANT_SHIELD_COOLDOWN_UNTIL.put(defenderUuid, now + Math.max(1L, Math.round(cdSec * 20.0)));
				}
				float durSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.radiant_shield_duration_seconds);
				double radius = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.radiant_shield_radius_blocks);
				if (source != null
						&& source.getAttacker() instanceof LivingEntity attacker
						&& attacker.isAlive()
						&& attacker != defender
						&& isHarmfulEffectAllowed(defender, attacker)) {
					applyHarmfulEffect(RADIANT_SLOW_ATK, attacker, defender, durSec);
				}
				for (LivingEntity ally : ModSpells.collectHelpfulTargets(serverWorld, defender, radius, radius)) {
					applyBeneficialEffect(RADIANT_VITALITY, ally, defender, durSec);
				}
				spawnHarpAuraParticles(serverWorld, defender, radius, ParticleTypes.END_ROD, ParticleTypes.HEART);
			}
			return;
		}

		var wildfireItem = vao.morerpgitem.item.ModEquipment.WILDFIRE_GENESIS_SHIELD.item();
		if (wildfireItem != null && activeShield.isOf(wildfireItem)) {
			long readyAt = WILDFIRE_GENESIS_SHIELD_COOLDOWN_UNTIL.getOrDefault(defenderUuid, 0L);
			double chance = Math.clamp(MoreRpgItem.TWEAKS_CONFIG.value.wildfire_genesis_shield_block_proc_chance, 0.0, 1.0);
			if (now >= readyAt && chance > 0.0 && serverWorld.random.nextDouble() < chance) {
				double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.wildfire_genesis_shield_cooldown_seconds);
				if (cdSec > 0.0) {
					WILDFIRE_GENESIS_SHIELD_COOLDOWN_UNTIL.put(defenderUuid, now + Math.max(1L, Math.round(cdSec * 20.0)));
				}
				float durSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.wildfire_genesis_shield_duration_seconds);
				int durTicks = Math.max(1, Math.round(durSec * 20.0F));
				double radius = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.wildfire_genesis_shield_radius_blocks);
				for (LivingEntity ally : ModSpells.collectHelpfulTargets(serverWorld, defender, radius, radius)) {
					ally.addStatusEffect(new StatusEffectInstance(
							net.minecraft.entity.effect.StatusEffects.STRENGTH,
							durTicks,
							1,
							false,
							true,
							true
					), defender);
				}
				if (source != null
						&& source.getAttacker() instanceof LivingEntity attacker
						&& attacker.isAlive()
						&& attacker != defender
						&& isHarmfulEffectAllowed(defender, attacker)) {
					applyHarmfulEffect(INCINERATE, attacker, defender, durSec);
				}
				spawnHarpAuraParticles(serverWorld, defender, radius, ParticleTypes.FLAME, ParticleTypes.SOUL_FIRE_FLAME);
			}
			return;
		}

		var celestialItem = vao.morerpgitem.item.ModEquipment.CELESTIAL_GUARD_SHIELD.item();
		if (celestialItem != null && activeShield.isOf(celestialItem)) {
			long readyAt = CELESTIAL_GUARD_SHIELD_COOLDOWN_UNTIL.getOrDefault(defenderUuid, 0L);
			double chance = Math.clamp(MoreRpgItem.TWEAKS_CONFIG.value.celestial_guard_shield_block_proc_chance, 0.0, 1.0);
			if (now >= readyAt && chance > 0.0 && serverWorld.random.nextDouble() < chance) {
				double cdSec = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.celestial_guard_shield_cooldown_seconds);
				if (cdSec > 0.0) {
					CELESTIAL_GUARD_SHIELD_COOLDOWN_UNTIL.put(defenderUuid, now + Math.max(1L, Math.round(cdSec * 20.0)));
				}
				float durSec = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.celestial_guard_shield_duration_seconds);
				double radius = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.celestial_guard_shield_radius_blocks);
				for (LivingEntity ally : ModSpells.collectHelpfulTargets(serverWorld, defender, radius, radius)) {
					applyBeneficialEffect(CELESTIAL_BULWARK, ally, defender, durSec);
				}
				spawnHarpAuraParticles(serverWorld, defender, radius, ParticleTypes.ELECTRIC_SPARK, ParticleTypes.ENCHANT);
			}
		}
	}

	/**
	 * Synchronizes dynamic held-weapon passives and expires timed weapon shields/counters for all online players.
	 */
	public static void tickServerWeaponPassives(MinecraftServer server) {
		tickTrackedRangedArrows(server);
		tickPendingLuteProjectiles();
		tickPendingBlackfireBurns();
		tickSeraphActiveShields();
		for (var entry : List.copyOf(INFERNO_HARP_ATTACK_SPEED_BUFFS.entrySet())) {
			UUID entityId = entry.getKey();
			TimedAttackSpeedBuff buff = entry.getValue();
			Entity entity = buff.world().getEntity(entityId);
			if (!(entity instanceof LivingEntity living) || !living.isAlive() || buff.world().getTime() >= buff.expireTick()) {
				INFERNO_HARP_ATTACK_SPEED_BUFFS.remove(entityId);
				if (entity instanceof LivingEntity living) {
					setTemporaryAttributeModifier(
							living,
							EntityAttributes.GENERIC_ATTACK_SPEED,
							INFERNO_HARP_ATTACK_SPEED_MODIFIER_ID,
							0.0,
							EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE,
							false
					);
				}
			}
		}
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
