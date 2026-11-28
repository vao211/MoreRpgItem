package vao.morerpgitem.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.spell_engine.api.effect.EntityActionsAllowed;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ensures mobs impaired with {@link EntityActionsAllowed.Mob#USE_AI} (such as {@code morerpgitem:stun})
 * stop pathfinding, stop executing AI goals, and cannot deal melee/ranged attacks while still
 * allowing normal physics (gravity and knockback).
 */
@Mixin(MobEntity.class)
public abstract class MobEntityStunMixin {
	@Inject(method = "tickNewAi", at = @At("HEAD"), cancellable = true)
	private void morerpgitem$disableAiWhenStunned(CallbackInfo ci) {
		MobEntity self = (MobEntity) (Object) this;
		if (EntityActionsAllowed.isImpaired(self, EntityActionsAllowed.Mob.USE_AI)) {
			self.getNavigation().stop();
			self.clearActiveItem();
			ci.cancel();
		}
	}

	@Inject(method = "tryAttack", at = @At("HEAD"), cancellable = true)
	private void morerpgitem$blockAttackWhenStunned(Entity target, CallbackInfoReturnable<Boolean> cir) {
		MobEntity self = (MobEntity) (Object) this;
		if (EntityActionsAllowed.isImpaired(self, EntityActionsAllowed.Mob.USE_AI)) {
			cir.setReturnValue(false);
		}
	}
}
