package vao.morerpgitem.item;

import com.google.common.base.Suppliers;
import com.mrpg_lib.compat.spell_power.MoreSpellSchools;
import com.mrpg_lib.entity.attribute.MRPGCEntityAttributes;
import dev.emi.trinkets.api.TrinketsApi;
import net.fabric_extras.ranged_weapon.api.EntityAttributes_RangedWeapon;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.spell_engine.api.entity.SpellEngineAttributes;
import net.spell_engine.api.spell.SpellDataComponents;
import net.spell_engine.api.spell.container.SpellContainer;
import net.spell_engine.api.spell.container.SpellContainers;
import net.spell_engine.rpg_series.config.AttributeModifier;
import net.spell_engine.rpg_series.config.ConfigUtil;
import net.spell_power.api.SpellPowerMechanics;
import net.spell_power.api.SpellResistance;
import net.spell_power.api.SpellSchools;
import org.jetbrains.annotations.Nullable;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.config.RelicConfig;
import vao.morerpgitem.effect.ModEffects;
import vao.morerpgitem.spell.ModSpells;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Registry of RPG Series Relics added by More RPG Items.
 */
public class ModRelics {
	public enum SlotType {
		RELIC,
		BACK,
		GLOVE,
		HAT,
		BELT
	}

	public static final List<Entry> ENTRIES = new ArrayList<>();

	private static Entry add(Entry entry) {
		ENTRIES.add(entry);
		return entry;
	}

	public static final class Entry {
		private final int tier;
		private final String name;
		private final String nameEn;
		private final String nameVi;
		@Nullable
		private String textureName = null;
		private SlotType slotType = SlotType.RELIC;
		private String lootTheme = "generic";
		@Nullable
		private String requiredMod = null;
		private RelicConfig.Entry config;
		private final Supplier<Item> item;
		@Nullable
		private SpellContainer spellContainer;
		@Nullable
		private String passiveEn;
		@Nullable
		private String passiveVi;

		public Entry(int tier, String name, String nameEn, String nameVi) {
			this(tier, name, nameEn, nameVi, RelicConfig.Entry.EMPTY);
		}

		public Entry(int tier, String name, String nameEn, String nameVi, RelicConfig.Entry config) {
			this.tier = tier;
			this.name = name;
			this.nameEn = nameEn;
			this.nameVi = nameVi;
			this.config = config;

			this.item = Suppliers.memoize(() -> {
				var settings = new Item.Settings().maxCount(1);
				var selectedAttributes = this.config.selectedAttributes();
				var attributes = (selectedAttributes != null && !selectedAttributes.isEmpty())
						? ConfigUtil.attributesComponent(MoreRpgItem.id(name), selectedAttributes).build()
						: null;

				if (this.spellContainer != null) {
					settings = settings.component(SpellDataComponents.SPELL_CONTAINER, this.spellContainer);
				}
				if (this.config.durability > 0) {
					settings = settings.maxDamage(this.config.durability);
				}

				var rarity = rarityFromTier(tier);
				if (rarity != Rarity.COMMON) {
					settings = settings.rarity(rarity);
				}

				if (MoreRpgItem.useTrinkets()) {
					return new RelicTrinketItem(settings, attributes, passiveTranslationKey());
				}
				if (attributes != null) {
					settings = settings.attributeModifiers(attributes);
				}
				return new Item(settings);
			});
		}

		private static Rarity rarityFromTier(int tier) {
			return switch (tier) {
				case 0, 1 -> Rarity.COMMON;
				case 2 -> Rarity.UNCOMMON;
				case 3 -> Rarity.RARE;
				default -> Rarity.EPIC;
			};
		}

		public int tier() {
			return tier;
		}

		public Identifier id() {
			return MoreRpgItem.id(name);
		}

		public String name() {
			return name;
		}

		public String textureName() {
			return (textureName != null && !textureName.isEmpty()) ? textureName : name;
		}

		public Entry texture(String textureName) {
			this.textureName = textureName;
			return this;
		}

		public String nameEn() {
			return nameEn;
		}

		public String nameVi() {
			return nameVi;
		}

		public String lootTheme() {
			return lootTheme;
		}

		public SlotType slotType() {
			return slotType;
		}

		public Entry backSlot() {
			this.slotType = SlotType.BACK;
			return this;
		}

		public Entry gloveSlot() {
			this.slotType = SlotType.GLOVE;
			return this;
		}

		public Entry hatSlot() {
			this.slotType = SlotType.HAT;
			return this;
		}

		public Entry beltSlot() {
			this.slotType = SlotType.BELT;
			return this;
		}

		public Entry passiveDescription(String passiveEn, String passiveVi) {
			this.passiveEn = passiveEn;
			this.passiveVi = passiveVi;
			return this;
		}

		@Nullable
		public String passiveTranslationKey() {
			return (this.passiveEn != null && !this.passiveEn.isEmpty())
					? "item." + MoreRpgItem.MOD_ID + "." + this.name + ".passive"
					: null;
		}

		@Nullable
		public String passiveEn() {
			return passiveEn;
		}

		@Nullable
		public String passiveVi() {
			return passiveVi;
		}

		public RelicConfig.Entry config() {
			return config;
		}

		public Supplier<Item> item() {
			return item;
		}

		public Entry config(RelicConfig.Entry config) {
			this.config = config;
			return this;
		}

		public Entry spell(SpellContainer spellContainer) {
			this.spellContainer = spellContainer;
			return this;
		}

		public Entry lootTheme(String lootTheme) {
			this.lootTheme = lootTheme;
			return this;
		}

		public Entry requires(String modId) {
			this.requiredMod = modId;
			return this;
		}

		public boolean shouldRegister(boolean ignoreRequiredMods) {
			if (ignoreRequiredMods || this.requiredMod == null || this.requiredMod.isEmpty()) {
				return true;
			}
			return net.spell_engine.Platform.util().isModLoaded(this.requiredMod);
		}
	}

	public static final float RELIC_ELEMENTAL_POWER_BONUS = 0.10F;
	public static final float HEART_OF_COURAGE_HEALING_BONUS = 0.05F;
	public static final float HEART_OF_COURAGE_MAX_ABSORPTION_BONUS = 2.0F;
	public static final float HEART_OF_WARRIOR_ATTACK_DAMAGE_BONUS = 0.10F;
	public static final float HEART_OF_BERSERKER_ATTACK_SPEED_BONUS = 0.10F;

	public static final Entry FROST_RELIC = add(
			new Entry(4, "frost_relic", "Frost Relic", "Thánh Vật Băng Giá")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellSchools.FROST.id,
									RELIC_ELEMENTAL_POWER_BONUS,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.FROST_RELIC_CHILL.id()))
	);

	public static final Entry FLAME_RELIC = add(
			new Entry(4, "flame_relic", "Flame Relic", "Thánh Vật Hỏa Diệm")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellSchools.FIRE.id,
									RELIC_ELEMENTAL_POWER_BONUS,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.FLAME_RELIC_IGNITE.id()))
	);

	public static final Entry ARCANA_RELIC = add(
			new Entry(4, "arcana_relic", "Arcana Relic", "Thánh Vật Bí Thuật")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellSchools.ARCANE.id,
									RELIC_ELEMENTAL_POWER_BONUS,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.ARCANA_RELIC_SURGE.id()))
	);

	public static final Entry EARTH_RELIC = add(
			new Entry(4, "earth_relic", "Earth Relic", "Thánh Vật Đại Địa")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									MoreSpellSchools.EARTH.id,
									RELIC_ELEMENTAL_POWER_BONUS,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.EARTH_RELIC_SOFTEN.id()))
	);

	public static final Entry WATER_RELIC = add(
			new Entry(4, "water_relic", "Water Relic", "Thánh Vật Thủy Triều")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									MoreSpellSchools.WATER.id,
									RELIC_ELEMENTAL_POWER_BONUS,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.WATER_RELIC_WAVE.id()))
	);

	public static final Entry AIR_RELIC = add(
			new Entry(4, "air_relic", "Air Relic", "Thánh Vật Phong Bão")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									MoreSpellSchools.AIR.id,
									RELIC_ELEMENTAL_POWER_BONUS,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.AIR_RELIC_TEMPEST.id()))
	);

	public static final Entry HOLY_RELIC = add(
			new Entry(4, "holy_relic", "Holy Relic", "Thánh Vật Thần Thánh")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellSchools.HEALING.id,
									RELIC_ELEMENTAL_POWER_BONUS,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.HOLY_RELIC_RADIANCE.id()))
	);

	public static final Entry HEART_OF_COURAGE = add(
			new Entry(4, "heart_of_courage", "Heart of Courage", "Trái Tim Dũng Cảm")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellSchools.HEALING.id,
									HEART_OF_COURAGE_HEALING_BONUS,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_MAX_ABSORPTION.getIdAsString(),
									HEART_OF_COURAGE_MAX_ABSORPTION_BONUS,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.HEART_OF_COURAGE_BASTION.id()))
	);

	public static final Entry HEART_OF_WARRIOR = add(
			new Entry(4, "heart_of_warrior", "Heart of Warrior", "Trái Tim Chiến Binh")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_DAMAGE.getIdAsString(),
									HEART_OF_WARRIOR_ATTACK_DAMAGE_BONUS,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.HEART_OF_WARRIOR_BLOODLUST.id()))
	);

	public static final Entry HEART_OF_BERSERKER = add(
			new Entry(4, "heart_of_berserker", "Heart of Berserker", "Trái Tim Cuồng Chiến")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_SPEED.getIdAsString(),
									HEART_OF_BERSERKER_ATTACK_SPEED_BONUS,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.HEART_OF_BERSERKER_FRENZY.id()))
	);

	public static final Entry CHARM_OF_ARCHER = add(
			new Entry(4, "glove_of_archer", "Archer's Charm", "Bùa của Archer")
					.backSlot()
					.texture("charm_of_archer")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes_RangedWeapon.DAMAGE.id,
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.CHARM_OF_ARCHER_FOCUS.id()))
	);

	public static final Entry MEDAL_OF_WAR_ARCHER = add(
			new Entry(4, "medal_of_war_archer", "Medal of War Archer", "Huân Chương Chiến Cung")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_CHANCE_ATTR,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes_RangedWeapon.DAMAGE.id,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.MEDAL_OF_WAR_ARCHER_VALOR.id()))
	);

	public static final Entry OCULAR_OF_DEADEYE = add(
			new Entry(4, "ocular_of_deadeye", "Ocular of Deadeye", "Nhãn Kính Xạ Thần")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellEngineAttributes.EVASION_CHANCE.id,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes_RangedWeapon.DAMAGE.id,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.OCULAR_OF_DEADEYE_SIGHT.id()))
	);

	public static final Entry TUNDRA_RELIC = add(
			new Entry(4, "tundra_relic", "Tundra Relic", "Thánh Vật Tundra")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellSchools.FROST.id,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes_RangedWeapon.DAMAGE.id,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.TUNDRA_RELIC_HUNT.id()))
	);

	public static final Entry MUSICAL_NOTE_OF_BARD = add(
			new Entry(4, "musical_note_of_bard", "Musical Note of Bard", "Nốt Nhạc Thi Sĩ")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellSchools.ARCANE.id,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									SpellSchools.HEALING.id,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.MUSICAL_NOTE_OF_BARD_ANTHEM.id()))
	);

	public static final Entry CERTIFICATE_OF_FORCE_MASTER = add(
			new Entry(4, "certificate_of_force_master", "Certificate of Force Master", "Chứng Chỉ Khí Công Sư")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_SPEED.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									SpellSchools.ARCANE.id,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.CERTIFICATE_OF_FORCE_MASTER_FOCUS.id()))
	);

	public static final Entry MOON_STONE_OF_WITCHER = add(
			new Entry(4, "moon_stone_of_witcher", "Moon Stone of Witcher", "Nguyệt Thạch Thợ Săn")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									ModEffects.WITCHER_SIGN_INTENSITY_ATTR,
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_DAMAGE.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.MOON_STONE_OF_WITCHER_TRANCE.id()))
	);

	public static final Entry POISON_OF_ROGUE = add(
			new Entry(4, "poison_of_rogue", "Poison of Rogue", "Độc Dược Sát Thủ")
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_CHANCE_ATTR,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_DAMAGE_ATTR,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.POISON_OF_ROGUE_AMBUSH.id()))
	);

	public static final Entry BANNER_OF_COMMAND = add(
			new Entry(3, "banner_of_command", "Banner of Command", "Cờ Lệnh Hiệu Triệu")
					.backSlot()
					.spell(SpellContainers.forRelic(ModSpells.BANNER_OF_COMMAND_RALLY.id()))
	);

	public static final Entry SHADOW_CLOAK = add(
			new Entry(3, "shadow_cloak", "Shadow Cloak", "Áo Choàng Tàn Ảnh")
					.backSlot()
					.spell(SpellContainers.forRelic(ModSpells.SHADOW_CLOAK_RECALL.id()))
	);

	public static final Entry MAGICIAN_CLOAK = add(
			new Entry(4, "magician_cloak", "Magician Cloak", "Áo Choàng Phù Thủy")
					.backSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									MRPGCEntityAttributes.SPELL_VAMPIRE.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.MAGICIAN_CLOAK_SURGE.id()))
	);

	public static final Entry ZEPHYR_CLOAK = add(
			new Entry(4, "zephyr_cloak", "Zephyr Cloak", "Áo Choàng Phong Thần")
					.backSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes_RangedWeapon.VELOCITY.id,
									0.5F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.ZEPHYR_CLOAK_GUST.id()))
	);

	public static final Entry WOODEN_BACK_SHIELD = add(
			new Entry(3, "wooden_back_shield", "Wooden Back Shield", "Khiên Gỗ Đeo Lưng")
					.backSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR.getIdAsString(),
									1.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							),
							new AttributeModifier(
									ModEffects.ESA_FORTITUDE_ATTR,
									2.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.WOODEN_BACK_SHIELD_BRACE.id()))
	);

	public static final Entry SHIELD_OF_THE_LOST = add(
			new Entry(4, "shield_of_the_lost", "Shield of the Lost", "Khiên Thất Truyền")
					.backSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR.getIdAsString(),
									2.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.SHIELD_OF_THE_LOST_WARD.id()))
	);

	public static final Entry BANNER_OF_WAR = add(
			new Entry(3, "banner_of_war", "Banner of War", "Cờ Chiến Trận")
					.backSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_DAMAGE.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_SPEED.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry DEMONIC_MASK = add(
			new Entry(4, "demonic_mask", "Demonic Mask", "Mặt Nạ Ác Quỷ")
					.backSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									MRPGCEntityAttributes.LIFESTEAL_MODIFIER.getIdAsString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.DEMONIC_MASK_HUNT.id()))
	);

	public static final Entry FLOWER_WIDGET = add(
			new Entry(4, "flower_widget", "Flower Widget", "Hoa Linh Khí")
					.backSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellSchools.HEALING.id,
									0.10F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
					.spell(SpellContainers.forRelic(ModSpells.FLOWER_WIDGET_CLEANSE.id()))
	);

	public static final Entry WAR_GLOVE = add(
			new Entry(3, "war_glove", "War Glove", "Găng Tay Chiến Tranh")
					.gloveSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_DAMAGE.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry THIEF_GLOVE = add(
			new Entry(3, "thief_glove", "Thief Glove", "Găng Tay Đạo Tặc")
					.gloveSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_CHANCE_ATTR,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_DAMAGE_ATTR,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry RAGE_GLOVE = add(
			new Entry(3, "rage_glove", "Rage Glove", "Găng Tay Cuồng Nộ")
					.gloveSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									MRPGCEntityAttributes.RAGE_MODIFIER.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry CRYSTALLINE_GLOVE = add(
			new Entry(3, "crystalline_glove", "Crystalline Glove", "Găng Tay Pha Lê")
					.gloveSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellEngineAttributes.HEALING_TAKEN.id.toString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry VERDANT_BRACER = add(
			new Entry(3, "verdant_bracer", "Verdant Bracer", "Vòng Tay Lục Bảo")
					.gloveSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellSchools.GENERIC.id.toString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry BRAWLER_GLOVE = add(
			new Entry(3, "brawler_glove", "Brawler Glove", "Găng Tay Võ Sĩ")
					.gloveSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_SPEED.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry ICEBORN_GAUNTLET = add(
			new Entry(4, "iceborn_gauntlet", "Iceborn Gauntlet", "Găng Tay Băng Giá")
					.gloveSlot()
					.passiveDescription(
							"Passive: Normal attacks slow the target by 20% for 4 seconds (stacks up to 2 times).",
							"Nội tại: Đòn đánh thường làm chậm mục tiêu 20% trong 4 giây (cộng dồn tối đa 2 lần)."
					)
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_DAMAGE.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry GAUNBOW_COMPANION = add(
			new Entry(4, "gaunbow_companion", "GaunBow Companion", "Găng Cung Đồng Hành")
					.gloveSlot()
					.passiveDescription(
							"Passive: After landing a critical hit, doubles these bonuses for 3 seconds (non-stacking, 5s cooldown).",
							"Nội tại: Sau khi gây chí mạng, nhận gấp đôi chỉ số trong 3 giây (không cộng dồn, hồi chiêu 5 giây)."
					)
					.config(new RelicConfig.Entry().withAttributes(List.of(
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
					)))
	);

	public static final Entry MAGE_ARMGUARD = add(
			new Entry(4, "mage_armguard", "Mage Armguard", "Giáp Tay Pháp Sư")
					.gloveSlot()
					.passiveDescription(
							"Passive: Grants Armor equal to 10% of the sum of all your Spell Power stats.",
							"Nội tại: Tăng Giáp bằng 10% tổng các chỉ số Sức Mạnh Phép."
					)
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellPowerMechanics.HASTE.id.toString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry GRAND_MAGICIAN_CROWN = add(
			new Entry(5, "grand_magician_crown", "Grand Magician Crown", "Vương Miện Đại Pháp Sư")
					.hatSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									SpellSchools.GENERIC.id.toString(),
									0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry HUBRIS = add(
			new Entry(5, "hubris", "Hubris", "Vương Miện Ngạo Mạn")
					.hatSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_DAMAGE.getIdAsString(),
									0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry DIADEM_OF_SONG = add(
			new Entry(5, "diadem_of_song", "Diadem of Song", "Vương Miện Khúc Ca")
					.hatSlot()
					.passiveDescription(
							"Passive: Increases healing received by 20% for you and allies within 10x10x2 blocks.",
							"Nội tại: Tăng 20% lượng hồi phục nhận vào cho bản thân và đồng minh trong phạm vi 10x10x2 block."
					)
	);

	public static final Entry DIADEM_OF_GUARDIAN = add(
			new Entry(5, "diadem_of_guardian", "Diadem of Guardian", "Vương Miện Hộ Vệ")
					.hatSlot()
					.passiveDescription(
							"Passive: Grants +20% Movement Speed and +20% Knockback Resistance while raising a shield.",
							"Nội tại: Tăng 20% tốc độ di chuyển và 20% kháng đẩy lùi khi đang giương khiên."
					)
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ARMOR_TOUGHNESS.getIdAsString(),
									0.20F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry FIEND_HUNTER_HEADBAND = add(
			new Entry(5, "fiend_hunter_headband", "Fiend Hunter Headband", "Băng Đô Thợ Săn Ác Quỷ")
					.hatSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes_RangedWeapon.VELOCITY.id,
									0.20F,
									EntityAttributeModifier.Operation.ADD_VALUE
							),
							new AttributeModifier(
									EntityAttributes_RangedWeapon.HASTE.id,
									0.25F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes_RangedWeapon.DAMAGE.id,
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry SPECTRE_COWL = add(
			new Entry(5, "spectre_cowl", "Spectre Cowl", "Mũ Trùm Bóng Ma")
					.hatSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_CHANCE_ATTR,
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									ModEffects.CRITICAL_STRIKE_DAMAGE_ATTR,
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_SPEED.getIdAsString(),
									0.15F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry GIANTS_BELT = add(
			new Entry(3, "giants_belt", "Giant's Belt", "Đai Lưng Khổng Lồ")
					.beltSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_MAX_HEALTH.getIdAsString(),
									3.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE.getIdAsString(),
									0.10F,
									EntityAttributeModifier.Operation.ADD_VALUE
							)
					)))
	);

	public static final Entry QUICKSILVER_BELT = add(
			new Entry(3, "quicksilver_belt", "QuickSilver Belt", "Đai Lưng Thủy Ngân")
					.beltSlot()
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									ModEffects.ESA_SUPPRESSION_RATING_ATTR,
									4.0F,
									EntityAttributeModifier.Operation.ADD_VALUE
							),
							new AttributeModifier(
									SpellResistance.Attributes.GENERIC.id.toString(),
									2.2F,
									EntityAttributeModifier.Operation.ADD_VALUE
							),
							new AttributeModifier(
									EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static final Entry ETERNITY_BELT = add(
			new Entry(4, "eternity_belt", "Eternity Belt", "Đai Lưng Vĩnh Hằng")
					.beltSlot()
					.passiveDescription(
							"Passive: Prevents fatal damage. After 2s, revives you at your death location with 4 hearts (360s cooldown).",
							"Nội tại: Ngăn sát thương chí mạng. Sau 2 giây sẽ hồi sinh tại vị trí tử trận với 4 tim (360 giây hồi)."
					)
					.config(new RelicConfig.Entry().withAttributes(List.of(
							new AttributeModifier(
									EntityAttributes.GENERIC_ATTACK_DAMAGE.getIdAsString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									SpellSchools.GENERIC.id.toString(),
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							),
							new AttributeModifier(
									EntityAttributes_RangedWeapon.DAMAGE.id,
									0.05F,
									EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
							)
					)))
	);

	public static boolean isItemEquipped(LivingEntity entity, Item item) {
		if (MoreRpgItem.useTrinkets()) {
			return TrinketsApi.getTrinketComponent(entity)
					.map(comp -> comp.isEquipped(item))
					.orElse(false);
		}
		return entity.getMainHandStack().isOf(item) || entity.getOffHandStack().isOf(item);
	}

	public static void register(Map<String, RelicConfig.Entry> configEntries, boolean ignoreRequiredMods) {
		for (var entry : ENTRIES) {
			var key = entry.id().toString();
			var configured = configEntries.get(key);
			if (configured != null) {
				entry.config(configured);
			} else {
				configEntries.put(key, entry.config());
			}
		}

		for (var entry : ENTRIES) {
			if (entry.shouldRegister(ignoreRequiredMods)) {
				Registry.register(Registries.ITEM, entry.id(), entry.item().get());
			}
		}
	}

	public static void addToGroup(ItemGroup.Entries entries, boolean ignoreRequiredMods) {
		for (var entry : ENTRIES) {
			if (entry.shouldRegister(ignoreRequiredMods)) {
				entries.add(entry.item().get());
			}
		}
	}
}
