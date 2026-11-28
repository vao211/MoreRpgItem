package vao.morerpgitem.config;

import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.spell_engine.Platform;
import org.jetbrains.annotations.Nullable;
import vao.morerpgitem.MoreRpgItem;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * Configuration model for rings and necklaces matching RPG Series Jewelry and Additional RPG Jewelry
 * ({@code config/morerpgitem/jewelry_v1.json}).
 */
public class JewelryConfig {
	public LinkedHashMap<String, Item> items = new LinkedHashMap<>();

	public record Bonus(float value, EntityAttributeModifier.Operation operation) {
	}

	public static class AttributeModifier {
		public String id = "";
		@Nullable
		public String attribute = null;
		public float value = 0.0F;
		public EntityAttributeModifier.Operation operation = EntityAttributeModifier.Operation.ADD_VALUE;

		public AttributeModifier() {
		}

		public AttributeModifier(Identifier id, float value, EntityAttributeModifier.Operation operation) {
			this(id.toString(), value, operation);
		}

		public AttributeModifier(Identifier id, Bonus bonus) {
			this(id.toString(), bonus.value(), bonus.operation());
		}

		public AttributeModifier(String id, Bonus bonus) {
			this(id, bonus.value(), bonus.operation());
		}

		public AttributeModifier(String id, float value, EntityAttributeModifier.Operation operation) {
			this.id = id;
			this.value = value;
			this.operation = operation;
		}

		public String resolvedAttributeId() {
			if (this.attribute != null && !this.attribute.isBlank()) {
				return this.attribute;
			}
			return this.id;
		}
	}

	public record ConditionalAttributes(String required_mod, List<AttributeModifier> attributes) {
	}

	public static class Item {
		public static final Item EMPTY = new Item();

		@Nullable
		public ConditionalAttributes conditional_attributes = null;
		public List<AttributeModifier> attributes = List.of();

		public Item() {
		}

		public Item(List<AttributeModifier> attributes) {
			this.attributes = attributes;
		}

		public Item withConditionalAttributes(String requiredMod, List<AttributeModifier> conditionalAttributes) {
			this.conditional_attributes = new ConditionalAttributes(requiredMod, conditionalAttributes);
			return this;
		}

		public List<AttributeModifier> selectedAttributes() {
			if (this.conditional_attributes != null
					&& this.conditional_attributes.required_mod() != null
					&& Platform.util().isModLoaded(this.conditional_attributes.required_mod())) {
				return this.conditional_attributes.attributes();
			}
			return this.attributes;
		}
	}

	public static AttributeModifiersComponent toAttributesComponent(Identifier modifierId, List<AttributeModifier> modifiers) {
		AttributeModifiersComponent.Builder builder = AttributeModifiersComponent.builder();
		for (var modifier : modifiers) {
			String rawId = modifier.resolvedAttributeId();
			if (rawId == null || rawId.isBlank()) {
				continue;
			}
			Identifier attrId = Identifier.of(rawId);
			var entry = Registries.ATTRIBUTE.getEntry(attrId);
			if (entry.isPresent()) {
				builder.add(
						entry.get(),
						new EntityAttributeModifier(modifierId, modifier.value, modifier.operation),
						AttributeModifierSlot.ANY
				);
			} else {
				MoreRpgItem.LOGGER.warn("Failed to resolve Jewelry EntityAttribute with id: {}", rawId);
			}
		}
		return builder.build();
	}
}
