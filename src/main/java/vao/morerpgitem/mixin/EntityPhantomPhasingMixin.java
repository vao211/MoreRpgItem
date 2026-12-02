package vao.morerpgitem.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vao.morerpgitem.effect.ModEffects;

/**
 * Allows entities wielding Phantom Dancer to pass through other entities without physical collision pushing,
 * and keeps held-weapon dynamic passive modifiers (Phantom Dancer / Umbral Glaive) synchronized every tick.
 */
@Mixin(Entity.class)
public abstract class EntityPhantomPhasingMixin {
	@Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
	private void morerpgitem$skipPushWithPhantomDancer(Entity other, CallbackInfo ci) {
		if (other == null) {
			return;
		}
		Entity self = (Entity) (Object) this;
		if ((self instanceof LivingEntity livingSelf && ModEffects.hasPhantomDancerPhasing(livingSelf))
				|| (other instanceof LivingEntity livingOther && ModEffects.hasPhantomDancerPhasing(livingOther))) {
			ci.cancel();
		}
	}

	@Inject(method = "collidesWith", at = @At("HEAD"), cancellable = true)
	private void morerpgitem$skipEntityCollisionWithPhantomDancer(Entity other, CallbackInfoReturnable<Boolean> cir) {
		if (other == null) {
			return;
		}
		Entity self = (Entity) (Object) this;
		if (other instanceof LivingEntity
				&& ((self instanceof LivingEntity livingSelf && ModEffects.hasPhantomDancerPhasing(livingSelf))
				|| ModEffects.hasPhantomDancerPhasing((LivingEntity) other))) {
			cir.setReturnValue(false);
		}
	}
}
