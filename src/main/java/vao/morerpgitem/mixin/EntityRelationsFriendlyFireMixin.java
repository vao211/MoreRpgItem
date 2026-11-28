package vao.morerpgitem.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.player.PlayerEntity;
import net.spell_engine.compat.MultipartEntityCompat;
import net.spell_engine.internals.target.EntityRelation;
import net.spell_engine.internals.target.EntityRelations;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vao.morerpgitem.gamerule.ModGameRules;

import java.util.Map;
import java.util.UUID;

/**
 * Enforces the {@code friendlyFire} gamerule and FTB Teams buff filtering across all
 * Spell Engine spells and mods via {@link EntityRelations}.
 */
@Mixin(value = EntityRelations.class, remap = false)
public abstract class EntityRelationsFriendlyFireMixin {
	@Shadow
	@Final
	private static Map<String, EntityRelations.TeamMatcher> TEAM_MATCHERS;

	@Inject(method = "getRelation", at = @At("HEAD"), cancellable = true)
	private static void morerpgitem$applyFriendlyFireRelation(
			LivingEntity attacker,
			Entity target,
			CallbackInfoReturnable<EntityRelation> cir
	) {
		if (!ModGameRules.isCustomFriendlyFireEnabled() || attacker == null || target == null) {
			return;
		}
		Entity resolvedTarget = MultipartEntityCompat.coalesce(target);
		if (attacker == resolvedTarget) {
			return;
		}

		PlayerEntity sourcePlayer = ModGameRules.resolveControllingPlayer(attacker);
		PlayerEntity targetPlayer = ModGameRules.resolveControllingPlayer(resolvedTarget);

		if (sourcePlayer != null && targetPlayer == null && resolvedTarget instanceof Tameable tameable) {
			UUID ownerUuid = tameable.getOwnerUuid();
			if (ownerUuid != null) {
				if (ownerUuid.equals(sourcePlayer.getUuid())) {
					cir.setReturnValue(EntityRelation.ALLY);
					return;
				}
				if (!ModGameRules.isFriendlyFireEnabled(sourcePlayer.getWorld())) {
					cir.setReturnValue(EntityRelation.ALLY);
					return;
				}
			}
			return;
		}

		if (sourcePlayer == null || targetPlayer == null) {
			return;
		}

		if (sourcePlayer == targetPlayer || sourcePlayer.getUuid().equals(targetPlayer.getUuid())) {
			cir.setReturnValue(EntityRelation.ALLY);
			return;
		}

		if (!ModGameRules.isFriendlyFireEnabled(sourcePlayer.getWorld())) {
			cir.setReturnValue(EntityRelation.ALLY);
			return;
		}

		if (morerpgitem$areSameTeam(sourcePlayer, targetPlayer)) {
			cir.setReturnValue(EntityRelation.MIXED);
		} else {
			cir.setReturnValue(EntityRelation.HOSTILE);
		}
	}

	@Inject(method = "allowedToHurt", at = @At("HEAD"), cancellable = true)
	private static void morerpgitem$applyFriendlyFireAllowedToHurt(
			Entity attacker,
			Entity target,
			CallbackInfoReturnable<Boolean> cir
	) {
		if (!ModGameRules.isCustomFriendlyFireEnabled() || attacker == null || target == null) {
			return;
		}
		PlayerEntity sourcePlayer = ModGameRules.resolveControllingPlayer(attacker);
		PlayerEntity targetPlayer = ModGameRules.resolveControllingPlayer(MultipartEntityCompat.coalesce(target));
		if (sourcePlayer == null || targetPlayer == null) {
			return;
		}
		if (sourcePlayer == targetPlayer || sourcePlayer.getUuid().equals(targetPlayer.getUuid())) {
			cir.setReturnValue(false);
			return;
		}
		cir.setReturnValue(ModGameRules.isFriendlyFireEnabled(sourcePlayer.getWorld()));
	}

	@Unique
	private static boolean morerpgitem$areSameTeam(PlayerEntity a, PlayerEntity b) {
		if (a == b || a.getUuid().equals(b.getUuid())) {
			return true;
		}
		EntityRelations.TeamMatcher ftbMatcher = TEAM_MATCHERS.get("ftb");
		if (ftbMatcher != null) {
			EntityRelations.TeamRelation relation = ftbMatcher.getRelation(a, b);
			return relation != null && relation.areTeammates();
		}
		for (var matcher : TEAM_MATCHERS.values()) {
			EntityRelations.TeamRelation relation = matcher.getRelation(a, b);
			if (relation != null) {
				return relation.areTeammates();
			}
		}
		return a.getScoreboardTeam() != null && a.isTeammate(b);
	}
}
