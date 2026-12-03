package vao.morerpgitem.item;

import com.mrpg_lib.compat.spell_engine.MrpgLibSpells;
import com.mrpg_lib.compat.spell_power.MoreSpellSchools;
import com.mrpg_lib.entity.attribute.MRPGCEntityAttributes;
import net.fabric_extras.ranged_weapon.api.RangedConfig;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Items;
import net.minecraft.item.ToolMaterials;
import net.minecraft.recipe.Ingredient;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.spell_engine.api.spell.container.SpellContainers;
import net.spell_engine.rpg_series.config.AttributeModifier;
import net.spell_engine.rpg_series.config.ConfigFile;
import net.spell_engine.rpg_series.config.WeaponConfig;
import net.spell_engine.rpg_series.datagen.WeaponSkills;
import net.spell_engine.rpg_series.item.Armor;
import net.spell_engine.rpg_series.item.Equipment;
import net.spell_engine.rpg_series.item.RangedWeapon;
import net.spell_engine.rpg_series.item.Shield;
import net.spell_engine.rpg_series.item.Shields;
import net.spell_engine.rpg_series.item.Weapon;
import net.spell_power.api.SpellPowerMechanics;
import net.spell_power.api.SpellSchools;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.config.RangedWeaponsConfig;
import vao.morerpgitem.effect.ModAttributes;
import vao.morerpgitem.effect.ModEffects;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry of RPG Series weapons and armor sets configured via {@code equipment_v1.json}.
 */
public class ModEquipment {
	public static final List<Weapon.Entry> WEAPONS = new ArrayList<>();
	public static final List<RangedWeapon.Entry> RANGED_WEAPONS = new ArrayList<>();
	public static final List<Shield.Entry> SHIELDS = new ArrayList<>();
	public static final List<Armor.Entry> ARMOR_SETS = new ArrayList<>();
	private static final Map<Identifier, String> SHIELD_PASSIVE_KEYS = new LinkedHashMap<>();
	public static final Map<Identifier, Map<String, Object>> BETTER_COMBAT_ATTRIBUTE_OVERRIDES = new LinkedHashMap<>();

	public static final Weapon.Entry FAFNIR_RED_SWORD = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"fafnir_red_sword",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					ModMeleeWeaponItem::new,
					new WeaponConfig(8.0F, -2.4F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.SWORD
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.SWIFT_STRIKES.id()))
					.translatedName("Fafnir Red Sword")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry LONGINUS_GLAIVE = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"longinus_glaive",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.LONGINUS_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(11.0F, -2.6F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									3.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.GLAIVE
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.THRUST.id()))
					.translatedName("Longinus Glaive")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry THE_DINISTER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"the_dinister",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.DINISTER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(13.0F, -3.0F)
							.add(new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR_TOUGHNESS.getIdAsString(),
									1.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.5F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.CLAYMORE
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.FLURRY.id()))
					.translatedName("The Dinister")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry RANK_BREAKER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"rank_breaker",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.RANK_BREAKER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(9.0F, -2.8F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									3.5F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.SPEAR
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.IMPALE.id()))
					.translatedName("Rank Breaker")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry CLAVE_SANTI = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"clave_santi",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.CLAVE_SANTI_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(7.0F, -2.2F)
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_CHANCE_ATTR,
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_DAMAGE_ATTR,
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)),
					Equipment.WeaponType.CLAYMORE
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.SWIFT_STRIKES.id()))
					.translatedName("Clave Santi")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry CURSE_OF_DEATH = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"curse_of_death",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.CURSE_OF_DEATH_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(6.5F, -2.0F)
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									1.5F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_CHANCE_ATTR,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)),
					Equipment.WeaponType.DAGGER
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.FAN_OF_KNIVES.id()))
					.translatedName("Curse of Death")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry FROST_HAMMER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"frost_hammer",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.FROST_HAMMER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(17.0F, -3.2F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.5F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.HAMMER
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.GROUND_SLAM.id()))
					.translatedName("Frost Hammer")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry HULLBREAKER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"hullbreaker",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.HULLBREAKER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(15.0F, -3.2F)
							.add(new AttributeModifier(
									EntityAttributes.GENERIC_MAX_HEALTH.getIdAsString(),
									2.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.5F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.HAMMER
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.GROUND_SLAM.id()))
					.translatedName("HullBreaker")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry ECLIPSE = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"eclipse",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.ECLIPSE_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(12.0F, -3.0F)
							.add(new AttributeModifier(
									SpellPowerMechanics.HASTE.id.toString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.5F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.CLAYMORE
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.FLURRY.id()))
					.translatedName("Eclipse")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry PHANTOM_DANCER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"phantom_dancer",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.PHANTOM_DANCER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(6.0F, -1.8F)
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									1.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_DAMAGE_ATTR,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)),
					Equipment.WeaponType.DAGGER
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.FAN_OF_KNIVES.id()))
					.translatedName("Phantom Dancer")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry SUNDERED_SKY = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"sundered_sky",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.SUNDERED_SKY_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(9.0F, -2.8F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									3.5F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.SPEAR
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.IMPALE.id()))
					.translatedName("Sundered Sky")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry UMBRAL_GLAIVE = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"umbral_glaive",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.UMBRAL_GLAIVE_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(11.0F, -2.6F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									3.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.GLAIVE
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.THRUST.id()))
					.translatedName("Umbral Glaive")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry DEATH_SICKLE = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"death_sickle",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.DEATH_SICKLE_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(7.0F, -2.0F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									1.75F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.SICKLE
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.SWIPE.id()))
					.translatedName("Death Sickle")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry ESSENCE_REAVER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"essence_reaver",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.ESSENCE_REAVER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(7.0F, -2.0F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									1.75F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.SICKLE
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.SWIPE.id()))
					.translatedName("Essence Reaver")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry NIGHT_HARVESTER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"night_harvester",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.NIGHT_HARVESTER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(13.0F, -3.0F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.SWORD
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.CLEAVE.id()))
					.translatedName("Night Harvester")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry TIAMAT = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"tiamat",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.TIAMAT_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(13.0F, -3.0F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.SWORD
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.CLEAVE.id()))
					.translatedName("Tiamat")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry GALLANT_RAPIER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"gallant_rapier",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.GALLANT_RAPIER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(7.0F, -2.0F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.25F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.SWORD
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(MrpgLibSpells.puncture.id()))
					.translatedName("Gallant Rapier")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry DISCIPLINED_RAPIER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"disciplined_rapier",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.DISCIPLINED_RAPIER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(7.0F, -2.0F).add(
							new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.25F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					),
					Equipment.WeaponType.SWORD
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(MrpgLibSpells.puncture.id()))
					.translatedName("Disciplined Rapier")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry GORE_DRINKER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"gore_drinker",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.GORE_DRINKER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(11.0F, -2.7F)
							.add(new AttributeModifier(
									MRPGCEntityAttributes.LIFESTEAL_MODIFIER.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									1.8F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.MACE
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.SMASH.id()))
					.translatedName("Gore Drinker")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry STRIPE_BREAKER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"stripe_breaker",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.STRIPE_BREAKER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(12.0F, -2.8F)
							.add(new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									1.8F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.MACE
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.SMASH.id()))
					.translatedName("Stripe Breaker")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry GNOLL_CLEAVER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"gnoll_cleaver",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.GNOLL_CLEAVER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(15.0F, -3.1F)
							.add(new AttributeModifier(
									MRPGCEntityAttributes.RAGE_MODIFIER.getIdAsString(),
									0.12F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.1F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.SWORD
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(MrpgLibSpells.decapitate.id()))
					.translatedName("Gnoll Cleaver")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry HYOGA_EDGE = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"hyoga_edge",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.HYOGA_EDGE_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(15.0F, -3.1F)
							.add(new AttributeModifier(
									MRPGCEntityAttributes.RAGE_MODIFIER.getIdAsString(),
									0.12F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.1F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.SWORD
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(MrpgLibSpells.decapitate.id()))
					.translatedName("Hyoga Edge")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry BLACK_CLEAVER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"black_cleaver",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.BLACK_CLEAVER_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(13.0F, -2.8F)
							.add(new AttributeModifier(
									ModEffects.ESA_RECOUP_ATTR,
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.DOUBLE_AXE
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.WHIRLWIND.id()))
					.translatedName("Black Cleaver")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry RAVENOUS_HYDRA = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"ravenous_hydra",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.RAVENOUS_HYDRA_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(13.0F, -2.8F)
							.add(new AttributeModifier(
									MRPGCEntityAttributes.LIFESTEAL_MODIFIER.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									2.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.DOUBLE_AXE
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(WeaponSkills.WHIRLWIND.id()))
					.translatedName("Ravenous Hydra")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry BLACK_HOLE_GAUNTLET = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"black_hole_gauntlet",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.BLACK_HOLE_GAUNTLET_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(7.0F, -2.2F)
							.add(new AttributeModifier(
									SpellSchools.ARCANE.attributeEntry.getIdAsString(),
									6.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									1.75F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.SWORD
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(MrpgLibSpells.burstcrack.id()))
					.translatedName("Black Hole Gauntlet")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry DEVIL_HANDSHAKE = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"devil_handshake",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.DEVIL_HANDSHAKE_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(7.0F, -2.2F)
							.add(new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_CHANCE_ATTR,
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE.getIdAsString(),
									1.75F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.SWORD
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(MrpgLibSpells.burstcrack.id()))
					.translatedName("Devil Handshake")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry LYRE_OF_BURNING_SUN = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"lyre_of_burning_sun",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.GOLD_BLOCK)),
					(material, settings) -> new ModStaffItem(material, settings, ModStaffItem.LYRE_OF_BURNING_SUN_PASSIVE_KEY),
					new WeaponConfig(4.0F, -2.2F)
							.add(new AttributeModifier(
									SpellSchools.ARCANE.attributeEntry.getIdAsString(),
									5.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									SpellSchools.HEALING.attributeEntry.getIdAsString(),
									8.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.HEALING_STAFF
			)
					.spellContainer(SpellContainers.forMagicWeapon())
					.withSpellChoices("morerpgitem:weapon/lyre_of_burning_sun")
					.translatedName("Lyre of Burning Sun")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry LYRE_OF_CHAOS = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"lyre_of_chaos",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.AMETHYST_SHARD)),
					(material, settings) -> new ModStaffItem(material, settings, ModStaffItem.LYRE_OF_CHAOS_PASSIVE_KEY),
					new WeaponConfig(4.0F, -2.2F)
							.add(new AttributeModifier(
									SpellSchools.ARCANE.attributeEntry.getIdAsString(),
									5.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									SpellSchools.HEALING.attributeEntry.getIdAsString(),
									8.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.HEALING_STAFF
			)
					.spellContainer(SpellContainers.forMagicWeapon())
					.withSpellChoices("morerpgitem:weapon/lyre_of_chaos")
					.translatedName("Lyre of Chaos")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry ANUBIS_SWORD = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"anubis_sword",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.ANUBIS_SWORD_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(9.0F, -2.4F)
							.add(new AttributeModifier(
									ModEffects.WITCHER_SIGN_INTENSITY_ATTR,
									10.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									ModEffects.WITCHER_ADRENALINE_MODIFIER_ATTR,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									ModAttributes.ARMOR_PENETRATION_ID.toString(),
									6.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.SWORD
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(Identifier.of("witcher_rpg", "defensive_witcher_mechanics")))
					.translatedName("Anubis")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry OSIRIS_SWORD = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"osiris_sword",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.NETHERITE_INGOT)),
					(material, settings) -> new ModMeleeWeaponItem(
							material,
							settings,
							ModMeleeWeaponItem.OSIRIS_SWORD_PASSIVE_TRANSLATION_KEY
					),
					new WeaponConfig(9.0F, -2.4F)
							.add(new AttributeModifier(
									ModEffects.WITCHER_ADRENALINE_MODIFIER_ATTR,
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							))
							.add(new AttributeModifier(
									ModEffects.WITCHER_SIGN_INTENSITY_ATTR,
									5.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									ModAttributes.ARMOR_PENETRATION_PERCENTAGE_ID.toString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)),
					Equipment.WeaponType.SWORD
			)
					.spellContainer(SpellContainers.forMeleeWeapon().withSpellId(Identifier.of("witcher_rpg", "defensive_witcher_mechanics")))
					.translatedName("Osiris")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry LUTE_OF_DESTRUCTION = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"lute_of_destruction",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.BLAZE_ROD)),
					(material, settings) -> new ModStaffItem(material, settings, ModStaffItem.LUTE_OF_DESTRUCTION_PASSIVE_KEY),
					new WeaponConfig(11.0F, -3.0F)
							.add(new AttributeModifier(
									SpellSchools.ARCANE.attributeEntry.getIdAsString(),
									6.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									SpellSchools.HEALING.attributeEntry.getIdAsString(),
									6.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.HEALING_STAFF
			)
					.spellContainer(SpellContainers.forMagicWeapon())
					.withSpellChoices("morerpgitem:weapon/lute_of_destruction")
					.translatedName("Lute of Destruction")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry LUTE_OF_HEAVEN = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"lute_of_heaven",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.GOLD_INGOT)),
					(material, settings) -> new ModStaffItem(material, settings, ModStaffItem.LUTE_OF_HEAVEN_PASSIVE_KEY),
					new WeaponConfig(11.0F, -3.0F)
							.add(new AttributeModifier(
									SpellSchools.ARCANE.attributeEntry.getIdAsString(),
									6.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									SpellSchools.HEALING.attributeEntry.getIdAsString(),
									6.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.HEALING_STAFF
			)
					.spellContainer(SpellContainers.forMagicWeapon())
					.withSpellChoices("morerpgitem:weapon/lute_of_heaven")
					.translatedName("Lute of Heaven")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry BLACKFIRE_TORCH = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"blackfire_torch",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.BLAZE_ROD)),
					(material, settings) -> new ModStaffItem(material, settings, ModStaffItem.BLACKFIRE_TORCH_PASSIVE_KEY),
					new WeaponConfig(5.0F, -3.0F)
							.add(new AttributeModifier(
									SpellSchools.ARCANE.attributeEntry.getIdAsString(),
									10.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									SpellSchools.FIRE.attributeEntry.getIdAsString(),
									10.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									SpellSchools.SOUL.attributeEntry.getIdAsString(),
									10.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.DAMAGE_STAFF
			)
					.spellContainer(SpellContainers.forMagicWeapon())
					.withSpellChoices("morerpgitem:weapon/blackfire_torch")
					.translatedName("BlackFire Torch")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry SERAPHS_EMBRACE = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"seraphs_embrace",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.GOLD_INGOT)),
					(material, settings) -> new ModStaffItem(material, settings, ModStaffItem.SERAPHS_EMBRACE_PASSIVE_KEY),
					new WeaponConfig(5.0F, -3.0F)
							.add(new AttributeModifier(
									SpellSchools.HEALING.attributeEntry.getIdAsString(),
									10.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									SpellSchools.LIGHTNING.attributeEntry.getIdAsString(),
									10.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.HEALING_STAFF
			)
					.spellContainer(SpellContainers.forMagicWeapon().withSpellId(Identifier.of("paladins", "holy_shock")))
					.translatedName("Seraph's Embrace")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry BLIZZARD_ROD = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"blizzard_rod",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.BLUE_ICE)),
					(material, settings) -> new ModStaffItem(material, settings, ModStaffItem.BLIZZARD_ROD_PASSIVE_KEY),
					new WeaponConfig(5.0F, -3.0F)
							.add(new AttributeModifier(
									SpellSchools.FROST.attributeEntry.getIdAsString(),
									10.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									MoreSpellSchools.AIR.attributeEntry.getIdAsString(),
									10.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.DAMAGE_STAFF
			)
					.spellContainer(SpellContainers.forMagicWeapon())
					.withSpellChoices("morerpgitem:weapon/blizzard_rod")
					.translatedName("Blizzard Rod")
					.loot(Equipment.LootProperties.of(5))
	);

	public static final Weapon.Entry GAIA_POWER = addWeapon(
			new Weapon.Entry(
					MoreRpgItem.MOD_ID,
					"gaia_power",
					Weapon.CustomMaterial.matching(ToolMaterials.NETHERITE, () -> Ingredient.ofItems(Items.EMERALD)),
					(material, settings) -> new ModStaffItem(material, settings, ModStaffItem.GAIA_POWER_PASSIVE_KEY),
					new WeaponConfig(5.0F, -3.0F)
							.add(new AttributeModifier(
									MoreSpellSchools.EARTH.attributeEntry.getIdAsString(),
									10.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									MoreSpellSchools.WATER.attributeEntry.getIdAsString(),
									10.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							))
							.add(new AttributeModifier(
									MoreSpellSchools.NATURE.attributeEntry.getIdAsString(),
									10.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)),
					Equipment.WeaponType.DAMAGE_STAFF
			)
					.spellContainer(SpellContainers.forMagicWeapon())
					.withSpellChoices("morerpgitem:weapon/gaia_power")
					.translatedName("Gaia's Power")
					.loot(Equipment.LootProperties.of(5))
	);

	static {
		FAFNIR_RED_SWORD.rarity = Rarity.EPIC;
		FAFNIR_RED_SWORD.weaponAttributesPreset = "bettercombat:sword";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				FAFNIR_RED_SWORD.id(),
				Map.of("two_handed", false, "attack_range", 5.0, "range_bonus", 0.0)
		);

		LONGINUS_GLAIVE.rarity = Rarity.EPIC;
		LONGINUS_GLAIVE.weaponAttributesPreset = "bettercombat:glaive";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				LONGINUS_GLAIVE.id(),
				Map.of("two_handed", true, "attack_range", 6.0, "range_bonus", 0.0)
		);

		THE_DINISTER.rarity = Rarity.EPIC;
		THE_DINISTER.weaponAttributesPreset = "bettercombat:claymore";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				THE_DINISTER.id(),
				Map.of("two_handed", true, "attack_range", 5.5, "range_bonus", 0.0)
		);

		RANK_BREAKER.rarity = Rarity.EPIC;
		RANK_BREAKER.weaponAttributesPreset = "bettercombat:spear";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				RANK_BREAKER.id(),
				Map.of("two_handed", true, "attack_range", 6.5, "range_bonus", 0.0)
		);

		CLAVE_SANTI.rarity = Rarity.EPIC;
		CLAVE_SANTI.weaponAttributesPreset = "bettercombat:claymore";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				CLAVE_SANTI.id(),
				Map.of("two_handed", true, "attack_range", 5.0, "range_bonus", 0.0)
		);

		CURSE_OF_DEATH.rarity = Rarity.EPIC;
		CURSE_OF_DEATH.weaponAttributesPreset = "bettercombat:dagger";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				CURSE_OF_DEATH.id(),
				Map.of("two_handed", false, "attack_range", 4.5, "range_bonus", 0.0)
		);

		FROST_HAMMER.rarity = Rarity.EPIC;
		FROST_HAMMER.weaponAttributesPreset = "bettercombat:hammer";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				FROST_HAMMER.id(),
				Map.of("two_handed", true, "attack_range", 5.5, "range_bonus", 0.0)
		);

		HULLBREAKER.rarity = Rarity.EPIC;
		HULLBREAKER.weaponAttributesPreset = "bettercombat:hammer";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				HULLBREAKER.id(),
				Map.of("two_handed", true, "attack_range", 5.5, "range_bonus", 0.0)
		);

		ECLIPSE.rarity = Rarity.EPIC;
		ECLIPSE.weaponAttributesPreset = "bettercombat:claymore";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				ECLIPSE.id(),
				Map.of("two_handed", true, "attack_range", 5.5, "range_bonus", 0.0)
		);

		PHANTOM_DANCER.rarity = Rarity.EPIC;
		PHANTOM_DANCER.weaponAttributesPreset = "bettercombat:dagger";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				PHANTOM_DANCER.id(),
				Map.of("two_handed", false, "attack_range", 4.0, "range_bonus", 0.0)
		);

		SUNDERED_SKY.rarity = Rarity.EPIC;
		SUNDERED_SKY.weaponAttributesPreset = "bettercombat:spear";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				SUNDERED_SKY.id(),
				Map.of("two_handed", true, "attack_range", 6.5, "range_bonus", 0.0)
		);

		UMBRAL_GLAIVE.rarity = Rarity.EPIC;
		UMBRAL_GLAIVE.weaponAttributesPreset = "bettercombat:glaive";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				UMBRAL_GLAIVE.id(),
				Map.of("two_handed", true, "attack_range", 6.0, "range_bonus", 0.0)
		);

		DEATH_SICKLE.rarity = Rarity.EPIC;
		DEATH_SICKLE.weaponAttributesPreset = "bettercombat:sickle";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				DEATH_SICKLE.id(),
				Map.of("two_handed", false, "attack_range", 4.75, "range_bonus", 0.0)
		);

		ESSENCE_REAVER.rarity = Rarity.EPIC;
		ESSENCE_REAVER.weaponAttributesPreset = "bettercombat:sickle";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				ESSENCE_REAVER.id(),
				Map.of("two_handed", false, "attack_range", 4.75, "range_bonus", 0.0)
		);

		NIGHT_HARVESTER.rarity = Rarity.EPIC;
		NIGHT_HARVESTER.weaponAttributesPreset = "bettercombat:axe";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				NIGHT_HARVESTER.id(),
				Map.of("two_handed", false, "attack_range", 5.0, "range_bonus", 0.0)
		);

		TIAMAT.rarity = Rarity.EPIC;
		TIAMAT.weaponAttributesPreset = "bettercombat:axe";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				TIAMAT.id(),
				Map.of("two_handed", false, "attack_range", 5.0, "range_bonus", 0.0)
		);

		GALLANT_RAPIER.rarity = Rarity.EPIC;
		GALLANT_RAPIER.weaponAttributesPreset = "bettercombat:rapier";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				GALLANT_RAPIER.id(),
				Map.of("two_handed", false, "attack_range", 5.25, "range_bonus", 0.0)
		);

		DISCIPLINED_RAPIER.rarity = Rarity.EPIC;
		DISCIPLINED_RAPIER.weaponAttributesPreset = "bettercombat:rapier";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				DISCIPLINED_RAPIER.id(),
				Map.of("two_handed", false, "attack_range", 5.25, "range_bonus", 0.0)
		);

		GORE_DRINKER.rarity = Rarity.EPIC;
		GORE_DRINKER.weaponAttributesPreset = "bettercombat:mace";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				GORE_DRINKER.id(),
				Map.of("two_handed", false, "attack_range", 4.8, "range_bonus", 0.0)
		);

		STRIPE_BREAKER.rarity = Rarity.EPIC;
		STRIPE_BREAKER.weaponAttributesPreset = "bettercombat:mace";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				STRIPE_BREAKER.id(),
				Map.of("two_handed", false, "attack_range", 4.8, "range_bonus", 0.0)
		);

		GNOLL_CLEAVER.rarity = Rarity.EPIC;
		GNOLL_CLEAVER.weaponAttributesPreset = "bettercombat:axe";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				GNOLL_CLEAVER.id(),
				Map.of("two_handed", false, "attack_range", 5.1, "range_bonus", 0.0)
		);

		HYOGA_EDGE.rarity = Rarity.EPIC;
		HYOGA_EDGE.weaponAttributesPreset = "bettercombat:axe";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				HYOGA_EDGE.id(),
				Map.of("two_handed", false, "attack_range", 5.1, "range_bonus", 0.0)
		);

		BLACK_CLEAVER.rarity = Rarity.EPIC;
		BLACK_CLEAVER.weaponAttributesPreset = "bettercombat:double_axe";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				BLACK_CLEAVER.id(),
				Map.of("two_handed", true, "attack_range", 5.0, "range_bonus", 0.0)
		);

		RAVENOUS_HYDRA.rarity = Rarity.EPIC;
		RAVENOUS_HYDRA.weaponAttributesPreset = "bettercombat:double_axe";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				RAVENOUS_HYDRA.id(),
				Map.of("two_handed", true, "attack_range", 5.0, "range_bonus", 0.0)
		);

		BLACK_HOLE_GAUNTLET.rarity = Rarity.EPIC;
		BLACK_HOLE_GAUNTLET.weaponAttributesPreset = "bettercombat:claw";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				BLACK_HOLE_GAUNTLET.id(),
				Map.of("two_handed", false, "attack_range", 4.75, "range_bonus", 0.0)
		);

		DEVIL_HANDSHAKE.rarity = Rarity.EPIC;
		DEVIL_HANDSHAKE.weaponAttributesPreset = "bettercombat:claw";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				DEVIL_HANDSHAKE.id(),
				Map.of("two_handed", false, "attack_range", 4.75, "range_bonus", 0.0)
		);

		LYRE_OF_BURNING_SUN.rarity = Rarity.EPIC;
		LYRE_OF_BURNING_SUN.weaponAttributesPreset = "bards_rpg:lyre";

		LYRE_OF_CHAOS.rarity = Rarity.EPIC;
		LYRE_OF_CHAOS.weaponAttributesPreset = "bards_rpg:lyre";

		ANUBIS_SWORD.rarity = Rarity.EPIC;
		ANUBIS_SWORD.weaponAttributesPreset = "witcher_rpg:witcher_sword_attack";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				ANUBIS_SWORD.id(),
				Map.of("two_handed", true, "attack_range", 5.0, "range_bonus", 0.0)
		);

		OSIRIS_SWORD.rarity = Rarity.EPIC;
		OSIRIS_SWORD.weaponAttributesPreset = "witcher_rpg:witcher_sword_attack";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				OSIRIS_SWORD.id(),
				Map.of("two_handed", true, "attack_range", 5.0, "range_bonus", 0.0)
		);

		LUTE_OF_DESTRUCTION.rarity = Rarity.EPIC;
		LUTE_OF_DESTRUCTION.weaponAttributesPreset = "bards_rpg:lute";

		LUTE_OF_HEAVEN.rarity = Rarity.EPIC;
		LUTE_OF_HEAVEN.weaponAttributesPreset = "bards_rpg:lute";

		BLACKFIRE_TORCH.rarity = Rarity.EPIC;
		BLACKFIRE_TORCH.weaponAttributesPreset = "bettercombat:staff";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				BLACKFIRE_TORCH.id(),
				Map.of("two_handed", true)
		);

		SERAPHS_EMBRACE.rarity = Rarity.EPIC;
		SERAPHS_EMBRACE.weaponAttributesPreset = "bettercombat:staff";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				SERAPHS_EMBRACE.id(),
				Map.of("two_handed", true)
		);

		BLIZZARD_ROD.rarity = Rarity.EPIC;
		BLIZZARD_ROD.weaponAttributesPreset = "bettercombat:staff";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				BLIZZARD_ROD.id(),
				Map.of("two_handed", true)
		);

		GAIA_POWER.rarity = Rarity.EPIC;
		GAIA_POWER.weaponAttributesPreset = "bettercombat:staff";
		BETTER_COMBAT_ATTRIBUTE_OVERRIDES.put(
				GAIA_POWER.id(),
				Map.of("two_handed", true)
		);
	}

	public static final RangedWeapon.Entry MORTAL_REMINDER = addRangedWeapon(
			new RangedWeapon.Entry(
					MoreRpgItem.id("mortal_reminder"),
					Equipment.Tier.TIER_5,
					(settings, config, repair) -> new ModRangedCrossbowItem(
							settings, config, repair, ModRangedCrossbowItem.MORTAL_REMINDER_PASSIVE_KEY
					),
					new RangedConfig(12.0F, 0.25F, 1.0F).withAttribute(
							ModAttributes.ARMOR_PENETRATION_PERCENTAGE_ID,
							EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE,
							0.20
					),
					() -> Ingredient.ofItems(Items.NETHERITE_INGOT),
					Equipment.WeaponType.RAPID_CROSSBOW
			)
					.spellContainer(SpellContainers.forRangedWeapon())
					.translatedName("Mortal Reminder")
					.loot(5, "generic")
	);

	public static final RangedWeapon.Entry DOMINIKS_REGARDS = addRangedWeapon(
			new RangedWeapon.Entry(
					MoreRpgItem.id("dominiks_regards"),
					Equipment.Tier.TIER_5,
					(settings, config, repair) -> new ModRangedCrossbowItem(
							settings, config, repair, ModRangedCrossbowItem.DOMINIKS_REGARDS_PASSIVE_KEY
					),
					new RangedConfig(17.0F, 0.75F, 0.70F).withAttribute(
							ModAttributes.ARMOR_PENETRATION_PERCENTAGE_ID,
							EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE,
							0.30
					),
					() -> Ingredient.ofItems(Items.NETHERITE_INGOT),
					Equipment.WeaponType.HEAVY_CROSSBOW
			)
					.spellContainer(SpellContainers.forRangedWeapon())
					.translatedName("Dominik's Regards")
					.loot(5, "generic")
	);

	public static final RangedWeapon.Entry ECLIPING_BOW = addRangedWeapon(
			new RangedWeapon.Entry(
					MoreRpgItem.id("ecliping_bow"),
					Equipment.Tier.TIER_5,
					(settings, config, repair) -> new ModRangedBowItem(
							settings, config, repair, ModRangedBowItem.ECLIPING_BOW_PASSIVE_KEY
					),
					new RangedConfig(14.0F, 0.50F, 1.0F).withAttribute(
							ModAttributes.ARMOR_PENETRATION_ID,
							EntityAttributeModifier.Operation.ADD_VALUE,
							5.0
					),
					() -> Ingredient.ofItems(Items.NETHERITE_INGOT),
					Equipment.WeaponType.LONG_BOW
			)
					.spellContainer(SpellContainers.forRangedWeapon())
					.translatedName("Ecliping Bow")
					.loot(5, "generic")
	);

	public static final RangedWeapon.Entry TERMINUS = addRangedWeapon(
			new RangedWeapon.Entry(
					MoreRpgItem.id("terminus"),
					Equipment.Tier.TIER_5,
					(settings, config, repair) -> new ModRangedBowItem(
							settings, config, repair, ModRangedBowItem.TERMINUS_PASSIVE_KEY
					),
					new RangedConfig(10.0F, 0.0F, 0.65F),
					() -> Ingredient.ofItems(Items.NETHERITE_INGOT),
					Equipment.WeaponType.SHORT_BOW
			)
					.spellContainer(SpellContainers.forRangedWeapon())
					.translatedName("Terminus")
					.loot(5, "generic")
	);

	public static final RangedWeapon.Entry INFERNO_HARP_CROSSBOW = addRangedWeapon(
			new RangedWeapon.Entry(
					MoreRpgItem.id("inferno_harp_crossbow"),
					Equipment.Tier.TIER_5,
					(settings, config, repair) -> new ModHarpCrossbowItem(
							settings, config, repair, ModHarpCrossbowItem.INFERNO_HARP_CROSSBOW_PASSIVE_KEY
					),
					new RangedConfig(10.0F, 0.20F, 0.0F)
							.withAttribute(
									SpellSchools.ARCANE.id,
									EntityAttributeModifier.Operation.ADD_VALUE,
									6.0
							)
							.withAttribute(
									SpellSchools.HEALING.id,
									EntityAttributeModifier.Operation.ADD_VALUE,
									5.0
							)
							.withAttribute(
									ModAttributes.ARMOR_PENETRATION_ID,
									EntityAttributeModifier.Operation.ADD_VALUE,
									5.0
							),
					() -> Ingredient.ofItems(Items.NETHERITE_INGOT),
					Equipment.WeaponType.RAPID_CROSSBOW
			)
					.spellContainer(SpellContainers.forRangedWeapon())
					.translatedName("Inferno Harp Crossbow")
					.loot(5, "generic")
	);

	public static final RangedWeapon.Entry VENOMINAGA_HARP_CROSSBOW = addRangedWeapon(
			new RangedWeapon.Entry(
					MoreRpgItem.id("venominaga_harp_crossbow"),
					Equipment.Tier.TIER_5,
					(settings, config, repair) -> new ModHarpCrossbowItem(
							settings, config, repair, ModHarpCrossbowItem.VENOMINAGA_HARP_CROSSBOW_PASSIVE_KEY
					),
					new RangedConfig(10.0F, 0.20F, 0.0F)
							.withAttribute(
									SpellSchools.ARCANE.id,
									EntityAttributeModifier.Operation.ADD_VALUE,
									5.0
							)
							.withAttribute(
									SpellSchools.HEALING.id,
									EntityAttributeModifier.Operation.ADD_VALUE,
									6.0
							),
					() -> Ingredient.ofItems(Items.NETHERITE_INGOT),
					Equipment.WeaponType.RAPID_CROSSBOW
			)
					.spellContainer(SpellContainers.forRangedWeapon())
					.translatedName("Venominaga Harp Crossbow")
					.loot(5, "generic")
	);

	public static RangedWeapon.Entry addRangedWeapon(RangedWeapon.Entry entry) {
		RANGED_WEAPONS.add(entry);
		return entry;
	}

	static {
		MORTAL_REMINDER.rarity = Rarity.EPIC;
		DOMINIKS_REGARDS.rarity = Rarity.EPIC;
		DOMINIKS_REGARDS.weaponAttributesPreset = "bettercombat:crossbow_two_handed_heavy";
		ECLIPING_BOW.rarity = Rarity.EPIC;
		ECLIPING_BOW.weaponAttributesPreset = "bettercombat:bow_two_handed_heavy";
		TERMINUS.rarity = Rarity.EPIC;
		INFERNO_HARP_CROSSBOW.rarity = Rarity.EPIC;
		VENOMINAGA_HARP_CROSSBOW.rarity = Rarity.EPIC;
	}

	public static final Shield.Entry RADIANT_SHIELD = addShield(
			Shields.create(
							MoreRpgItem.MOD_ID,
							"radiant_shield",
							Equipment.Tier.TIER_5,
							() -> Ingredient.ofItems(Items.GOLD_INGOT),
							List.of(Shields.toughness(3.0F), Shields.health(7.0F)),
							net.minecraft.sound.SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND
					)
					.translatedName("Radiant")
					.rarity(Rarity.EPIC),
			ModShieldItem.RADIANT_SHIELD_PASSIVE_KEY
	);

	public static final Shield.Entry WILDFIRE_GENESIS_SHIELD = addShield(
			Shields.create(
							MoreRpgItem.MOD_ID,
							"wildfire_genesis_shield",
							Equipment.Tier.TIER_5,
							() -> Ingredient.ofItems(Items.BLAZE_ROD),
							List.of(Shields.toughness(3.0F), Shields.health(7.0F)),
							net.minecraft.sound.SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE
					)
					.translatedName("WildFire Genesis")
					.rarity(Rarity.EPIC),
			ModShieldItem.WILDFIRE_GENESIS_SHIELD_PASSIVE_KEY
	);

	public static final Shield.Entry CELESTIAL_GUARD_SHIELD = addShield(
			Shields.create(
							MoreRpgItem.MOD_ID,
							"celestial_guard_shield",
							Equipment.Tier.TIER_5,
							() -> Ingredient.ofItems(Items.NETHERITE_INGOT),
							List.of(Shields.toughness(3.0F), Shields.health(7.0F)),
							net.minecraft.sound.SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE
					)
					.translatedName("Celestial Guard")
					.rarity(Rarity.EPIC),
			ModShieldItem.CELESTIAL_GUARD_SHIELD_PASSIVE_KEY
	);

	public static String resolveBetterCombatPreset(Weapon.Entry entry) {
		if (entry.weaponAttributesPreset != null && !entry.weaponAttributesPreset.isEmpty()) {
			return entry.weaponAttributesPreset.contains(":")
					? entry.weaponAttributesPreset
					: "bettercombat:" + entry.weaponAttributesPreset;
		}
		return switch (entry.category()) {
			case SWORD -> "bettercombat:sword";
			case CLAYMORE -> "bettercombat:claymore";
			case MACE -> "bettercombat:mace";
			case HAMMER -> "bettercombat:hammer";
			case SPEAR -> "bettercombat:spear";
			case DAGGER -> "bettercombat:dagger";
			case SICKLE -> "bettercombat:sickle";
			case DOUBLE_AXE -> "bettercombat:double_axe";
			case GLAIVE -> "bettercombat:glaive";
			case SPELL_BLADE -> "bettercombat:cutlass";
			case SPELL_SCYTHE -> "bettercombat:scythe";
			default -> "";
		};
	}

	public static Weapon.Entry addWeapon(Weapon.Entry entry) {
		WEAPONS.add(entry);
		return entry;
	}

	public static Shield.Entry addShield(Shield.Entry entry, String passiveKey) {
		SHIELDS.add(entry);
		SHIELD_PASSIVE_KEYS.put(entry.id(), passiveKey);
		return entry;
	}

	public static Armor.Entry addArmorSet(Armor.Entry entry) {
		ARMOR_SETS.add(entry);
		return entry;
	}

	public static void register(
			ConfigFile.Equipment config,
			RangedWeaponsConfig rangedConfig,
			ConfigFile.Shields shieldsConfig
	) {
		if (!WEAPONS.isEmpty()) {
			Weapon.register(config.weapons, WEAPONS, ModItemGroup.WEAPONS_KEY);
		}
		if (!RANGED_WEAPONS.isEmpty()) {
			RangedWeapon.register(rangedConfig.ranged_weapons, RANGED_WEAPONS, ModItemGroup.WEAPONS_KEY);
		}
		for (var shield : SHIELDS) {
			String passiveKey = SHIELD_PASSIVE_KEYS.get(shield.id());
			Shield.register(
					shieldsConfig.shields,
					List.of(shield),
					ModItemGroup.WEAPONS_KEY,
					(sound, repair, mods, settings) -> new ModShieldItem(sound, repair, mods, settings, passiveKey)
			);
		}
		if (!ARMOR_SETS.isEmpty()) {
			Armor.register(config.armor_sets, ARMOR_SETS, ModItemGroup.WEAPONS_KEY);
		}
	}
}
