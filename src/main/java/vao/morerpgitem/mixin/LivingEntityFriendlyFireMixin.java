package vao.morerpgitem.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.spell_engine.internals.target.EntityRelations;
import net.spell_engine.internals.target.SpellTarget;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vao.morerpgitem.gamerule.ModGameRules;

import java.util.UUID;

/**
 * Enforces the {@code friendlyFire} gamerule for player-owned pets and direct/splash status effects
 * applied between players (and player-owned pets).
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityFriendlyFireMixin {
	@Inject(method = "damage", at = @At("HEAD"), cancellable = true)
	private void morerpgitem$protectPetsWhenFriendlyFireDisabled(
			DamageSource source,
			float amount,
			CallbackInfoReturnable<Boolean> cir
	) {
		if (!ModGameRules.isCustomFriendlyFireEnabled() || source == null) {
			return;
		}
		LivingEntity self = (LivingEntity) (Object) this;
		if (!(self instanceof Tameable tameable)) {
			return;
		}
		UUID ownerUuid = tameable.getOwnerUuid();
		if (ownerUuid == null) {
			return;
		}
		PlayerEntity attackerPlayer = ModGameRules.resolveControllingPlayer(source.getAttacker());
		if (attackerPlayer == null) {
			return;
		}
		if (!attackerPlayer.getUuid().equals(ownerUuid) && !ModGameRules.isFriendlyFireEnabled(self.getWorld())) {
			cir.setReturnValue(false);
		}
	}

	@Inject(
			method = "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z",
			at = @At("HEAD"),
			cancellable = true
	)
	private void morerpgitem$filterStatusEffectsByFriendlyFire(
			StatusEffectInstance effect,
			@Nullable Entity source,
			CallbackInfoReturnable<Boolean> cir
	) {
		if (!ModGameRules.isCustomFriendlyFireEnabled()
				|| effect == null
				|| effect.getEffectType() == null
				|| effect.getEffectType().value() == null) {
			return;
		}
		LivingEntity self = (LivingEntity) (Object) this;
		LivingEntity livingSource = morerpgitem$resolveLivingSource(source);
		if (livingSource == null || livingSource == self) {
			return;
		}

		PlayerEntity sourcePlayer = ModGameRules.resolveControllingPlayer(livingSource);
		if (sourcePlayer == null) {
			return;
		}
		boolean targetIsPlayerOrPlayerPet = self instanceof PlayerEntity
				|| (self instanceof Tameable tameable && tameable.getOwnerUuid() != null);
		if (!targetIsPlayerOrPlayerPet) {
			return;
		}

		StatusEffectCategory category = effect.getEffectType().value().getCategory();
		if (category == StatusEffectCategory.HARMFUL) {
			if (!EntityRelations.actionAllowed(SpellTarget.FocusMode.DIRECT, SpellTarget.Intent.HARMFUL, livingSource, self)) {
				cir.setReturnValue(false);
			}
		} else if (category == StatusEffectCategory.BENEFICIAL) {
			if (!EntityRelations.actionAllowed(SpellTarget.FocusMode.DIRECT, SpellTarget.Intent.HELPFUL, livingSource, self)) {
				cir.setReturnValue(false);
			}
		}
	}

	@Unique
	@Nullable
	private static LivingEntity morerpgitem$resolveLivingSource(@Nullable Entity source) {
		if (source instanceof LivingEntity living) {
			return living;
		}
		if (source instanceof ProjectileEntity projectile && projectile.getOwner() instanceof LivingEntity owner) {
			return owner;
		}
		return null;
	}
}
