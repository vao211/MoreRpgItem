package vao.morerpgitem.item;

import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketItem;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Trinket item for RPG Series rings and necklaces supporting multi-slot stacking
 * and optional lore tooltips.
 */
public class JewelryTrinketItem extends TrinketItem {
	private AttributeModifiersComponent customAttributes = AttributeModifiersComponent.builder().build();
	@Nullable
	private final String loreTranslationKey;

	public JewelryTrinketItem(
			Settings settings,
			@Nullable AttributeModifiersComponent customAttributes,
			@Nullable String loreTranslationKey
	) {
		super(settings);
		if (customAttributes != null) {
			this.customAttributes = customAttributes;
		}
		this.loreTranslationKey = loreTranslationKey;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		super.appendTooltip(stack, context, tooltip, type);
		if (this.loreTranslationKey != null && !this.loreTranslationKey.isEmpty()) {
			tooltip.add(Text.translatable(this.loreTranslationKey).formatted(Formatting.ITALIC, Formatting.GOLD));
		}
	}

	@Override
	public Multimap<RegistryEntry<EntityAttribute>, EntityAttributeModifier> getModifiers(
			ItemStack stack,
			SlotReference slot,
			LivingEntity entity,
			Identifier slotIdentifier
	) {
		var modifiers = super.getModifiers(stack, slot, entity, slotIdentifier);
		var modifierId = slotIdentifier.withSuffixedPath("/" + Registries.ITEM.getId(stack.getItem()).getPath());
		for (var entry : this.customAttributes.modifiers()) {
			modifiers.put(
					entry.attribute(),
					new EntityAttributeModifier(modifierId, entry.modifier().value(), entry.modifier().operation())
			);
		}
		return modifiers;
	}

	@Override
	public void onEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.onEquip(stack, slot, entity);
		if (entity.getWorld().isClient() && entity.age > 100) {
			entity.playSound(SoundEvents.ITEM_ARMOR_EQUIP_GOLD.value(), 1.0F, 1.0F);
		}
	}
}
