package vao.morerpgitem.config;

import java.util.LinkedHashMap;

import net.fabric_extras.ranged_weapon.api.RangedConfig;

/**
 * Configuration file storing per-weapon ranged stats for bows and crossbows.
 */
@SuppressWarnings("deprecation")
public class RangedWeaponsConfig {
	public LinkedHashMap<String, RangedConfig> ranged_weapons = new LinkedHashMap<>();
}
