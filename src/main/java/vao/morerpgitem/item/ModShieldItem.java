package vao.morerpgitem.item;

import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Pair;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * Custom RPG shield supporting attribute modifiers, custom equip sound, repair ingredient,
 * and collapsible passive tooltips.
 */
public class ModShieldItem extends ShieldItem implements PassiveTooltipHelper.Provider {
	public static final String RADIANT_SHIELD_PASSIVE_KEY = "item.morerpgitem.radiant_shield.passive";
	public static final String WILDFIRE_GENESIS_SHIELD_PASSIVE_KEY = "item.morerpgitem.wildfire_genesis_shield.passive";
	public static final String CELESTIAL_GUARD_SHIELD_PASSIVE_KEY = "item.morerpgitem.celestial_guard_shield.passive";

	private final RegistryEntry<SoundEvent> equipSound;
	private final Supplier<Ingredient> repairIngredientSupplier;
	private final String passiveTranslationKey;

	public ModShieldItem(
			RegistryEntry<SoundEvent> equipSound,
			Supplier<Ingredient> repairIngredientSupplier,
			List<Pair<RegistryEntry<EntityAttribute>, EntityAttributeModifier>> modifiers,
			Settings settings,
			String passiveTranslationKey
	) {
		super(applyModifiers(settings, modifiers));
		this.equipSound = equipSound;
		this.repairIngredientSupplier = repairIngredientSupplier;
		this.passiveTranslationKey = passiveTranslationKey;
	}

	private static Settings applyModifiers(
			Settings settings,
			List<Pair<RegistryEntry<EntityAttribute>, EntityAttributeModifier>> modifiers
	) {
		if (modifiers == null || modifiers.isEmpty()) {
			return settings;
		}
		var builder = AttributeModifiersComponent.builder();
		for (var pair : modifiers) {
			builder.add(pair.getLeft(), pair.getRight(), AttributeModifierSlot.HAND);
		}
		return settings.attributeModifiers(builder.build());
	}

	@Override
	public RegistryEntry<SoundEvent> getEquipSound() {
		return this.equipSound != null ? this.equipSound : super.getEquipSound();
	}

	@Override
	public boolean canRepair(ItemStack stack, ItemStack ingredient) {
		return (this.repairIngredientSupplier != null && this.repairIngredientSupplier.get().test(ingredient))
				|| super.canRepair(stack, ingredient);
	}

	@Override
	@Nullable
	public String getPassiveTranslationKey() {
		return this.passiveTranslationKey;
	}
}
