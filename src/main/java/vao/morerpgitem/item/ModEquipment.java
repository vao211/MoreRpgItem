package vao.morerpgitem.item;

import net.spell_engine.rpg_series.config.ConfigFile;
import net.spell_engine.rpg_series.item.Armor;
import net.spell_engine.rpg_series.item.Weapon;

import java.util.ArrayList;
import java.util.List;

/**
 * Registry of RPG Series weapons and armor sets configured via {@code equipment_v1.json}.
 */
public class ModEquipment {
	public static final List<Weapon.Entry> WEAPONS = new ArrayList<>();
	public static final List<Armor.Entry> ARMOR_SETS = new ArrayList<>();

	public static Weapon.Entry addWeapon(Weapon.Entry entry) {
		WEAPONS.add(entry);
		return entry;
	}

	public static Armor.Entry addArmorSet(Armor.Entry entry) {
		ARMOR_SETS.add(entry);
		return entry;
	}

	public static void register(ConfigFile.Equipment config) {
		if (!WEAPONS.isEmpty()) {
			Weapon.register(config.weapons, WEAPONS, ModItemGroup.KEY);
		}
		if (!ARMOR_SETS.isEmpty()) {
			Armor.register(config.armor_sets, ARMOR_SETS, ModItemGroup.KEY);
		}
	}
}
