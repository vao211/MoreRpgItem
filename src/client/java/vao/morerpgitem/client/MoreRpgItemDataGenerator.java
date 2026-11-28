package vao.morerpgitem.client;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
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
		pack.addProvider(ModSpellGenerator::new);
		pack.addProvider(EnglishLangGenerator::new);
		pack.addProvider(VietnameseLangGenerator::new);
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
			if (!ModEquipment.ARMOR_SETS.isEmpty()) {
				generateArmorTags(ModEquipment.ARMOR_SETS);
			}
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
					itemModelGenerator.register(weapon.item(), Models.HANDHELD);
				}
			}
			for (var armor : ModEquipment.ARMOR_SETS) {
				for (var piece : armor.armorSet().pieces()) {
					itemModelGenerator.register((net.minecraft.item.Item) piece, Models.GENERATED);
				}
			}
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

	public static class EnglishLangGenerator extends FabricLanguageProvider {
		protected EnglishLangGenerator(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
			super(dataOutput, "en_us", registryLookup);
		}

		@Override
		public void generateTranslations(RegistryWrapper.WrapperLookup wrapperLookup, TranslationBuilder builder) {
			builder.add(ModItemGroup.TRANSLATION_KEY, "More RPG Items");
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
