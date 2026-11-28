package vao.morerpgitem.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * Reusable Stun status effect that prevents movement, jumping, and attacking/AI actions.
 * Configured with Spell Engine's {@code ActionImpairing} and enforced on mobs via {@code MobEntityStunMixin}.
 */
public class StunStatusEffect extends StatusEffect {
	public StunStatusEffect(StatusEffectCategory category, int color) {
		super(category, color);
	}
}
