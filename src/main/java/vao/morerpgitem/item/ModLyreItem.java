package vao.morerpgitem.item;

import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.spell_engine.api.item.weapon.StaffItem;

import java.util.List;

/**
 * Custom Bard-style Lyre weapon extending {@link StaffItem} with localized passive descriptions.
 */
public class ModLyreItem extends StaffItem {
	public static final String LYRE_OF_BURNING_SUN_PASSIVE_KEY = "item.morerpgitem.lyre_of_burning_sun.passive";
	public static final String LYRE_OF_CHAOS_PASSIVE_KEY = "item.morerpgitem.lyre_of_chaos.passive";
	public static final String LUTE_OF_DESTRUCTION_PASSIVE_KEY = "item.morerpgitem.lute_of_destruction.passive";
	public static final String LUTE_OF_HEAVEN_PASSIVE_KEY = "item.morerpgitem.lute_of_heaven.passive";
	public static final String BLACKFIRE_TORCH_PASSIVE_KEY = "item.morerpgitem.blackfire_torch.passive";
	public static final String SERAPHS_EMBRACE_PASSIVE_KEY = "item.morerpgitem.seraphs_embrace.passive";
	public static final String BLIZZARD_ROD_PASSIVE_KEY = "item.morerpgitem.blizzard_rod.passive";
	public static final String GAIA_POWER_PASSIVE_KEY = "item.morerpgitem.gaia_power.passive";

	private final String passiveTranslationKey;

	public ModLyreItem(ToolMaterial material, Settings settings, String passiveTranslationKey) {
		super(material, settings);
		this.passiveTranslationKey = passiveTranslationKey;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		super.appendTooltip(stack, context, tooltip, type);
		if (this.passiveTranslationKey != null && !this.passiveTranslationKey.isEmpty()) {
			tooltip.add(Text.translatable(this.passiveTranslationKey).formatted(Formatting.DARK_GREEN));
		}
	}
}
