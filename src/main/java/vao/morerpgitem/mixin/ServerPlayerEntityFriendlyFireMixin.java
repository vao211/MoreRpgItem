package vao.morerpgitem.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vao.morerpgitem.gamerule.ModGameRules;

/**
 * Applies the {@code friendlyFire} gamerule on server-side PvP damage checks.
 */
@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityFriendlyFireMixin {
	@Inject(method = "shouldDamagePlayer", at = @At("HEAD"), cancellable = true)
	private void morerpgitem$enforceFriendlyFireGameRule(PlayerEntity target, CallbackInfoReturnable<Boolean> cir) {
		if (!ModGameRules.isCustomFriendlyFireEnabled()) {
			return;
		}
		ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
		if (self == target) {
			return;
		}
		cir.setReturnValue(ModGameRules.isFriendlyFireEnabled(self.getWorld()));
	}
}
