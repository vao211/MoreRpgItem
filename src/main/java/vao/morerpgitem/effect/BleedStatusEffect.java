package vao.morerpgitem.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import vao.morerpgitem.MoreRpgItem;

/**
 * Harmful status effect that deals a percentage of the target's MAX health every second.
 */
public class BleedStatusEffect extends StatusEffect {
	private static final int TICK_INTERVAL = 20;

	public BleedStatusEffect(StatusEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public boolean canApplyUpdateEffect(int duration, int amplifier) {
		return duration > 0 && duration % TICK_INTERVAL == 0;
	}

	@Override
	public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {
		if (entity.getWorld().isClient() || !entity.isAlive()) {
			return true;
		}
		float ratio = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.mortal_reminder_bleed_max_health_percent);
		float damage = entity.getMaxHealth() * ratio * (amplifier + 1);
		if (damage > 0.0F) {
			entity.damage(entity.getDamageSources().magic(), damage);
		}
		return true;
	}
}
