package vao.morerpgitem.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;
import vao.morerpgitem.MoreRpgItem;

/**
 * Creative mode item groups for More RPG Items trinkets/relics and weapons.
 */
public final class ModItemGroup {
	public static final RegistryKey<ItemGroup> KEY = RegistryKey.of(
			Registries.ITEM_GROUP.getKey(),
			MoreRpgItem.id("generic")
	);
	public static final String TRANSLATION_KEY = "itemGroup." + MoreRpgItem.MOD_ID + ".generic";

	public static final RegistryKey<ItemGroup> WEAPONS_KEY = RegistryKey.of(
			Registries.ITEM_GROUP.getKey(),
			MoreRpgItem.id("weapons")
	);
	public static final String WEAPONS_TRANSLATION_KEY = "itemGroup." + MoreRpgItem.MOD_ID + ".weapons";

	public static ItemGroup GROUP;
	public static ItemGroup WEAPONS_GROUP;

	public static void register(boolean ignoreRequiredMods) {
		GROUP = FabricItemGroup.builder()
				.icon(() -> new ItemStack(ModRelics.FROST_RELIC.item().get()))
				.displayName(Text.translatable(TRANSLATION_KEY))
				.entries((displayContext, entries) -> {
					ModRelics.addToGroup(entries, ignoreRequiredMods);
					ModJewelry.addToGroup(entries, ignoreRequiredMods);
				})
				.build();
		Registry.register(Registries.ITEM_GROUP, KEY, GROUP);

		WEAPONS_GROUP = FabricItemGroup.builder()
				.icon(() -> {
					var sword = ModEquipment.FAFNIR_RED_SWORD.item();
					return new ItemStack(sword != null ? sword : Items.NETHERITE_SWORD);
				})
				.displayName(Text.translatable(WEAPONS_TRANSLATION_KEY))
				.build();
		Registry.register(Registries.ITEM_GROUP, WEAPONS_KEY, WEAPONS_GROUP);
	}

	private ModItemGroup() {
	}
}
