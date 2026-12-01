package vao.morerpgitem.effect;

import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import vao.morerpgitem.MoreRpgItem;

/**
 * Custom entity attributes registered by More RPG Items.
 */
public final class ModAttributes {
	public static final Identifier ARMOR_PENETRATION_ID = MoreRpgItem.id("armor_penetration");
	public static final Identifier ARMOR_PENETRATION_PERCENTAGE_ID = MoreRpgItem.id("armor_penetration_percentage");

	public static final RegistryEntry<EntityAttribute> ARMOR_PENETRATION = Registry.registerReference(
			Registries.ATTRIBUTE,
			ARMOR_PENETRATION_ID,
			new ClampedEntityAttribute(
					"attribute.name.morerpgitem.armor_penetration",
					0.0,
					0.0,
					1024.0
			).setTracked(true)
	);

	public static final RegistryEntry<EntityAttribute> ARMOR_PENETRATION_PERCENTAGE = Registry.registerReference(
			Registries.ATTRIBUTE,
			ARMOR_PENETRATION_PERCENTAGE_ID,
			new ClampedEntityAttribute(
					"attribute.name.morerpgitem.armor_penetration_percentage",
					100.0,
					100.0,
					200.0
			).setTracked(true)
	);

	private ModAttributes() {
	}

	public static void register() {
		// Class initialization registers attribute entries.
	}
}
