package vao.morerpgitem.item;

import net.fabric_extras.ranged_weapon.api.CustomCrossbow;
import net.fabric_extras.ranged_weapon.api.RangedConfig;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.recipe.Ingredient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.function.Supplier;

/**
 * Custom crossbow item supporting localized passive descriptions.
 */
public class ModRangedCrossbowItem extends CustomCrossbow implements PassiveTooltipHelper.Provider {
	public static final String MORTAL_REMINDER_PASSIVE_KEY = "item.morerpgitem.mortal_reminder.passive";
	public static final String DOMINIKS_REGARDS_PASSIVE_KEY = "item.morerpgitem.dominiks_regards.passive";

	private final String passiveTranslationKey;

	public ModRangedCrossbowItem(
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
