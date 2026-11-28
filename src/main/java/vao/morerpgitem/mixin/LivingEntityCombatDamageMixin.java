package vao.morerpgitem.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.tag.DamageTypeTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vao.morerpgitem.effect.ModEffects;
import vao.morerpgitem.item.ModRelics;
import vao.morerpgitem.spell.ModSpells;

/**
 * Applies combat damage multipliers (outgoing relic/effect buffs and {@code morerpgitem:soften})
 * and triggers server-side on-hit effects (Force Master stun and Rogue guaranteed-crit stack consumption).
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityCombatDamageMixin {
	@Inject(method = "modifyAppliedDamage", at = @At("RETURN"), cancellable = true)
	private void morerpgitem$applyCombatDamageModifiersAndOnHitEffects(
			DamageSource source,
			float amount,
			CallbackInfoReturnable<Float> cir
	) {
		float currentDamage = cir.getReturnValue();
		if (currentDamage <= 0.0F
				|| source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)
				|| source.isIn(DamageTypeTags.BYPASSES_EFFECTS)) {
			return;
		}

		LivingEntity self = (LivingEntity) (Object) this;
		float modifiedDamage = currentDamage;

		if (source.getAttacker() instanceof LivingEntity attacker) {
			modifiedDamage *= ModEffects.getOutgoingDamageMultiplier(attacker);
		}
		modifiedDamage *= ModEffects.getSoftenDamageMultiplier(self);

		float finalDamage = Math.max(0.0F, modifiedDamage);
		if (modifiedDamage != currentDamage) {
			cir.setReturnValue(finalDamage);
		}

		if (!self.getWorld().isClient()
				&& finalDamage > 0.0F
				&& source.getAttacker() instanceof LivingEntity attacker
				&& attacker != self) {
			ModEffects.tryApplyForceMasterStun(attacker, self);
			ModEffects.tryApplyDemonicMaskIncinerate(attacker, self);
			ModEffects.onDefenderHitWithLostShield(
					self,
					attacker,
					ModRelics.isItemEquipped(self, ModRelics.SHIELD_OF_THE_LOST.item().get())
			);
			ModSpells.onBannerOwnerAttack(attacker, self);
			if (source.isDirect()) {
				ModSpells.onRogueNormalAttack(attacker);
				if (ModRelics.isItemEquipped(attacker, ModRelics.ICEBORN_GAUNTLET.item().get())) {
					ModEffects.applyIcebornChill(attacker, self);
				}
			}
		}
	}
}
