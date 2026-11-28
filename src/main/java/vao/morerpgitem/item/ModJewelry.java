package vao.morerpgitem.item;

import com.google.common.base.Suppliers;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.spell_engine.Platform;
import net.spell_engine.api.spell.SpellDataComponents;
import net.spell_engine.api.spell.container.SpellContainer;
import org.jetbrains.annotations.Nullable;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.config.JewelryConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Registry of RPG Series rings and necklaces configured via {@code jewelry_v1.json}.
 */
public class ModJewelry {
	public enum Type {
		NECKLACE,
		RING
	}

	public static final List<Entry> ENTRIES = new ArrayList<>();

	public static Entry add(Entry entry) {
		ENTRIES.add(entry);
		return entry;
	}

	public static final class Entry {
		private final int tier;
		private final Type type;
		private final String name;
		private final String nameEn;
		private final String nameVi;
		private String lootTheme = "generic";
		@Nullable
		private String requiredMod = null;
		@Nullable
		private String loreKey = null;
		@Nullable
		private SpellContainer spellContainer = null;
		private JewelryConfig.Item config;
		private final Supplier<Item> item;

		public Entry(int tier, Type type, String name, String nameEn, String nameVi, JewelryConfig.Item config) {
			this.tier = tier;
			this.type = type;
			this.name = name;
			this.nameEn = nameEn;
			this.nameVi = nameVi;
			this.config = config;

			this.item = Suppliers.memoize(() -> {
				var settings = new Item.Settings().maxCount(1);
				if (tier >= 3) {
					settings = settings.fireproof();
				}
				var rarity = rarityFromTier(tier);
				if (rarity != Rarity.COMMON) {
					settings = settings.rarity(rarity);
				}
				if (this.spellContainer != null) {
					settings = settings.component(SpellDataComponents.SPELL_CONTAINER, this.spellContainer);
				}

				var selected = this.config.selectedAttributes();
				var attributesComponent = (selected != null && !selected.isEmpty())
						? JewelryConfig.toAttributesComponent(MoreRpgItem.id(name), selected)
						: null;

				if (MoreRpgItem.useTrinkets()) {
					return new JewelryTrinketItem(settings, attributesComponent, this.loreKey);
				}
				if (attributesComponent != null) {
					settings = settings.attributeModifiers(attributesComponent);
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

		public Type type() {
			return type;
		}

		public Identifier id() {
			return MoreRpgItem.id(name);
		}

		public String name() {
			return name;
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

		public JewelryConfig.Item config() {
			return config;
		}

		public Supplier<Item> item() {
			return item;
		}

		public Entry config(JewelryConfig.Item config) {
			this.config = config;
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

		public Entry lore(String loreKey) {
			this.loreKey = loreKey;
			return this;
		}

		public Entry spell(SpellContainer spellContainer) {
			this.spellContainer = spellContainer;
			return this;
		}

		public boolean shouldRegister(boolean ignoreRequiredMods) {
			if (ignoreRequiredMods || this.requiredMod == null || this.requiredMod.isEmpty()) {
				return true;
			}
			return Platform.util().isModLoaded(this.requiredMod);
		}
	}

	public static void register(Map<String, JewelryConfig.Item> configItems, boolean ignoreRequiredMods) {
		for (var entry : ENTRIES) {
			var key = entry.id().toString();
			var configured = configItems.get(key);
			if (configured != null) {
				entry.config(configured);
			} else {
				configItems.put(key, entry.config());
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
