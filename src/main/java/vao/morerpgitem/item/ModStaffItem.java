package vao.morerpgitem.item;

import net.minecraft.item.ToolMaterial;
import net.spell_engine.api.item.weapon.StaffItem;

/**
 * Custom Bard/Wizard staff, lyre, and lute weapon extending {@link StaffItem} with collapsible passive tooltips.
 */
public class ModStaffItem extends StaffItem implements PassiveTooltipHelper.Provider {
	public static final String LYRE_OF_BURNING_SUN_PASSIVE_KEY = "item.morerpgitem.lyre_of_burning_sun.passive";
	public static final String LYRE_OF_CHAOS_PASSIVE_KEY = "item.morerpgitem.lyre_of_chaos.passive";
	public static final String LUTE_OF_DESTRUCTION_PASSIVE_KEY = "item.morerpgitem.lute_of_destruction.passive";
	public static final String LUTE_OF_HEAVEN_PASSIVE_KEY = "item.morerpgitem.lute_of_heaven.passive";
	public static final String BLACKFIRE_TORCH_PASSIVE_KEY = "item.morerpgitem.blackfire_torch.passive";
	public static final String SERAPHS_EMBRACE_PASSIVE_KEY = "item.morerpgitem.seraphs_embrace.passive";
	public static final String BLIZZARD_ROD_PASSIVE_KEY = "item.morerpgitem.blizzard_rod.passive";
	public static final String GAIA_POWER_PASSIVE_KEY = "item.morerpgitem.gaia_power.passive";

	private final String passiveTranslationKey;

	public ModStaffItem(ToolMaterial material, Settings settings, String passiveTranslationKey) {
		super(material, settings);
		this.passiveTranslationKey = passiveTranslationKey;
	}

	@Override
	public String getPassiveTranslationKey() {
		return this.passiveTranslationKey;
	}
}
