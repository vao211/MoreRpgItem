package vao.morerpgitem.item;

import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import vao.morerpgitem.MoreRpgItem;

/**
 * Custom item tags used for Trinkets slot binding and RPG Series categorization.
 */
public final class ModItemTags {
	public static final TagKey<Item> RELICS = TagKey.of(RegistryKeys.ITEM, MoreRpgItem.id("relics"));
	public static final TagKey<Item> NECKLACES = TagKey.of(RegistryKeys.ITEM, MoreRpgItem.id("necklaces"));
	public static final TagKey<Item> RINGS = TagKey.of(RegistryKeys.ITEM, MoreRpgItem.id("rings"));
	public static final TagKey<Item> BACKS = TagKey.of(RegistryKeys.ITEM, MoreRpgItem.id("backs"));
	public static final TagKey<Item> GLOVES = TagKey.of(RegistryKeys.ITEM, MoreRpgItem.id("gloves"));
	public static final TagKey<Item> HATS = TagKey.of(RegistryKeys.ITEM, MoreRpgItem.id("hats"));
	public static final TagKey<Item> BELTS = TagKey.of(RegistryKeys.ITEM, MoreRpgItem.id("belts"));

	private ModItemTags() {
	}
}
