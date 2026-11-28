package vao.morerpgitem.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import vao.morerpgitem.MoreRpgItem;

/**
 * Harmful status effect that burns the target once per second (every 20 ticks)
 * for a percentage of its CURRENT health.
 */
public class CurrentHealthBurnStatusEffect extends StatusEffect {
	private static final int TICK_INTERVAL = 20;

	public CurrentHealthBurnStatusEffect(StatusEffectCategory category, int color) {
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

		float percentPerStack = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.flame_relic_burn_current_health_percent);
		float damage = entity.getHealth() * percentPerStack * (amplifier + 1);
		if (damage > 0.0F) {
			entity.damage(entity.getDamageSources().magic(), damage);
		}
		return true;
	}
}
