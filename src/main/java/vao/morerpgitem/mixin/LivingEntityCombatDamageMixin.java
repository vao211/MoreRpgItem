package vao.morerpgitem.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.spell_engine.compat.CriticalStrikeCompat;
import net.spell_engine.internals.casting.SpellCaster;
import net.spell_engine.rpg_series.datagen.WeaponSkills;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vao.morerpgitem.effect.ModAttributes;
import vao.morerpgitem.effect.ModEffects;
import vao.morerpgitem.item.ModRelics;
import vao.morerpgitem.spell.ModSpells;

/**
 * Applies combat damage multipliers (outgoing relic/effect buffs and {@code morerpgitem:soften})
 * and triggers server-side on-hit effects (Force Master stun and Rogue guaranteed-crit stack consumption).
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityCombatDamageMixin {
	@Inject(method = "createLivingAttributes", at = @At("RETURN"))
	private static void morerpgitem$registerArmorPenetrationAttributes(
			CallbackInfoReturnable<DefaultAttributeContainer.Builder> cir
	) {
		cir.getReturnValue()
				.add(ModAttributes.ARMOR_PENETRATION)
				.add(ModAttributes.ARMOR_PENETRATION_PERCENTAGE);
	}
	@WrapOperation(
			method = "applyArmorToDamage",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/entity/DamageUtil;getDamageLeft(Lnet/minecraft/entity/LivingEntity;FLnet/minecraft/entity/damage/DamageSource;FF)F"
			)
	)
	private float morerpgitem$applyRankBreakerArmorPenetration(
			LivingEntity wearEntity,
			float damageAmount,
			DamageSource damageSource,
			float armor,
			float armorToughness,
			Operation<Float> original
	) {
		float adjustedArmor = ModEffects.getAdjustedArmorAfterPenetration(damageSource, wearEntity, armor);
		return original.call(wearEntity, damageAmount, damageSource, adjustedArmor, armorToughness);
	}
	@Inject(
			method = "damage",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/entity/LivingEntity;damageShield(F)V"
			)
	)
	private void morerpgitem$onShieldBlockedDamage(
			DamageSource source,
			float amount,
			CallbackInfoReturnable<Boolean> cir
	) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!self.getWorld().isClient()) {
			ModEffects.onShieldBlock(self, self.getActiveItem(), source);
		}
	}

	@Inject(method = "modifyAppliedDamage", at = @At("RETURN"), cancellable = true)
	private void morerpgitem$applyCombatDamageModifiersAndOnHitEffects(
			DamageSource source,
			float amount,
			CallbackInfoReturnable<Float> cir
	) {
		float currentDamage = cir.getReturnValue();
		if (currentDamage <= 0.0F
				|| source == null
				|| source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)
				|| source.isIn(DamageTypeTags.BYPASSES_EFFECTS)) {
			return;
		}

		LivingEntity self = (LivingEntity) (Object) this;
		float modifiedDamage = currentDamage;
		boolean isDirectHit = source.isDirect();
		boolean isMeleeSkillHit = false;
		boolean isSwipeSkillHit = false;
		boolean isMeleeCrit = false;

		if (source.getAttacker() instanceof LivingEntity attacker) {
			modifiedDamage *= ModEffects.getOutgoingDamageMultiplier(attacker);
			if (!self.getWorld().isClient() && attacker != self && isDirectHit) {
				var activeSkill = attacker instanceof SpellCaster.Player spellCaster
						? spellCaster.getActiveMeleeSkill()
						: null;
				isMeleeSkillHit = activeSkill != null;
				isSwipeSkillHit = activeSkill != null && activeSkill.getKey()
						.map(key -> key.getValue().equals(WeaponSkills.SWIPE.id()))
						.orElse(false);
				boolean modCrit = CriticalStrikeCompat.isCriticalStrike.test(source);
				boolean vanillaCrit = ModEffects.consumeVanillaMeleeCrit(attacker, self);
				isMeleeCrit = modCrit || vanillaCrit;

				modifiedDamage += ModEffects.getFafnirRedSwordBonusDamage(attacker, self);
				if (!isMeleeSkillHit && !ModEffects.isWeaponSplashInProgress(attacker)) {
					modifiedDamage += ModEffects.getFrostHammerBonusDamage(attacker, self);
					modifiedDamage += ModEffects.processEclipseNormalHit(attacker, self);
					modifiedDamage += ModEffects.getDisciplinedRapierBonusDamage(attacker, self);
					modifiedDamage += ModEffects.processTiamatOrHydraSplash(attacker, self);
					modifiedDamage += ModEffects.processGoreDrinkerSplash(attacker, self);
					if (isMeleeCrit) {
						modifiedDamage *= ModEffects.getCurseOfDeathCritMultiplier(attacker, self);
					}
				}
				float sunderedMult = ModEffects.tryTriggerSunderedSky(attacker, self, source, isMeleeCrit);
				if (sunderedMult > 1.0F) {
					modifiedDamage *= sunderedMult;
					isMeleeCrit = true;
				}
				modifiedDamage *= ModEffects.getUmbralGlaiveUndeadMultiplier(attacker, self);
				modifiedDamage *= ModEffects.getAnubisSwordBonusMultiplier(
						attacker,
						self,
						!isMeleeSkillHit && !ModEffects.isWeaponSplashInProgress(attacker)
				);
				if (!ModEffects.isHullbreakerSlamInProgress(attacker)) {
					modifiedDamage += ModEffects.processHullbreakerDirectHit(attacker, self);
				}
			}
		}
		modifiedDamage *= ModEffects.getSoftenDamageMultiplier(self);
		modifiedDamage *= ModEffects.getInfernoMarkDamageMultiplier(self, source);

		if (!self.getWorld().isClient()
				&& isDirectHit
				&& isSwipeSkillHit
				&& source.getAttacker() instanceof LivingEntity swipeAttacker
				&& swipeAttacker != self) {
			modifiedDamage = ModEffects.tryApplyDeathSickleExecute(swipeAttacker, self, modifiedDamage);
		}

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
			if (source.getSource() instanceof PersistentProjectileEntity projectile) {
				ModEffects.applyRangedArrowOnHitEffects(attacker, self, projectile);
			}
			if (isMeleeSkillHit || ModEffects.isSpellDamage(source)) {
				ModEffects.onLyreSkillOrSpellDamage(attacker, self, source);
				ModEffects.onStaffSpellOrSkillDamage(attacker, self, source);
			}
			if (isDirectHit) {
				if (isMeleeCrit) {
					ModEffects.tryTriggerClaveSantiSwift(attacker);
					if (attacker instanceof net.minecraft.entity.player.PlayerEntity player
							&& ModRelics.isItemEquipped(player, ModRelics.GAUNBOW_COMPANION.item().get())) {
						ModEffects.tryTriggerGaunbowCompanion(player);
					}
				}
				if (isMeleeSkillHit) {
					ModEffects.tryApplyCurseOfDeathIncinerate(attacker, self);
				}
				if (!isMeleeSkillHit && !ModEffects.isWeaponSplashInProgress(attacker)) {
					ModEffects.tryTriggerGallantRapierHeal(attacker);
					ModEffects.updateGnollCleaverHit(attacker);
					ModEffects.processBlackHoleGauntletHit(attacker, self);
					ModEffects.updateDevilHandshakeHit(attacker);
					ModEffects.updateOsirisSwordHit(attacker);
				}
				ModSpells.onRogueNormalAttack(attacker);
				ModEffects.tryApplyLonginusShatter(attacker, self);
				ModEffects.handleNightHarvesterHit(attacker, self);
				ModEffects.tryApplyHyogaEdgeHit(attacker, self);
				ModEffects.tryApplyFrostHammerOnHit(attacker, self);
				ModEffects.tryTriggerDinisterDispel(attacker);
				if (ModRelics.isItemEquipped(attacker, ModRelics.ICEBORN_GAUNTLET.item().get())) {
					ModEffects.applyIcebornChill(attacker, self);
				}
			}
		}
	}
}
