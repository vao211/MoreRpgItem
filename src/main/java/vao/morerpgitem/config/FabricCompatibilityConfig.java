package vao.morerpgitem.config;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Slot compatibility configuration matching RPG Series Jewelry and Additional RPG Jewelry
 * ({@code config/morerpgitem/fabric_compatibility.json}).
 */
public class FabricCompatibilityConfig {
	public String disclaimer = "THIS CONFIG DOES NOT SYNC FROM SERVER TO CLIENT. PLEASE MAKE SURE TO HAVE THE SAME CONFIG ON BOTH SIDES.";
	public String preferred_slot_mod = "trinkets";

	public boolean isTrinketsPreferredAndLoaded() {
		return "trinkets".equalsIgnoreCase(this.preferred_slot_mod)
				&& FabricLoader.getInstance().isModLoaded("trinkets");
	}
}
