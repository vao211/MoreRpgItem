package vao.morerpgitem.mixin;

import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vao.morerpgitem.gamerule.ModGameRules;
import vao.morerpgitem.item.FafnirRedSwordItem;

/**
 * Applies the {@code friendlyFire} gamerule on server-side PvP damage checks and keeps custom RPG weapon
 * attack ranges exact even in Creative mode (where vanilla otherwise adds +2.0 creative_mode_entity_range).
 */
@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityFriendlyFireMixin {
	@Unique
	private static final Identifier MORERPGITEM_CREATIVE_ENTITY_RANGE_ID = Identifier.ofVanilla("creative_mode_entity_range");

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

	@Inject(method = "updateCreativeInteractionRangeModifiers", at = @At("TAIL"))
	private void morerpgitem$keepExactWeaponAttackRangeInCreative(CallbackInfo ci) {
		ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
		if (self.getMainHandStack().getItem() instanceof FafnirRedSwordItem) {
			var rangeInstance = self.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
			if (rangeInstance != null && rangeInstance.hasModifier(MORERPGITEM_CREATIVE_ENTITY_RANGE_ID)) {
				rangeInstance.removeModifier(MORERPGITEM_CREATIVE_ENTITY_RANGE_ID);
			}
		}
	}
}
