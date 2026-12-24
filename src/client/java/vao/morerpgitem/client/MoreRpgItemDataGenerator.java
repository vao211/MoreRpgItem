package vao.morerpgitem.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.DataOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;
import net.minecraft.data.client.BlockStateModelGenerator;
import net.minecraft.data.client.ItemModelGenerator;
import net.minecraft.data.client.ModelIds;
import net.minecraft.data.client.Models;
import net.minecraft.data.client.TextureMap;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import net.spell_engine.api.datagen.SpellGenerator;
import net.spell_engine.rpg_series.datagen.RPGSeriesDataGen;
import net.spell_engine.rpg_series.item.Equipment;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.effect.ModEffects;
import vao.morerpgitem.gamerule.ModGameRules;
import vao.morerpgitem.item.ModEquipment;
import vao.morerpgitem.item.ModItemGroup;
import vao.morerpgitem.item.ModItemTags;
import vao.morerpgitem.item.ModJewelry;
import vao.morerpgitem.item.ModRelics;
import vao.morerpgitem.spell.ModSpells;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class MoreRpgItemDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(ItemTagGenerator::new);
		pack.addProvider(ModelProvider::new);
		pack.addProvider(ModRangedModelGenerator::new);
		pack.addProvider(ModWeaponAttributeGenerator::new);
		pack.addProvider(ModSpellGenerator::new);
		pack.addProvider(ModSpellTagGenerator::new);
		pack.addProvider(EnglishLangGenerator::new);
		pack.addProvider(VietnameseLangGenerator::new);
	}

	public static class ModWeaponAttributeGenerator implements DataProvider {
		private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
		private final FabricDataOutput dataOutput;

		public ModWeaponAttributeGenerator(FabricDataOutput dataOutput) {
			this.dataOutput = dataOutput;
		}

		@Override
		public CompletableFuture<?> run(DataWriter writer) {
			var pathResolver = this.dataOutput.getResolver(DataOutput.OutputType.DATA_PACK, "weapon_attributes");
			var futures = new java.util.ArrayList<CompletableFuture<?>>();
			for (var weapon : ModEquipment.WEAPONS) {
				String preset = ModEquipment.resolveBetterCombatPreset(weapon);
				if (preset.isEmpty()) {
					continue;
				}
				Map<String, Object> json = new LinkedHashMap<>();
				json.put("parent", preset);
				var overrides = ModEquipment.BETTER_COMBAT_ATTRIBUTE_OVERRIDES.get(weapon.id());
				if (overrides != null && !overrides.isEmpty()) {
					json.put("attributes", overrides);
				}
				futures.add(DataProvider.writeToPath(writer, GSON.toJsonTree(json), pathResolver.resolveJson(weapon.id())));
			}
			for (var ranged : ModEquipment.RANGED_WEAPONS) {
				if (ranged.weaponAttributesPreset == null || ranged.weaponAttributesPreset.isEmpty()) {
					continue;
				}
				Map<String, Object> json = new LinkedHashMap<>();
				json.put("parent", ranged.weaponAttributesPreset);
				futures.add(DataProvider.writeToPath(writer, GSON.toJsonTree(json), pathResolver.resolveJson(ranged.id())));
			}
			return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
		}

		@Override
		public String getName() {
			return "More RPG Items Better Combat Weapon Attributes";
		}
	}

	public static class ModRangedModelGenerator implements DataProvider {
		private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
		private final FabricDataOutput dataOutput;

		public ModRangedModelGenerator(FabricDataOutput dataOutput) {
			this.dataOutput = dataOutput;
		}

		@Override
		public CompletableFuture<?> run(DataWriter writer) {
			var pathResolver = this.dataOutput.getResolver(DataOutput.OutputType.RESOURCE_PACK, "models/item");
			var futures = new java.util.ArrayList<CompletableFuture<?>>();
			for (var ranged : ModEquipment.RANGED_WEAPONS) {
				String name = ranged.id().getPath();
				boolean isCrossbow = ranged.category == Equipment.WeaponType.RAPID_CROSSBOW
						|| ranged.category == Equipment.WeaponType.HEAVY_CROSSBOW;
				boolean isHeavyCrossbow = ranged.category == Equipment.WeaponType.HEAVY_CROSSBOW;
				String parent = isCrossbow
						? "morerpgitem:item/base/crossbow_32"
						: "morerpgitem:item/base/bow_32";

				var overrides = new java.util.ArrayList<Map<String, Object>>();
				var suffixes = new java.util.ArrayList<String>();
				if (isCrossbow) {
					overrides.add(override(Map.of("pulling", 1), name + "_pulling_0"));
					overrides.add(override(Map.of("pulling", 1, "pull", 0.58), name + "_pulling_1"));
					overrides.add(override(Map.of("pulling", 1, "pull", 1.0), name + "_pulling_2"));
					overrides.add(override(Map.of("charged", 1), name + "_arrow"));
					overrides.add(override(Map.of("charged", 1, "firework", 1), name + "_firework"));
					suffixes.addAll(java.util.List.of("pulling_0", "pulling_1", "pulling_2", "arrow", "firework"));
				} else {
					overrides.add(override(Map.of("pulling", 1), name + "_pulling_0"));
					overrides.add(override(Map.of("pulling", 1, "pull", 0.65), name + "_pulling_1"));
					overrides.add(override(Map.of("pulling", 1, "pull", 0.9), name + "_pulling_2"));
					suffixes.addAll(java.util.List.of("pulling_0", "pulling_1", "pulling_2"));
				}

				Map<String, Object> baseModel = new LinkedHashMap<>();
				baseModel.put("parent", parent);
				baseModel.put("textures", Map.of("layer0", MoreRpgItem.MOD_ID + ":item/" + name));
				if (isHeavyCrossbow) {
					baseModel.put("display", heavyCrossbowDisplay());
				}
				baseModel.put("overrides", overrides);
				futures.add(DataProvider.writeToPath(writer, GSON.toJsonTree(baseModel), pathResolver.resolveJson(ranged.id())));

				for (String suffix : suffixes) {
					Map<String, Object> subModel = new LinkedHashMap<>();
					subModel.put("parent", MoreRpgItem.MOD_ID + ":item/" + name);
					subModel.put("textures", Map.of("layer0", MoreRpgItem.MOD_ID + ":item/" + name + "_" + suffix));
					futures.add(DataProvider.writeToPath(
							writer,
							GSON.toJsonTree(subModel),
							pathResolver.resolveJson(MoreRpgItem.id(name + "_" + suffix))
					));
				}
			}
			return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
		}

		private static Map<String, Object> override(Map<String, Object> predicate, String modelPath) {
			Map<String, Object> entry = new LinkedHashMap<>();
			entry.put("predicate", predicate);
			entry.put("model", MoreRpgItem.MOD_ID + ":item/" + modelPath);
			return entry;
		}

		private static Map<String, Object> bowDisplay() {
			Map<String, Object> display = new LinkedHashMap<>();
			display.put("thirdperson_righthand", transform(new double[]{-80, 260, 50}, new double[]{-1, -2, 2.5}, new double[]{0.9, 0.9, 0.9}));
			display.put("thirdperson_lefthand", transform(new double[]{-80, -280, -50}, new double[]{-1, -2, 2.5}, new double[]{0.9, 0.9, 0.9}));
			display.put("firstperson_righthand", transform(new double[]{0, -90, 115}, new double[]{1.13, 3.2, 1.13}, new double[]{0.68, 0.68, 0.68}));
			display.put("firstperson_lefthand", transform(new double[]{0, 90, -115}, new double[]{1.13, 3.2, 1.13}, new double[]{0.68, 0.68, 0.68}));
			return display;
		}

		private static Map<String, Object> heavyCrossbowDisplay() {
			Map<String, Object> display = new LinkedHashMap<>();
			display.put("gui", transform(new double[]{0, 0, 0}, new double[]{0, 0, 0}, new double[]{1.35, 1.35, 1}));
			display.put("thirdperson_righthand", transform(new double[]{-90, 0, -60}, new double[]{2, 0.1, -3}, new double[]{1.85, 1.85, 0.9}));
			display.put("thirdperson_lefthand", transform(new double[]{-90, 0, 30}, new double[]{2, 0.1, -3}, new double[]{1.85, 1.85, 0.9}));
			display.put("firstperson_righthand", transform(new double[]{-90, 0, -55}, new double[]{1.13, 3.2, 1.13}, new double[]{1.36, 1.36, 0.68}));
			display.put("firstperson_lefthand", transform(new double[]{-90, 0, 35}, new double[]{1.13, 3.2, 1.13}, new double[]{1.36, 1.36, 0.68}));
			return display;
		}

		private static Map<String, Object> transform(double[] rotation, double[] translation, double[] scale) {
			Map<String, Object> t = new LinkedHashMap<>();
			t.put("rotation", rotation);
			t.put("translation", translation);
			t.put("scale", scale);
			return t;
		}

		@Override
		public String getName() {
			return "More RPG Items Ranged Bow/Crossbow Models";
		}
	}

	public static class ItemTagGenerator extends RPGSeriesDataGen.ItemTagGenerator {
		public ItemTagGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
			super(output, registriesFuture);
		}

		@Override
		protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
			var relicsTag = getOrCreateTagBuilder(ModItemTags.RELICS);
			var necklacesTag = getOrCreateTagBuilder(ModItemTags.NECKLACES);
			var ringsTag = getOrCreateTagBuilder(ModItemTags.RINGS);
			var backsTag = getOrCreateTagBuilder(ModItemTags.BACKS);
			var glovesTag = getOrCreateTagBuilder(ModItemTags.GLOVES);
			var hatsTag = getOrCreateTagBuilder(ModItemTags.HATS);
			var beltsTag = getOrCreateTagBuilder(ModItemTags.BELTS);

			Map<Identifier, Equipment.LootProperties> relicLootEntries = new LinkedHashMap<>();
			Map<Identifier, Equipment.LootProperties> jewelryLootEntries = new LinkedHashMap<>();
			for (var entry : ModRelics.ENTRIES) {
				if (entry.slotType() == ModRelics.SlotType.BACK) {
					backsTag.addOptional(entry.id());
					jewelryLootEntries.put(entry.id(), Equipment.LootProperties.of(entry.tier(), entry.lootTheme()));
				} else if (entry.slotType() == ModRelics.SlotType.GLOVE) {
					glovesTag.addOptional(entry.id());
					jewelryLootEntries.put(entry.id(), Equipment.LootProperties.of(entry.tier(), entry.lootTheme()));
				} else if (entry.slotType() == ModRelics.SlotType.HAT) {
					hatsTag.addOptional(entry.id());
					jewelryLootEntries.put(entry.id(), Equipment.LootProperties.of(entry.tier(), entry.lootTheme()));
				} else if (entry.slotType() == ModRelics.SlotType.BELT) {
					beltsTag.addOptional(entry.id());
					jewelryLootEntries.put(entry.id(), Equipment.LootProperties.of(entry.tier(), entry.lootTheme()));
				} else {
					relicsTag.addOptional(entry.id());
					relicLootEntries.put(entry.id(), Equipment.LootProperties.of(entry.tier(), entry.lootTheme()));
				}
			}
			if (!relicLootEntries.isEmpty()) {
				generateRelicTags(relicLootEntries);
			}

			for (var entry : ModJewelry.ENTRIES) {
				if (entry.type() == ModJewelry.Type.NECKLACE) {
					necklacesTag.addOptional(entry.id());
				} else {
					ringsTag.addOptional(entry.id());
				}
				jewelryLootEntries.put(entry.id(), Equipment.LootProperties.of(entry.tier(), entry.lootTheme()));
			}
			if (!jewelryLootEntries.isEmpty()) {
				generateAccessoryTags(jewelryLootEntries);
			}

			if (!ModEquipment.WEAPONS.isEmpty()) {
				generateWeaponTags(ModEquipment.WEAPONS);
			}
			if (!ModEquipment.RANGED_WEAPONS.isEmpty()) {
				var bowEntries = ModEquipment.RANGED_WEAPONS.stream()
						.map(entry -> new RPGSeriesDataGen.BowEntry(entry.id(), entry.category, entry.lootProperties))
						.toList();
				generateBowTags(bowEntries);
			}
			if (!ModEquipment.SHIELDS.isEmpty()) {
				var shieldEntries = ModEquipment.SHIELDS.stream()
						.map(entry -> new RPGSeriesDataGen.ShieldEntry(entry.id(), entry.lootProperties))
						.toList();
				generateShieldTags(shieldEntries);
			}
			if (!ModEquipment.ARMOR_SETS.isEmpty()) {
				generateArmorTags(ModEquipment.ARMOR_SETS);
			}

			var bardsLutes = getOrCreateTagBuilder(net.minecraft.registry.tag.TagKey.of(
					net.minecraft.registry.RegistryKeys.ITEM,
					Identifier.of("bards_rpg", "lutes")
			));
			bardsLutes.addOptional(ModEquipment.LUTE_OF_DESTRUCTION.id());
			bardsLutes.addOptional(ModEquipment.LUTE_OF_HEAVEN.id());

			var bardsLyres = getOrCreateTagBuilder(net.minecraft.registry.tag.TagKey.of(
					net.minecraft.registry.RegistryKeys.ITEM,
					Identifier.of("bards_rpg", "lyres")
			));
			bardsLyres.addOptional(ModEquipment.LYRE_OF_BURNING_SUN.id());
			bardsLyres.addOptional(ModEquipment.LYRE_OF_CHAOS.id());

			var bardsTwoMode = getOrCreateTagBuilder(net.minecraft.registry.tag.TagKey.of(
					net.minecraft.registry.RegistryKeys.ITEM,
					Identifier.of("bards_rpg", "two_mode_instrument")
			));
			bardsTwoMode.addOptional(ModEquipment.LUTE_OF_DESTRUCTION.id());
			bardsTwoMode.addOptional(ModEquipment.LUTE_OF_HEAVEN.id());
			bardsTwoMode.addOptional(ModEquipment.LYRE_OF_BURNING_SUN.id());
			bardsTwoMode.addOptional(ModEquipment.LYRE_OF_CHAOS.id());
		}
	}

	public static class ModelProvider extends FabricModelProvider {
		public ModelProvider(FabricDataOutput output) {
			super(output);
		}

		@Override
		public void generateBlockStateModels(BlockStateModelGenerator blockStateModelGenerator) {
		}

		@Override
		public void generateItemModels(ItemModelGenerator itemModelGenerator) {
			for (var entry : ModRelics.ENTRIES) {
				if (!entry.textureName().equals(entry.name())) {
					Models.GENERATED.upload(
							ModelIds.getItemModelId(entry.item().get()),
							TextureMap.layer0(MoreRpgItem.id("item/" + entry.textureName())),
							itemModelGenerator.writer
					);
				} else {
					itemModelGenerator.register(entry.item().get(), Models.GENERATED);
				}
			}
			for (var entry : ModJewelry.ENTRIES) {
				itemModelGenerator.register(entry.item().get(), Models.GENERATED);
			}
			for (var weapon : ModEquipment.WEAPONS) {
				if (weapon.item() != null) {
					String itemPath = weapon.id().getPath();
					if ("lyre_of_burning_sun".equals(itemPath)
							|| "lyre_of_chaos".equals(itemPath)
							|| "lute_of_destruction".equals(itemPath)
							|| "lute_of_heaven".equals(itemPath)) {
						Models.GENERATED.upload(
								ModelIds.getItemModelId(weapon.item()),
								TextureMap.layer0(MoreRpgItem.id("item/" + itemPath + "_inventory")),
								itemModelGenerator.writer
						);
					} else if (!hasCustom3DModel(itemPath)) {
						String baseModelParent = resolve2DWeaponBaseModel(itemPath);
						if (baseModelParent != null) {
							new net.minecraft.data.client.Model(
									java.util.Optional.of(MoreRpgItem.id(baseModelParent)),
									java.util.Optional.empty(),
									net.minecraft.data.client.TextureKey.LAYER0
							).upload(
									ModelIds.getItemModelId(weapon.item()),
									TextureMap.layer0(MoreRpgItem.id("item/" + itemPath)),
									itemModelGenerator.writer
							);
						} else {
							itemModelGenerator.register(weapon.item(), Models.HANDHELD);
						}
					}
				}
			}
			for (var armor : ModEquipment.ARMOR_SETS) {
				for (var piece : armor.armorSet().pieces()) {
					itemModelGenerator.register((net.minecraft.item.Item) piece, Models.GENERATED);
				}
			}
		}

		private static String resolve2DWeaponBaseModel(String itemPath) {
			return switch (itemPath) {
				case "anubis_sword", "osiris_sword" -> "item/base/witcher_sword_model";
				case "the_dinister", "clave_santi", "eclipse" -> "item/base/claymore_32";
				case "fafnir_red_sword" -> "item/base/claymore_24";
				case "longinus_glaive", "umbral_glaive" -> "item/base/glaive_32";
				case "rank_breaker", "sundered_sky" -> "item/base/spear_32";
				case "black_cleaver", "ravenous_hydra" -> "item/base/double_axe_32";
				case "curse_of_death", "phantom_dancer" -> "item/base/dagger_32";
				case "death_sickle", "essence_reaver" -> "item/base/sickle_32";
				case "gallant_rapier", "disciplined_rapier" -> "item/base/rapier_32";
				case "night_harvester", "tiamat", "gnoll_cleaver", "hyoga_edge" -> "item/base/axe_1h_32";
				default -> null;
			};
		}

		private static boolean hasCustom3DModel(String itemPath) {
			return switch (itemPath) {
				case "frost_hammer", "hullbreaker", "gore_drinker", "stripe_breaker",
						"black_hole_gauntlet", "devil_handshake",
						"blackfire_torch", "seraphs_embrace", "blizzard_rod", "gaia_power" -> true;
				default -> false;
			};
		}
	}

	public static class ModSpellGenerator extends SpellGenerator {
		public ModSpellGenerator(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
			super(dataOutput, registryLookup);
		}

		@Override
		public void generateSpells(Builder builder) {
			for (var entry : ModSpells.ENTRIES) {
				builder.add(entry.id(), entry.spell());
			}
		}
	}

	public static class ModSpellTagGenerator extends net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider<net.spell_engine.api.spell.Spell> {
		public ModSpellTagGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
			super(output, net.spell_engine.api.spell.registry.SpellRegistry.KEY, registriesFuture);
		}

		@Override
		protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
			var burningSunTag = getOrCreateTagBuilder(net.minecraft.registry.tag.TagKey.of(
					net.spell_engine.api.spell.registry.SpellRegistry.KEY,
					MoreRpgItem.id("weapon/lyre_of_burning_sun")
			));
			burningSunTag.addOptional(Identifier.of("bards_rpg", "natures_minne"));
			burningSunTag.addOptional(Identifier.of("bards_rpg", "song_of_celerity"));
			burningSunTag.addOptional(Identifier.of("bards_rpg", "canticle_of_the_tides"));
			burningSunTag.addOptional(Identifier.of("bards_rpg", "hymn_of_the_golden_light"));

			var chaosTag = getOrCreateTagBuilder(net.minecraft.registry.tag.TagKey.of(
					net.spell_engine.api.spell.registry.SpellRegistry.KEY,
					MoreRpgItem.id("weapon/lyre_of_chaos")
			));
			chaosTag.addOptional(Identifier.of("bards_rpg", "natures_minne"));
			chaosTag.addOptional(Identifier.of("bards_rpg", "song_of_celerity"));
			chaosTag.addOptional(Identifier.of("bards_rpg", "canticle_of_the_tides"));
			chaosTag.addOptional(Identifier.of("bards_rpg", "song_of_the_turning_sky"));

			var destructionLuteTag = getOrCreateTagBuilder(net.minecraft.registry.tag.TagKey.of(
					net.spell_engine.api.spell.registry.SpellRegistry.KEY,
					MoreRpgItem.id("weapon/lute_of_destruction")
			));
			destructionLuteTag.addOptional(Identifier.of("bards_rpg", "troubadours_minuet"));
			destructionLuteTag.addOptional(Identifier.of("bards_rpg", "wanderers_minuet"));
			destructionLuteTag.addOptional(Identifier.of("bards_rpg", "tale_of_the_dragonslayer"));
			destructionLuteTag.addOptional(Identifier.of("bards_rpg", "discordant_note"));

			var heavenLuteTag = getOrCreateTagBuilder(net.minecraft.registry.tag.TagKey.of(
					net.spell_engine.api.spell.registry.SpellRegistry.KEY,
					MoreRpgItem.id("weapon/lute_of_heaven")
			));
			heavenLuteTag.addOptional(Identifier.of("bards_rpg", "troubadours_minuet"));
			heavenLuteTag.addOptional(Identifier.of("bards_rpg", "wanderers_minuet"));
			heavenLuteTag.addOptional(Identifier.of("bards_rpg", "tale_of_the_dragonslayer"));
			heavenLuteTag.addOptional(Identifier.of("bards_rpg", "secret_sonata"));

			var blackfireTag = getOrCreateTagBuilder(net.minecraft.registry.tag.TagKey.of(
					net.spell_engine.api.spell.registry.SpellRegistry.KEY,
					MoreRpgItem.id("weapon/blackfire_torch")
			));
			blackfireTag.addOptional(Identifier.of("wizards", "arcane_blast"));
			blackfireTag.addOptional(Identifier.of("wizards", "fire_blast"));

			var blizzardTag = getOrCreateTagBuilder(net.minecraft.registry.tag.TagKey.of(
					net.spell_engine.api.spell.registry.SpellRegistry.KEY,
					MoreRpgItem.id("weapon/blizzard_rod")
			));
			blizzardTag.addOptional(Identifier.of("wizards", "frostbolt"));
			blizzardTag.addOptional(Identifier.of("elemental_wizards_rpg", "wind_air_cutter"));

			var gaiaTag = getOrCreateTagBuilder(net.minecraft.registry.tag.TagKey.of(
					net.spell_engine.api.spell.registry.SpellRegistry.KEY,
					MoreRpgItem.id("weapon/gaia_power")
			));
			gaiaTag.addOptional(Identifier.of("elemental_wizards_rpg", "aqua_water_whip"));
			gaiaTag.addOptional(Identifier.of("elemental_wizards_rpg", "terra_stone_spear"));
		}
	}

	private record PassiveName(String en, String vi) {
	}

	private static final Map<String, PassiveName> PASSIVE_NAMES = Map.ofEntries(
			// Relics
			Map.entry("item.morerpgitem.iceborn_gauntlet.passive", new PassiveName("Glacial Grasp", "Băng Giá Trói Buộc")),
			Map.entry("item.morerpgitem.gaunbow_companion.passive", new PassiveName("Critical Overdrive", "Quá Tải Chí Mạng")),
			Map.entry("item.morerpgitem.mage_armguard.passive", new PassiveName("Arcane Aegis", "Hộ Giáp Pháp Thuật")),
			Map.entry("item.morerpgitem.diadem_of_song.passive", new PassiveName("Resonant Aria", "Giai Điệu Hồi Sinh")),
			Map.entry("item.morerpgitem.diadem_of_guardian.passive", new PassiveName("Bulwark Stride", "Bước Chân Hộ Vệ")),
			Map.entry("item.morerpgitem.eternity_belt.passive", new PassiveName("Chrono Revival", "Tái Sinh Vĩnh Hằng")),
			// Melee Weapons
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.PASSIVE_TRANSLATION_KEY, new PassiveName("Dragon's Rend", "Long Trảo Xé Máu")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.LONGINUS_PASSIVE_TRANSLATION_KEY, new PassiveName("Armor Shatter", "Phá Giáp Liên Hoàn")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.DINISTER_PASSIVE_TRANSLATION_KEY, new PassiveName("Aegis Dispel", "Hộ Thuẫn Hóa Giải")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.RANK_BREAKER_PASSIVE_TRANSLATION_KEY, new PassiveName("Armor Piercing", "Xuyên Phá Giáp Trụ")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.CLAVE_SANTI_PASSIVE_TRANSLATION_KEY, new PassiveName("Sanctified Swiftness", "Tốc Hành Thánh Ân")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.CURSE_OF_DEATH_PASSIVE_TRANSLATION_KEY, new PassiveName("Soul Bounty", "Ấn Tróc Nã")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.FROST_HAMMER_PASSIVE_TRANSLATION_KEY, new PassiveName("Permafrost Strike", "Băng Chùy Nặng Nề")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.HULLBREAKER_PASSIVE_TRANSLATION_KEY, new PassiveName("Boarding Party", "Phá Thành Chấn Động")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.ECLIPSE_PASSIVE_TRANSLATION_KEY, new PassiveName("Ever Rising Moon", "Nguyệt Thực Dâng Trào")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.PHANTOM_DANCER_PASSIVE_TRANSLATION_KEY, new PassiveName("Spectral Waltz", "Vũ Điệu Ma Ảnh")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.SUNDERED_SKY_PASSIVE_TRANSLATION_KEY, new PassiveName("Lightshield Strike", "Thiên Kích Chí Mạng")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.UMBRAL_GLAIVE_PASSIVE_TRANSLATION_KEY, new PassiveName("Bane of the Undead", "Ám Ảnh Diệt Vong")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.DEATH_SICKLE_PASSIVE_TRANSLATION_KEY, new PassiveName("Grim Execution", "Lưỡi Hái Hành Quyết")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.ESSENCE_REAVER_PASSIVE_TRANSLATION_KEY, new PassiveName("Soul Siphon", "Hấp Thụ Tinh Hoa")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.NIGHT_HARVESTER_PASSIVE_TRANSLATION_KEY, new PassiveName("Soulrend", "Thu Hoạch Màn Đêm")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.TIAMAT_PASSIVE_TRANSLATION_KEY, new PassiveName("Cleave", "Chém Lan")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.GALLANT_RAPIER_PASSIVE_TRANSLATION_KEY, new PassiveName("Chivalrous Grace", "Phong Thái Hiệp Sĩ")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.DISCIPLINED_RAPIER_PASSIVE_TRANSLATION_KEY, new PassiveName("Measured Thrust", "Kiếm Pháp Chuẩn Mực")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.GORE_DRINKER_PASSIVE_TRANSLATION_KEY, new PassiveName("Thirsting Slash", "Huyết Trảm Cuồng Bạo")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.STRIPE_BREAKER_PASSIVE_TRANSLATION_KEY, new PassiveName("Halting Shockwave", "Phản Kích Xung Kích")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.GNOLL_CLEAVER_PASSIVE_TRANSLATION_KEY, new PassiveName("Savagery", "Cuồng Nộ Dã Thú")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.HYOGA_EDGE_PASSIVE_TRANSLATION_KEY, new PassiveName("Glacial Tempo", "Nhịp Điệu Băng Hà")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.BLACK_CLEAVER_PASSIVE_TRANSLATION_KEY, new PassiveName("Carve", "Rìu Đen Phá Giáp")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.RAVENOUS_HYDRA_PASSIVE_TRANSLATION_KEY, new PassiveName("Ravenous Cleave", "Huyết Xà Chém Lan")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.BLACK_HOLE_GAUNTLET_PASSIVE_TRANSLATION_KEY, new PassiveName("Singularity Burst", "Bùng Nổ Hố Đen")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.DEVIL_HANDSHAKE_PASSIVE_TRANSLATION_KEY, new PassiveName("Infernal Pact", "Khế Ước Tốc Độ")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.ANUBIS_SWORD_PASSIVE_TRANSLATION_KEY, new PassiveName("Jackal's Judgment", "Phán Quyết Thần Chết")),
			Map.entry(vao.morerpgitem.item.ModMeleeWeaponItem.OSIRIS_SWORD_PASSIVE_TRANSLATION_KEY, new PassiveName("Ascension of Osiris", "Thăng Hoa Vĩnh Cửu")),
			// Lyres, Lutes & Staffs
			Map.entry(vao.morerpgitem.item.ModStaffItem.LYRE_OF_BURNING_SUN_PASSIVE_KEY, new PassiveName("Solar Hymn", "Khúc Ca Thái Dương")),
			Map.entry(vao.morerpgitem.item.ModStaffItem.LYRE_OF_CHAOS_PASSIVE_KEY, new PassiveName("Discordant Grace", "Giai Điệu Hỗn Mang")),
			Map.entry(vao.morerpgitem.item.ModStaffItem.LUTE_OF_DESTRUCTION_PASSIVE_KEY, new PassiveName("Tempest Chord", "Hợp Âm Bão Tố")),
			Map.entry(vao.morerpgitem.item.ModStaffItem.LUTE_OF_HEAVEN_PASSIVE_KEY, new PassiveName("Celestial Meteor", "Thiên Thạch Giáng Lâm")),
			Map.entry(vao.morerpgitem.item.ModStaffItem.BLACKFIRE_TORCH_PASSIVE_KEY, new PassiveName("Blackfire Brand", "Dấu Ấn Hắc Hỏa")),
			Map.entry(vao.morerpgitem.item.ModStaffItem.SERAPHS_EMBRACE_PASSIVE_KEY, new PassiveName("Seraphic Blessing", "Thánh Ân Sấm Sét")),
			Map.entry(vao.morerpgitem.item.ModStaffItem.BLIZZARD_ROD_PASSIVE_KEY, new PassiveName("Winter's Gale", "Cuồng Phong Băng Giá")),
			Map.entry(vao.morerpgitem.item.ModStaffItem.GAIA_POWER_PASSIVE_KEY, new PassiveName("Elemental Harmony", "Cộng Hưởng Tự Nhiên")),
			// Ranged Weapons
			Map.entry(vao.morerpgitem.item.ModRangedCrossbowItem.MORTAL_REMINDER_PASSIVE_KEY, new PassiveName("Mortal Wounds", "Lời Nhắc Tử Thần")),
			Map.entry(vao.morerpgitem.item.ModRangedCrossbowItem.DOMINIKS_REGARDS_PASSIVE_KEY, new PassiveName("Giant Slayer", "Xuyên Thấu Kép")),
			Map.entry(vao.morerpgitem.item.ModRangedBowItem.ECLIPING_BOW_PASSIVE_KEY, new PassiveName("Moonshot", "Nguyệt Tiễn Siêu Tốc")),
			Map.entry(vao.morerpgitem.item.ModRangedBowItem.TERMINUS_PASSIVE_KEY, new PassiveName("Shadow & Light", "Ánh Sáng Và Bóng Tối")),
			Map.entry(vao.morerpgitem.item.ModHarpCrossbowItem.INFERNO_HARP_CROSSBOW_PASSIVE_KEY, new PassiveName("Infernal Cadence", "Nhịp Điệu Địa Ngục")),
			Map.entry(vao.morerpgitem.item.ModHarpCrossbowItem.VENOMINAGA_HARP_CROSSBOW_PASSIVE_KEY, new PassiveName("Venomous Nocturne", "Dạ Khúc Kịch Độc")),
			// Shields
			Map.entry(vao.morerpgitem.item.ModShieldItem.RADIANT_SHIELD_PASSIVE_KEY, new PassiveName("Radiant Bastion", "Thành Trì Quang Huy")),
			Map.entry(vao.morerpgitem.item.ModShieldItem.WILDFIRE_GENESIS_SHIELD_PASSIVE_KEY, new PassiveName("Wildfire Retaliation", "Ngọn Lửa Khởi Nguyên")),
			Map.entry(vao.morerpgitem.item.ModShieldItem.CELESTIAL_GUARD_SHIELD_PASSIVE_KEY, new PassiveName("Celestial Aegis", "Hộ Thuẫn Thiên Giới"))
	);

	private static final Map<String, String> WEAPON_NAMES_VI = Map.ofEntries(
			Map.entry("fafnir_red_sword", "Huyết Kiếm Fafnir"),
			Map.entry("longinus_glaive", "Thương Longinus"),
			Map.entry("the_dinister", "Thanh Kiếm Dinister"),
			Map.entry("rank_breaker", "Đại Kiếm Phá Giáp"),
			Map.entry("clave_santi", "Thánh Kiếm Clave Santi"),
			Map.entry("curse_of_death", "Lưỡi Kiếm Tử Nguyền"),
			Map.entry("frost_hammer", "Băng Chùy"),
			Map.entry("hullbreaker", "Chùy Phá Thành"),
			Map.entry("eclipse", "Nhật Nguyệt Kiếm"),
			Map.entry("phantom_dancer", "Song Đao Ma Ảnh"),
			Map.entry("sundered_sky", "Thương Xé Trời"),
			Map.entry("umbral_glaive", "Ám Nguyệt Đao"),
			Map.entry("death_sickle", "Lưỡi Hái Tử Thần"),
			Map.entry("essence_reaver", "Lưỡi Hái Tinh Hoa"),
			Map.entry("night_harvester", "Lưỡi Hái Màn Đêm"),
			Map.entry("tiamat", "Rìu Tiamat"),
			Map.entry("gallant_rapier", "Kiếm Liễu Hào Hoa"),
			Map.entry("disciplined_rapier", "Kiếm Liễu Kỷ Luật"),
			Map.entry("gore_drinker", "Huyết Ẩm Phủ"),
			Map.entry("stripe_breaker", "Chùy Phản Kích"),
			Map.entry("gnoll_cleaver", "Đao Cuồng Nộ Gnoll"),
			Map.entry("hyoga_edge", "Băng Kiếm Hyoga"),
			Map.entry("black_cleaver", "Rìu Đen"),
			Map.entry("ravenous_hydra", "Rìu Mãng Xà"),
			Map.entry("black_hole_gauntlet", "Găng Tay Hố Đen"),
			Map.entry("devil_handshake", "Cái Bắt Tay Của Quỷ"),
			Map.entry("lyre_of_burning_sun", "Đàn Lyre Thái Dương"),
			Map.entry("lyre_of_chaos", "Đàn Lyre Hỗn Mang"),
			Map.entry("anubis_sword", "Thần Kiếm Anubis"),
			Map.entry("osiris_sword", "Thần Kiếm Osiris"),
			Map.entry("lute_of_destruction", "Đàn Lute Hủy Diệt"),
			Map.entry("lute_of_heaven", "Đàn Lute Thiên Giới"),
			Map.entry("blackfire_torch", "Đuốc Hắc Hỏa"),
			Map.entry("seraphs_embrace", "Vòng Tay Thiên Sứ"),
			Map.entry("blizzard_rod", "Trượng Bão Tuyết"),
			Map.entry("gaia_power", "Quyền Trượng Gaia"),
			Map.entry("mortal_reminder", "Nỏ Lời Nhắc Tử Vong"),
			Map.entry("dominiks_regards", "Nỏ Thiện Ý Dominik"),
			Map.entry("ecliping_bow", "Cung Nguyệt Thực"),
			Map.entry("terminus", "Cung Terminus"),
			Map.entry("inferno_harp_crossbow", "Nỏ Đàn Hỏa Ngục"),
			Map.entry("venominaga_harp_crossbow", "Nỏ Đàn Độc Xà"),
			Map.entry("radiant_shield", "Khiên Quang Huy Radiant"),
			Map.entry("wildfire_genesis_shield", "Khiên Khởi Nguyên Hỏa Ngục"),
			Map.entry("celestial_guard_shield", "Khiên Thiên Giới")
	);

	public static class EnglishLangGenerator extends FabricLanguageProvider {
		protected EnglishLangGenerator(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
			super(dataOutput, "en_us", registryLookup);
		}

		@Override
		public void generateTranslations(RegistryWrapper.WrapperLookup wrapperLookup, TranslationBuilder builder) {
			builder.add(ModItemGroup.TRANSLATION_KEY, "More RPG Items");
			builder.add(ModItemGroup.WEAPONS_TRANSLATION_KEY, "More RPG Weapons");
			PASSIVE_NAMES.forEach((key, name) -> builder.add(key + ".name", name.en()));
			builder.add("gamerule." + ModGameRules.FRIENDLY_FIRE_NAME, "Friendly Fire");
			builder.add(
					"gamerule." + ModGameRules.FRIENDLY_FIRE_NAME + ".description",
					"Allows players and spells to damage other players. When enabled, heals and buffs do not affect players from other teams."
			);

			for (var entry : ModRelics.ENTRIES) {
				builder.add(entry.item().get().getTranslationKey(), entry.nameEn());
				if (entry.passiveTranslationKey() != null && entry.passiveEn() != null) {
					builder.add(entry.passiveTranslationKey(), entry.passiveEn());
				}
			}

			for (var entry : ModJewelry.ENTRIES) {
				builder.add(entry.item().get().getTranslationKey(), entry.nameEn());
			}

			for (var weapon : ModEquipment.WEAPONS) {
				if (weapon.item() != null && !weapon.translatedName().isEmpty()) {
					builder.add(weapon.item().getTranslationKey(), weapon.translatedName());
				}
			}
			for (var ranged : ModEquipment.RANGED_WEAPONS) {
				if (ranged.item() != null && !ranged.translatedName().isEmpty()) {
					builder.add(ranged.item().getTranslationKey(), ranged.translatedName());
				}
			}
			for (var shield : ModEquipment.SHIELDS) {
				if (shield.item() != null && !shield.translatedName().isEmpty()) {
					builder.add(shield.item().getTranslationKey(), shield.translatedName());
				}
			}
			builder.add("attribute.name.morerpgitem.armor_penetration", "Armor Penetration");
			builder.add("attribute.name.morerpgitem.armor_penetration_percentage", "Armor Penetration %");
			builder.add("message.morerpgitem.terminus_stacks", "Terminus Stacks: %s / %s");
			builder.add(
					vao.morerpgitem.item.ModRangedCrossbowItem.MORTAL_REMINDER_PASSIVE_KEY,
					"Passive: Arrows inflict Incinerate and Bleed (0.2% of target Max Health per second for 10s, 15s cooldown)."
			);
			builder.add(
					vao.morerpgitem.item.ModRangedCrossbowItem.DOMINIKS_REGARDS_PASSIVE_KEY,
					"Passive: Arrows pierce through 1 entity to hit the target behind it, with a 20% chance to fire an extra arrow."
			);
			builder.add(
					vao.morerpgitem.item.ModRangedBowItem.ECLIPING_BOW_PASSIVE_KEY,
					"Passive: Every 5s, your next arrow flies at 175% speed (missing a Living Entity does not consume the empowered shot)."
			);
			builder.add(
					vao.morerpgitem.item.ModRangedBowItem.TERMINUS_PASSIVE_KEY,
					"Passive: Each arrow hit grants +0.5 Armor Penetration and +0.025 Arrow Velocity (max 20 stacks). Resets if you miss a Living Entity or do not shoot for 5s."
			);
			builder.add(
					vao.morerpgitem.item.ModHarpCrossbowItem.INFERNO_HARP_CROSSBOW_PASSIVE_KEY,
					"Passive: Fires a 5-bolt converging volley. Each empowered shot grants +10% Spell Haste, +10% Spell Power, and +(Arcane Power / 100) Attack Speed to allies within 4x4, and marks targets to take +15% Ranged & Spell damage for 10s (20s cooldown when triggered)."
			);
			builder.add(
					vao.morerpgitem.item.ModHarpCrossbowItem.VENOMINAGA_HARP_CROSSBOW_PASSIVE_KEY,
					"Passive: Fires a 5-bolt converging volley. On hit, inflicts Poison IV and Armor Shred, grants +15% healing effectiveness for 10s, and heals allies within 4x4 for 20% Healing Power (20s cooldown when triggered)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.LYRE_OF_BURNING_SUN_PASSIVE_KEY,
					"Passive: (1) Skill or spell damage burns enemies and inflicts Incinerate (2s), and (2) has a 25% chance to heal you and allies within 4x4 for 15% Healing Power (10s cooldown after triggering effect 2)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.LYRE_OF_CHAOS_PASSIVE_KEY,
					"Passive: (1) Skill or spell damage inflicts Weakness I on enemies, and (2) has a 25% chance to heal you and allies within 4x4 for 10% Healing Power and grant +15% Evasion Chance (5s cooldown after triggering effect 2)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.LUTE_OF_DESTRUCTION_PASSIVE_KEY,
					"Passive: Skill or spell damage has a 25% chance to unleash an exploding wind charge that lightly knocks back and stuns the enemy for 0.5s, dealing (20% Arcane + 10% Healing) as Arcane damage (5s cooldown)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.LUTE_OF_HEAVEN_PASSIVE_KEY,
					"Passive: Skill or spell damage has a 25% chance to call down a magma meteor onto hit targets, dealing (50% Arcane + 10% Healing) as Arcane damage and reducing Armor and Magic Resistance by 1 for 6s (5s cooldown)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.BLACKFIRE_TORCH_PASSIVE_KEY,
					"Passive: Arcane or Fire damage has a 20% chance to burn hit targets for 6s, dealing 10% Arcane Power (for Arcane) or 10% Fire Power (for Fire) per second (shared 15s cooldown)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.SERAPHS_EMBRACE_PASSIVE_KEY,
					"Passive: Healing allies has a 20% chance to grant them (10% Healing Power) Absorption hearts (30s cooldown). Dealing damage has a 20% chance to call down lightning dealing (25% Lightning Power)% of targets' max HP as Lightning damage (30s cooldown)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.BLIZZARD_ROD_PASSIVE_KEY,
					"Passive: Frost damage has a 20% chance to inflict Slowness III for 5s and deal 60% Frost Power bonus damage (15s CD). Air damage has a 20% chance to grant +15% Spell Crit Chance, knock targets up 5 blocks, and inflict Mining Fatigue III for 4s (15s CD)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.GAIA_POWER_PASSIVE_KEY,
					"Passive: Earth damage has a 20% chance to inflict Poison III and Softened for 5s (20s CD). Water damage has a 20% chance to grant +20% Spell Haste for 5s, knock targets back 3 blocks, and inflict Weakness III for 5s (20s CD)."
			);
			builder.add(
					vao.morerpgitem.item.ModShieldItem.RADIANT_SHIELD_PASSIVE_KEY,
					"Passive: On shield block, 30% chance to reduce the attacker's Attack Speed by 20% and increase healing received by +10% for you and allies within 4x4 for 5s (10s cooldown)."
			);
			builder.add(
					vao.morerpgitem.item.ModShieldItem.WILDFIRE_GENESIS_SHIELD_PASSIVE_KEY,
					"Passive: On shield block, 30% chance to grant Strength II to you and allies within 4x4 and inflict Incinerate on the attacker for 5s (10s cooldown)."
			);
			builder.add(
					vao.morerpgitem.item.ModShieldItem.CELESTIAL_GUARD_SHIELD_PASSIVE_KEY,
					"Passive: On shield block, 30% chance to grant +3 Armor Toughness and 25% Damage Reduction to you and allies within 4x4 for 5s (10s cooldown)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.ANUBIS_SWORD_PASSIVE_TRANSLATION_KEY,
					"Passive: Deals +30% bonus damage to targets at or below 50% HP (10s cooldown). Normal attacks deal bonus damage against Silver Vulnerable targets (1s cooldown)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.OSIRIS_SWORD_PASSIVE_TRANSLATION_KEY,
					"Passive: Normal attacks grant +2% Attack Damage, +2% Lifesteal, and +1% Armor Penetration, stacking up to 12 times (1s cooldown between stacks). Expires after 3s without attacking."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.PASSIVE_TRANSLATION_KEY,
					"Passive: Attacks deal 1% of the target's current Health as bonus damage (1s cooldown)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.LONGINUS_PASSIVE_TRANSLATION_KEY,
					"Passive: Shatter: Each attack reduces target armor by 6% in 5s, up to 5 stacks. (Cooldown: 0.3s)"
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.DINISTER_PASSIVE_TRANSLATION_KEY,
					"Passive: Dispel: Attacks have a 20% chance to grant 20% damage reduction for 5s. (Cooldown: 20s)"
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.RANK_BREAKER_PASSIVE_TRANSLATION_KEY,
					"Passive: Armor Break: Attacks ignore 8.5 of the target's Armor."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.CLAVE_SANTI_PASSIVE_TRANSLATION_KEY,
					"Passive: Gift of the Swift: Critical hits grant +20% Movement Speed for 2s."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.CURSE_OF_DEATH_PASSIVE_TRANSLATION_KEY,
					"Passive: Incinerate Curse: Skill or spell damage inflicts Incinerate for 5s. Critical normal attacks against Incinerated targets deal +20% Critical Damage (Cooldown: 8s)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.FROST_HAMMER_PASSIVE_TRANSLATION_KEY,
					"Passive: Attacks slow the target by 20% and grant +10% Movement Speed for 2s. Normal attacks deal +20% Attack Damage as bonus damage (Cooldown: 6.5s)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.HULLBREAKER_PASSIVE_TRANSLATION_KEY,
					"Passive: Grants +2 Armor and +2 Armor Toughness to allies within 5x5 blocks. Every 5th attack launches enemies in a 3x3 area around the target 4 blocks upward and deals bonus damage equal to 20% of your Max Health."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.ECLIPSE_PASSIVE_TRANSLATION_KEY,
					"Passive: Rising Moon: Every 3rd normal attack deals +20% Attack Damage and grants golden Absorption hearts equal to 10% of your Attack Damage for 5s (Cooldown: 20s)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.PHANTOM_DANCER_PASSIVE_TRANSLATION_KEY,
					"Passive: Grants Critical Chance and Evasion Chance equal to 4% per Attack Speed, and allows passing through entities."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.SUNDERED_SKY_PASSIVE_TRANSLATION_KEY,
					"Passive: Every 4s, your next attack is a guaranteed Critical Strike and restores 20% of your missing Health."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.UMBRAL_GLAIVE_PASSIVE_TRANSLATION_KEY,
					"Passive: Umbra: When it is dark or under shelter, gains +10% Attack Damage and deals +10% bonus damage to Undead mobs."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.DEATH_SICKLE_PASSIVE_TRANSLATION_KEY,
					"Passive: Using the Swipe skill executes hit enemies at or below 10% Max Health (max 200 execute damage)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.ESSENCE_REAVER_PASSIVE_TRANSLATION_KEY,
					"Passive: Killing a mob immediately reduces current active spell and skill cooldowns by 10%."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.NIGHT_HARVESTER_PASSIVE_TRANSLATION_KEY,
					"Passive: Attacks inflict Incinerate for 4s. Attacking an Incinerated enemy stuns them for 1s and grants +1 Attack Range for 4s (Cooldown: 8s)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.TIAMAT_PASSIVE_TRANSLATION_KEY,
					"Passive: Normal attacks deal 30% of your Attack Damage to enemies within 1 block around the target (Cooldown: 2s)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.GALLANT_RAPIER_PASSIVE_TRANSLATION_KEY,
					"Passive: Normal attacks have a 10% chance to restore 10% of your Max Health (3s cooldown after activation)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.DISCIPLINED_RAPIER_PASSIVE_TRANSLATION_KEY,
					"Passive: Every 4th normal attack deals bonus damage equal to 3% of the target's Max Health (Cooldown: 15s)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.GORE_DRINKER_PASSIVE_TRANSLATION_KEY,
					"Passive: Normal attacks deal damage equal to 30% of your Armor to enemies within 1 block around the target (Cooldown: 2s)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.STRIPE_BREAKER_PASSIVE_TRANSLATION_KEY,
					"Passive: Blocking an attack with a shield grants +50% Movement Speed for 3s and deals 10% of your Attack Damage within 2 blocks around you (Cooldown: 10s)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.GNOLL_CLEAVER_PASSIVE_TRANSLATION_KEY,
					"Passive: Every 3rd consecutive normal attack grants +1% Rage Power (stacks up to 5 times). Resets stacks and counter after 3s without attacking."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.HYOGA_EDGE_PASSIVE_TRANSLATION_KEY,
					"Passive: Attacks slow enemies by 15% for 3s and grant +0.05 Attack Speed per hit (stacks up to 5 times; expires after 3s without attacking)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.BLACK_CLEAVER_PASSIVE_TRANSLATION_KEY,
					"Passive: Shatter: Each attack reduces target Armor by 6% for 5s, up to 5 stacks (Cooldown: 0.3s)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.RAVENOUS_HYDRA_PASSIVE_TRANSLATION_KEY,
					"Passive: Normal attacks deal 30% of your Attack Damage to enemies within 1 block around the target (Cooldown: 2s)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.BLACK_HOLE_GAUNTLET_PASSIVE_TRANSLATION_KEY,
					"Passive: Every 2nd consecutive normal attack deals 20% of your combined Arcane Power and Soul Power as bonus Arcane damage."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.DEVIL_HANDSHAKE_PASSIVE_TRANSLATION_KEY,
					"Passive: Normal attacks grant +5% Attack Speed and +5% Movement Speed (stacks up to 5 times; resets after 3s without a normal attack)."
			);

			for (var entry : ModSpells.ENTRIES) {
				var id = entry.id();
				builder.add("spell." + id.getNamespace() + "." + id.getPath() + ".name", entry.titleEn());
				builder.add("spell." + id.getNamespace() + "." + id.getPath() + ".description", entry.descriptionEn());
			}

			for (var entry : ModEffects.ENTRIES) {
				builder.add(entry.effect.getTranslationKey(), entry.title);
				builder.add(entry.effect.getTranslationKey() + ".description", entry.description);
			}
		}
	}

	public static class VietnameseLangGenerator extends FabricLanguageProvider {
		protected VietnameseLangGenerator(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
			super(dataOutput, "vi_vn", registryLookup);
		}

		@Override
		public void generateTranslations(RegistryWrapper.WrapperLookup wrapperLookup, TranslationBuilder builder) {
			builder.add(ModItemGroup.TRANSLATION_KEY, "Vật Phẩm RPG");
			builder.add(ModItemGroup.WEAPONS_TRANSLATION_KEY, "Vũ Khí RPG");
			builder.add("spell.tooltip.container.list.passives", "Nội tại:");
			builder.add("spell.tooltip.hold_for_details", "[%1$s] để xem chi tiết");
			PASSIVE_NAMES.forEach((key, name) -> builder.add(key + ".name", name.vi()));
			builder.add("gamerule." + ModGameRules.FRIENDLY_FIRE_NAME, "Sát Thương Đồng Đội (Friendly Fire)");
			builder.add(
					"gamerule." + ModGameRules.FRIENDLY_FIRE_NAME + ".description",
					"Cho phép người chơi và phép thuật gây sát thương lên người chơi khác. Khi bật, hồi máu và hiệu ứng có lợi sẽ không áp dụng lên người chơi khác đội."
			);

			for (var entry : ModRelics.ENTRIES) {
				builder.add(entry.item().get().getTranslationKey(), entry.nameVi());
				if (entry.passiveTranslationKey() != null && entry.passiveVi() != null) {
					builder.add(entry.passiveTranslationKey(), entry.passiveVi());
				}
			}

			for (var entry : ModJewelry.ENTRIES) {
				builder.add(entry.item().get().getTranslationKey(), entry.nameVi());
			}

			for (var weapon : ModEquipment.WEAPONS) {
				if (weapon.item() != null && !weapon.translatedName().isEmpty()) {
					builder.add(weapon.item().getTranslationKey(), WEAPON_NAMES_VI.getOrDefault(weapon.id().getPath(), weapon.translatedName()));
				}
			}
			for (var ranged : ModEquipment.RANGED_WEAPONS) {
				if (ranged.item() != null && !ranged.translatedName().isEmpty()) {
					builder.add(ranged.item().getTranslationKey(), WEAPON_NAMES_VI.getOrDefault(ranged.id().getPath(), ranged.translatedName()));
				}
			}
			for (var shield : ModEquipment.SHIELDS) {
				if (shield.item() != null && !shield.translatedName().isEmpty()) {
					builder.add(shield.item().getTranslationKey(), WEAPON_NAMES_VI.getOrDefault(shield.id().getPath(), shield.translatedName()));
				}
			}
			builder.add("attribute.name.morerpgitem.armor_penetration", "Xuyên Giáp");
			builder.add("attribute.name.morerpgitem.armor_penetration_percentage", "Xuyên Giáp (%)");
			builder.add("message.morerpgitem.terminus_stacks", "Cộng dồn Terminus: %s / %s");
			builder.add(
					vao.morerpgitem.item.ModRangedCrossbowItem.MORTAL_REMINDER_PASSIVE_KEY,
					"Nội tại: Mũi tên gây hiệu ứng Truy Hồn và Chảy Máu (gây 0.2% Máu tối đa địch thành sát thương mỗi giây trong 10 giây, hồi chiêu 15 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModRangedCrossbowItem.DOMINIKS_REGARDS_PASSIVE_KEY,
					"Nội tại: Mũi tên có thể xuyên qua 1 mục tiêu để đánh trúng kẻ địch phía sau, và có 20% tỷ lệ bắn thêm 1 mũi tên."
			);
			builder.add(
					vao.morerpgitem.item.ModRangedBowItem.ECLIPING_BOW_PASSIVE_KEY,
					"Nội tại: Mũi tên đầu tiên bắn ra có tốc độ bay 175% (hồi chiêu 5 giây; bắn trượt mục tiêu sống sẽ không mất phát bắn cường hóa)."
			);
			builder.add(
					vao.morerpgitem.item.ModRangedBowItem.TERMINUS_PASSIVE_KEY,
					"Nội tại: Mỗi mũi tên trúng mục tiêu sống tăng 0.5 Xuyên Giáp và 0.025 tốc độ mũi tên (tối đa 20 lần). Đặt lại về 0 nếu không bắn trong 5 giây hoặc bắn trượt."
			);
			builder.add(
					vao.morerpgitem.item.ModHarpCrossbowItem.INFERNO_HARP_CROSSBOW_PASSIVE_KEY,
					"Nội tại: Bắn 5 tia hội tụ về 1 điểm. Mỗi lần bắn sẽ buff 10% Tốc Độ Thi Triển, 10% Sức Mạnh Phép Thuật, (Sức Mạnh Bí Thuật / 100) Tốc Đánh cho đồng minh quanh 4x4 và khiến mục tiêu nhận thêm 15% sát thương Tầm Xa và Phép Thuật trong 10 giây (20 giây hồi chiêu nếu kích hoạt được đòn bắn cường hóa)."
			);
			builder.add(
					vao.morerpgitem.item.ModHarpCrossbowItem.VENOMINAGA_HARP_CROSSBOW_PASSIVE_KEY,
					"Nội tại: Bắn 5 tia hội tụ về 1 điểm. Bắn trúng địch gây Độc IV và Phá Giáp, buff thêm 15% hiệu quả hồi máu trong 10 giây kèm hồi 20% Sức Mạnh Hồi Phục máu cho đồng minh quanh 4x4 (20 giây hồi nếu kích hoạt được đòn bắn cường hóa)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.LYRE_OF_BURNING_SUN_PASSIVE_KEY,
					"Nội tại: (1) Gây sát thương kỹ năng (từ skill hoặc spell) sẽ đốt địch và Truy Hồn (2 giây) và (2) có 25% khả năng hồi 15% Sức Mạnh Hồi Phục máu cho bản thân và đồng minh trong 4x4 (Hồi chiêu: 10 giây sau khi kích hoạt hiệu ứng thứ 2)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.LYRE_OF_CHAOS_PASSIVE_KEY,
					"Nội tại: (1) Gây sát thương kỹ năng (từ skill hoặc spell) sẽ gây Yếu I cho địch và (2) có 25% hồi 10% Sức Mạnh Hồi Phục máu kèm tăng 15% Tỉ Lệ Né Tránh cho bản thân và đồng minh quanh 4x4 (Hồi chiêu: 5 giây sau khi kích hoạt hiệu ứng thứ 2)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.LUTE_OF_DESTRUCTION_PASSIVE_KEY,
					"Nội tại: Gây sát thương kỹ năng có 25% phóng ra windcharge phát nổ, đẩy lùi địch nhẹ và choáng 0.5 giây, gây (20% Bí Thuật + 10% Hồi Phục) thành sát thương Bí Thuật (Hồi chiêu: 5 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.LUTE_OF_HEAVEN_PASSIVE_KEY,
					"Nội tại: Gây sát thương kỹ năng có 25% gọi thiên thạch (Magma Block) rơi vào các mục tiêu trúng đòn, gây (50% Bí Thuật + 10% Hồi Phục) thành sát thương Bí Thuật và giảm 1 Giáp / 1 Kháng Phép trong 6 giây (Hồi chiêu: 5 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.ANUBIS_SWORD_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Gây thêm 30% sát thương lên mục tiêu <=50% máu (Hồi chiêu: 10 giây). Đòn đánh thường gây thêm sát thương lên mục tiêu bị dính Silver Vulnerable (Hồi chiêu: 1 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.BLACKFIRE_TORCH_PASSIVE_KEY,
					"Nội tại: Gây sát thương Arcane hoặc Fire có 20% đốt máu mục tiêu dính chiêu trong 6 giây, mỗi giây gây 10% Arcane Power (Arcane) hoặc 10% Fire Power (Fire) (Hồi chiêu chung: 15 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.SERAPHS_EMBRACE_PASSIVE_KEY,
					"Nội tại: Hồi máu đồng đội có 20% cấp thêm (10% Healing Power) tim vàng (CD: 30 giây). Gây sát thương lên địch có 20% triệu hồi sét gây (25% Lightning Power)% máu tối đa của mục tiêu thành sát thương (CD: 30 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.BLIZZARD_ROD_PASSIVE_KEY,
					"Nội tại: Sát thương Frost có 20% Làm chậm 3 trong 5 giây và gây thêm 60% Frost Power sát thương (CD: 15 giây). Sát thương Air có 20% nhận +15% tỉ lệ chí mạng phép, hất tung mục tiêu 5 block và gây Fatigue 3 trong 4 giây (CD: 15 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModStaffItem.GAIA_POWER_PASSIVE_KEY,
					"Nội tại: Sát thương Earth có 20% gây Độc 3 và Làm Mềm mục tiêu trong 5 giây (CD: 20 giây). Sát thương Water có 20% nhận +20% Spell Haste trong 5 giây, đẩy lùi mục tiêu 3 block và gây Yếu đuối 3 trong 5 giây (CD: 20 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModShieldItem.RADIANT_SHIELD_PASSIVE_KEY,
					"Nội tại: Khi chặn đòn đánh có 30% khiến kẻ ra đòn bị giảm 20% Tốc Đánh và tăng 10% khả năng hồi phục cho bản thân cùng đồng minh quanh 4x4 trong 5 giây (Hồi chiêu: 10 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModShieldItem.WILDFIRE_GENESIS_SHIELD_PASSIVE_KEY,
					"Nội tại: Khi chặn đòn đánh có 30% cấp Strength II cho bản thân cùng đồng minh quanh 4x4 và gắn Tróc Nã lên kẻ ra đòn trong 5 giây (Hồi chiêu: 10 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModShieldItem.CELESTIAL_GUARD_SHIELD_PASSIVE_KEY,
					"Nội tại: Khi chặn đòn đánh có 30% cấp +3 Độ Cứng Giáp và 25% Miễn Thương cho bản thân cùng đồng minh quanh 4x4 trong 5 giây (Hồi chiêu: 10 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.OSIRIS_SWORD_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Đòn đánh thường tăng 2% sát thương đòn đánh, 2% hút máu và 1% xuyên giáp, cộng dồn tối đa 12 lần (Hồi chiêu: 1 giây giữa các lần cộng dồn). Không đánh trong 3 giây sẽ mất hết buff."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.PASSIVE_TRANSLATION_KEY,
					"Nội tại: Đòn đánh gây thêm 1% máu hiện tại của mục tiêu thành sát thương thêm (1 giây hồi)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.LONGINUS_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Phá Vỡ: Mỗi đòn đánh giảm 6% Giáp của mục tiêu trong 5 giây, tối đa 5 cộng dồn. (Hồi chiêu: 0.3 giây)"
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.DINISTER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Hóa Giải: Các đòn đánh có 20% cơ hội cho chủ nhân 20% miễn thương trong 5 giây. (Hồi chiêu: 20 giây)"
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.RANK_BREAKER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Xuyên Giáp: Đòn đánh bỏ qua 8.5 Giáp của đối phương."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.CLAVE_SANTI_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Tốc Hành Thánh Ân: Sau khi chí mạng tăng 20% tốc chạy trong 2 giây."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.CURSE_OF_DEATH_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Ấn Tróc Nã: Gây sát thương bằng kỹ năng hoặc phép sẽ gắn Tróc Nã lên địch trong 5 giây. Đòn đánh thường chí mạng lên địch dính Tróc Nã được cộng thêm 20% sát thương chí mạng (Hồi chiêu: 8 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.FROST_HAMMER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Đòn đánh làm chậm đối phương 20% và tăng 10% tốc chạy trong 2 giây. Đòn đánh thường gây thêm 20% Sát thương vật lý (Hồi chiêu: 6.5 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.HULLBREAKER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Tăng 2 Giáp và 2 Độ Cứng Giáp cho đồng minh quanh vùng 5x5 block. Mỗi đòn đánh thứ 5 hất tung vùng 3x3 quanh mục tiêu lên cao 4 block và gây sát thương thêm bằng 20% Máu tối đa của bản thân."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.ECLIPSE_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Rising Moon: Cứ mỗi 3 đòn đánh thường sẽ gây thêm 20% Sát thương vật lý và nhận tim vàng bằng 10% Sát thương vật lý bản thân trong 5 giây (Hồi chiêu: 20 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.PHANTOM_DANCER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Nhận tỷ lệ chí mạng và tỷ lệ né đòn bằng 4% mỗi điểm Tốc độ đánh, đồng thời có thể đi xuyên thực thể."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.SUNDERED_SKY_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Đòn đánh đầu tiên sau 4 giây chắc chắn chí mạng và hồi 20% lượng máu đã mất."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.UMBRAL_GLAIVE_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Umbra: Khi trời tối hoặc đứng dưới mái che sẽ tăng 10% Sát thương vật lý và gây thêm 10% sát thương lên quái Undead."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.DEATH_SICKLE_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Dùng kỹ năng Swipe sẽ kết liễu kẻ địch trúng chiêu còn từ 10% Máu tối đa trở xuống (sát thương kết liễu tối đa là 200)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.ESSENCE_REAVER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Sau khi tiêu diệt 1 quái vật sẽ giảm ngay 10% thời gian hồi còn lại của các kỹ năng và phép đang hồi."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.NIGHT_HARVESTER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Đòn đánh trúng địch sẽ gắn hiệu ứng Tróc Nã trong 4 giây. Tấn công kẻ địch đang dính Tróc Nã sẽ làm choáng 1 giây và tăng 1 tầm đánh trong 4 giây (Hồi chiêu: 8 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.TIAMAT_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Đòn đánh thường gây thêm 30% Sát thương vật lý ra xung quanh 1 block quanh mục tiêu (Hồi chiêu: 2 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.GALLANT_RAPIER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Mỗi đòn đánh thường có 10% tỷ lệ hồi 10% Máu tối đa (Hồi chiêu: 3 giây sau khi kích hoạt)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.DISCIPLINED_RAPIER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Mỗi đòn đánh thường thứ 4 gây thêm 3% Máu tối đa của mục tiêu thành sát thương (Hồi chiêu: 15 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.GORE_DRINKER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Đòn đánh thường gây thêm sát thương bằng 30% Giáp ra xung quanh 1 block quanh mục tiêu (Hồi chiêu: 2 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.STRIPE_BREAKER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Sau khi dựng khiên đỡ được 1 đòn đánh sẽ tăng 50% tốc chạy trong 3 giây và gây 10% Sát thương vật lý ra xung quanh bản thân 2 block (Hồi chiêu: 10 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.GNOLL_CLEAVER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Mỗi 3 đòn đánh thường liên tiếp tăng 1% Rage Power (cộng dồn tối đa 5 lần). Không tấn công trong 3 giây sẽ mất hiệu ứng và đặt lại bộ đếm."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.HYOGA_EDGE_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Đòn đánh làm chậm kẻ địch 15% trong 3 giây và tăng 0.05 tốc độ đánh mỗi đòn (cộng dồn tối đa 5 lần; mất hiệu ứng nếu không tấn công trong 3 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.BLACK_CLEAVER_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Phá Vỡ: Mỗi đòn đánh giảm 6% Giáp của mục tiêu trong 5 giây, tối đa 5 cộng dồn (Hồi chiêu: 0.3 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.RAVENOUS_HYDRA_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Đòn đánh thường gây thêm 30% Sát thương vật lý ra xung quanh 1 block quanh mục tiêu (Hồi chiêu: 2 giây)."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.BLACK_HOLE_GAUNTLET_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Đòn đánh thường thứ 2 liên tiếp gây thêm sát thương Bí Thuật (Arcane) bằng 20% tổng Arcane Power và Soul Power."
			);
			builder.add(
					vao.morerpgitem.item.ModMeleeWeaponItem.DEVIL_HANDSHAKE_PASSIVE_TRANSLATION_KEY,
					"Nội tại: Mỗi đòn đánh thường tăng 5% Tốc độ đánh và 5% Tốc chạy (cộng dồn tối đa 5 lần; đặt lại về 0 sau 3 giây không đánh thường)."
			);

			for (var entry : ModSpells.ENTRIES) {
				var id = entry.id();
				builder.add("spell." + id.getNamespace() + "." + id.getPath() + ".name", entry.titleVi());
				builder.add("spell." + id.getNamespace() + "." + id.getPath() + ".description", entry.descriptionVi());
			}

			for (var entry : ModEffects.ENTRIES) {
				var vi = ModEffects.VIETNAMESE_TRANSLATIONS.get(entry.id);
				if (vi != null) {
					builder.add(entry.effect.getTranslationKey(), vi.title());
					builder.add(entry.effect.getTranslationKey() + ".description", vi.description());
				}
			}
		}
	}
}
