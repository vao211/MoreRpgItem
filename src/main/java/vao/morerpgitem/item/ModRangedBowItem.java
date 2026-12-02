package vao.morerpgitem.item;

import net.fabric_extras.ranged_weapon.api.CustomBow;
import net.fabric_extras.ranged_weapon.api.RangedConfig;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.recipe.Ingredient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.function.Supplier;

/**
 * Custom bow item with localized passive tooltips.
 */
public class ModRangedBowItem extends CustomBow implements PassiveTooltipHelper.Provider {
	public static final String ECLIPING_BOW_PASSIVE_KEY = "item.morerpgitem.ecliping_bow.passive";
	public static final String TERMINUS_PASSIVE_KEY = "item.morerpgitem.terminus.passive";

	private final String passiveTranslationKey;

	public ModRangedBowItem(
			Settings settings,
			RangedConfig config,
			Supplier<Ingredient> repairIngredientSupplier,
			String passiveTranslationKey
	) {
		super(settings, config, repairIngredientSupplier);
		this.passiveTranslationKey = passiveTranslationKey;
	}

	@Override
	public String getPassiveTranslationKey() {
		return this.passiveTranslationKey;
	}
}
