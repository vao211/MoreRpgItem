package vao.morerpgitem.mixin;

import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vao.morerpgitem.gamerule.ModGameRules;

/**
 * Applies the {@code friendlyFire} gamerule to player-versus-player combat checks.
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityFriendlyFireMixin {
	@Inject(method = "shouldDamagePlayer", at = @At("HEAD"), cancellable = true)
	private void morerpgitem$enforceFriendlyFireGameRule(PlayerEntity target, CallbackInfoReturnable<Boolean> cir) {
		if (!ModGameRules.isCustomFriendlyFireEnabled()) {
			return;
		}
		PlayerEntity self = (PlayerEntity) (Object) this;
		if (self == target) {
			return;
		}
		cir.setReturnValue(ModGameRules.isFriendlyFireEnabled(self.getWorld()));
	}
}
