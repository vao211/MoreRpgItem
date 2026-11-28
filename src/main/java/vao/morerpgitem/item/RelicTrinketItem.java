package vao.morerpgitem.item;

import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketItem;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import vao.morerpgitem.effect.ModEffects;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Base Trinket item for RPG Series Relics supporting passive Trinket slot attributes
 * and active/passive Spell Engine spell containers.
 */
public class RelicTrinketItem extends TrinketItem {
	private static final Set<UUID> PENDING_COURAGE_ABSORPTION = ConcurrentHashMap.newKeySet();
	private AttributeModifiersComponent customAttributes = AttributeModifiersComponent.builder().build();
	@Nullable
	private final String passiveDescriptionKey;

	public RelicTrinketItem(Settings settings, @Nullable AttributeModifiersComponent customAttributes) {
		this(settings, customAttributes, null);
	}

	public RelicTrinketItem(
			Settings settings,
			@Nullable AttributeModifiersComponent customAttributes,
			@Nullable String passiveDescriptionKey
	) {
		super(settings);
		if (customAttributes != null) {
			this.customAttributes = customAttributes;
		}
		this.passiveDescriptionKey = passiveDescriptionKey;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		super.appendTooltip(stack, context, tooltip, type);
		if (this.passiveDescriptionKey != null && !this.passiveDescriptionKey.isEmpty()) {
			tooltip.add(Text.translatable(this.passiveDescriptionKey).formatted(Formatting.DARK_GREEN));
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
	public boolean isEnchantable(ItemStack stack) {
		return false;
	}

	@Override
	public boolean canUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		boolean isOnCooldown = false;
		if (entity instanceof PlayerEntity player) {
			isOnCooldown = !player.isCreative() && player.getItemCooldownManager().isCoolingDown(stack.getItem());
		}
		return super.canUnequip(stack, slot, entity) && !isOnCooldown;
	}

	@Override
	public void onEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.onEquip(stack, slot, entity);
		if (!entity.getWorld().isClient() && stack.isOf(ModRelics.HEART_OF_COURAGE.item().get())) {
			PENDING_COURAGE_ABSORPTION.add(entity.getUuid());
		}
		if (!entity.getWorld().isClient() && stack.isOf(ModRelics.MAGE_ARMGUARD.item().get())) {
			ModEffects.updateMageArmguardArmor(entity, true);
		}
		if (entity.getWorld().isClient() && entity.age > 100) {
			entity.playSound(SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND.value(), 1.0F, 1.2F);
		}
	}

	@Override
	public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.tick(stack, slot, entity);
		if (!entity.getWorld().isClient()
				&& stack.isOf(ModRelics.HEART_OF_COURAGE.item().get())
				&& entity.getMaxAbsorption() >= ModRelics.HEART_OF_COURAGE_MAX_ABSORPTION_BONUS
				&& PENDING_COURAGE_ABSORPTION.remove(entity.getUuid())) {
			float targetAbsorption = Math.min(
					entity.getMaxAbsorption(),
					entity.getAbsorptionAmount() + ModRelics.HEART_OF_COURAGE_MAX_ABSORPTION_BONUS
			);
			entity.setAbsorptionAmount(targetAbsorption);
		}
		if (!entity.getWorld().isClient()
				&& entity.age % 5 == 0
				&& stack.isOf(ModRelics.MAGE_ARMGUARD.item().get())) {
			ModEffects.updateMageArmguardArmor(entity, true);
		}
		if (!entity.getWorld().isClient()
				&& entity.age % 10 == 0
				&& stack.isOf(ModRelics.DIADEM_OF_SONG.item().get())) {
			ModEffects.updateDiademOfSongAura(entity);
		}
		if (!entity.getWorld().isClient()
				&& stack.isOf(ModRelics.DIADEM_OF_GUARDIAN.item().get())) {
			ModEffects.updateDiademOfGuardianShieldBuff(entity, true);
		}
	}

	@Override
	public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.onUnequip(stack, slot, entity);
		if (!entity.getWorld().isClient()) {
			PENDING_COURAGE_ABSORPTION.remove(entity.getUuid());
			if (stack.isOf(ModRelics.MAGE_ARMGUARD.item().get())) {
				ModEffects.updateMageArmguardArmor(entity, false);
			}
			if (stack.isOf(ModRelics.DIADEM_OF_GUARDIAN.item().get())) {
				ModEffects.updateDiademOfGuardianShieldBuff(entity, false);
			}
			if (entity.getAbsorptionAmount() > entity.getMaxAbsorption()) {
				entity.setAbsorptionAmount(entity.getMaxAbsorption());
			}
		}
	}
}
