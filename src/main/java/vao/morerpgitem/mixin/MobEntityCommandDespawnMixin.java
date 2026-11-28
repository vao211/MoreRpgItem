package vao.morerpgitem.mixin;

import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vao.morerpgitem.spell.ModSpells;

/**
 * Ensures mobs summoned by Banner of Command despawn reliably when their lifetime expires,
 * even across chunk unloads, world reloads, or AI-disabling effects.
 */
@Mixin(MobEntity.class)
public abstract class MobEntityCommandDespawnMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void morerpgitem$despawnExpiredBannerSummon(CallbackInfo ci) {
		MobEntity self = (MobEntity) (Object) this;
		if (!self.getWorld().isClient() && !self.getCommandTags().isEmpty()) {
			ModSpells.tickBannerSummonDespawn(self);
		}
	}
}
