package vao.morerpgitem.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * Public wrapper around {@link StatusEffect} exposing its protected constructor.
 */
public class CustomStatusEffect extends StatusEffect {
	public CustomStatusEffect(StatusEffectCategory category, int color) {
		super(category, color);
	}
}
