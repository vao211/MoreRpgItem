package vao.morerpgitem.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vao.morerpgitem.effect.ModEffects;
import vao.morerpgitem.item.ModRelics;

/**
 * Triggers critical-hit relic effects (such as GaunBow Companion) on melee critical strikes.
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityCritMixin {
	@Inject(method = "addCritParticles", at = @At("HEAD"))
	private void morerpgitem$onMeleeCritParticles(Entity target, CallbackInfo ci) {
		PlayerEntity player = (PlayerEntity) (Object) this;
		if (!player.getWorld().isClient()) {
			ModEffects.recordVanillaMeleeCrit(player, target);
			ModEffects.tryTriggerClaveSantiSwift(player);
			if (ModRelics.isItemEquipped(player, ModRelics.GAUNBOW_COMPANION.item().get())) {
				ModEffects.tryTriggerGaunbowCompanion(player);
			}
		}
	}
}
