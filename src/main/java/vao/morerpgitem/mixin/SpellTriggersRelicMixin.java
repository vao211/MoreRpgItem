package vao.morerpgitem.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.internals.SpellTriggers;
import net.spell_engine.internals.delivery.arrow.ArrowExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vao.morerpgitem.effect.ModEffects;
import vao.morerpgitem.item.ModRelics;
import vao.morerpgitem.spell.ModSpells;

/**
 * Hooks Spell Engine roll, arrow-shot, arrow-impact, and spell-impact triggers for relic buffs such as
 * Archer's Charm (one-roll boost consumption), Tundra Relic (frost-imbued arrows), and GaunBow Companion (crit buff).
 */
@Mixin(value = SpellTriggers.class, remap = false)
public abstract class SpellTriggersRelicMixin {
	@Inject(method = "onRoll", at = @At("HEAD"))
	private static void morerpgitem$onPlayerRoll(PlayerEntity player, CallbackInfo ci) {
		ModSpells.onPlayerRoll(player);
	}

	@Inject(method = "onArrowShot", at = @At("HEAD"))
	private static void morerpgitem$onPlayerArrowShot(
			ArrowExtension arrow,
			PlayerEntity player,
			boolean crit,
			CallbackInfo ci
	) {
		ModSpells.onPlayerArrowShot(arrow, player);
	}

	@Inject(method = "onArrowImpact", at = @At("HEAD"))
	private static void morerpgitem$onPlayerArrowImpact(
			ArrowExtension arrow,
			PlayerEntity player,
			Entity target,
			DamageSource damageSource,
			float damage,
			CallbackInfo ci
	) {
		ModSpells.onPlayerArrowImpact(arrow, player, target);
		if (arrow instanceof PersistentProjectileEntity projectile
				&& projectile.isCritical()
				&& ModRelics.isItemEquipped(player, ModRelics.GAUNBOW_COMPANION.item().get())) {
			ModEffects.tryTriggerGaunbowCompanion(player);
		}
	}

	@Inject(method = "onSpellImpactSpecific", at = @At("HEAD"))
	private static void morerpgitem$onSpellImpactSpecific(
			PlayerEntity player,
			Entity target,
			RegistryEntry<Spell> spell,
			Spell.Impact impact,
			boolean crit,
			Spell.Trigger.Stage stage,
			CallbackInfo ci
	) {
		if (player == null || player.getWorld().isClient()) {
			return;
		}
		if (crit) {
			ModEffects.tryTriggerClaveSantiSwift(player);
			if (ModRelics.isItemEquipped(player, ModRelics.GAUNBOW_COMPANION.item().get())) {
				ModEffects.tryTriggerGaunbowCompanion(player);
			}
		}
		if (stage == Spell.Trigger.Stage.POST
				&& impact != null
				&& impact.action != null
				&& impact.action.type == Spell.Impact.Action.Type.DAMAGE
				&& target instanceof LivingEntity livingTarget) {
			ModEffects.tryApplyCurseOfDeathIncinerate(player, livingTarget);
		} else if (stage == Spell.Trigger.Stage.POST
				&& impact != null
				&& impact.action != null
				&& impact.action.type == Spell.Impact.Action.Type.HEAL
				&& target instanceof LivingEntity livingTarget) {
			ModEffects.onSeraphEmbraceSpellHeal(player, livingTarget);
		}
	}
}
