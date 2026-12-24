package vao.morerpgitem.item;

import net.fabric_extras.ranged_weapon.api.RangedConfig;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ChargedProjectilesComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.spell_engine.internals.SpellTriggers;
import net.spell_engine.internals.delivery.arrow.ArrowExtension;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.effect.ModEffects;

import java.util.function.Supplier;

/**
 * Custom Harp Crossbow that fires a 5-projectile volley (center + 4 side projectiles)
 * converging onto the aimed target point, and triggers weapon-specific passive effects.
 */
public class ModHarpCrossbowItem extends ModRangedCrossbowItem {
	public static final String INFERNO_HARP_CROSSBOW_PASSIVE_KEY = "item.morerpgitem.inferno_harp_crossbow.passive";
	public static final String VENOMINAGA_HARP_CROSSBOW_PASSIVE_KEY = "item.morerpgitem.venominaga_harp_crossbow.passive";

	private static final double[] SIDE_SLOTS = new double[]{-2.0, -1.0, 1.0, 2.0};
	private static final double MIN_CONVERGENCE_DISTANCE = 6.0;

	public ModHarpCrossbowItem(
			Settings settings,
			RangedConfig config,
			Supplier<Ingredient> repairIngredientSupplier,
			String passiveTranslationKey
	) {
		super(settings, config, repairIngredientSupplier, passiveTranslationKey);
	}

	@Override
	public void shootAll(
			World world,
			LivingEntity shooter,
			Hand hand,
			ItemStack stack,
			float speed,
			float divergence,
			LivingEntity target
	) {
		boolean isFirework = false;
		ItemStack fireworkStack = ItemStack.EMPTY;
		ChargedProjectilesComponent charged = stack.get(DataComponentTypes.CHARGED_PROJECTILES);
		if (charged != null) {
			for (ItemStack proj : charged.getProjectiles()) {
				if (proj.isOf(Items.FIREWORK_ROCKET)) {
					isFirework = true;
					fireworkStack = proj;
					break;
				}
			}
		}

		super.shootAll(world, shooter, hand, stack, speed, divergence, target);

		if (world.isClient()) {
			return;
		}

		Vec3d look = shooter.getRotationVector().normalize();
		Vec3d right = look.crossProduct(new Vec3d(0.0, 1.0, 0.0));
		if (right.lengthSquared() < 1.0E-6) {
			right = new Vec3d(1.0, 0.0, 0.0);
		} else {
			right = right.normalize();
		}

		Vec3d eyePos = shooter.getEyePos();
		double maxDist = Math.max(MIN_CONVERGENCE_DISTANCE, MoreRpgItem.TWEAKS_CONFIG.value.harp_crossbow_convergence_distance);
		double sideSpacing = Math.max(0.1, MoreRpgItem.TWEAKS_CONFIG.value.harp_crossbow_side_spacing);
		Vec3d focusPoint = resolveConvergencePoint(world, shooter, eyePos, look, maxDist);

		for (double slot : SIDE_SLOTS) {
			Vec3d spawnPos = eyePos.add(right.multiply(slot * sideSpacing));
			Vec3d shotDir = focusPoint.subtract(spawnPos).normalize();
			if (isFirework) {
				FireworkRocketEntity rocket = new FireworkRocketEntity(
						world, fireworkStack.copy(), shooter, spawnPos.x, spawnPos.y, spawnPos.z, true
				);
				rocket.setVelocity(shotDir.x * speed, shotDir.y * speed, shotDir.z * speed);
				world.spawnEntity(rocket);
			} else {
				ArrowEntity arrow = new ArrowEntity(
						world, spawnPos.x, spawnPos.y, spawnPos.z, Items.ARROW.getDefaultStack(), stack
				);
				arrow.setOwner(shooter);
				arrow.setVelocity(shotDir.x, shotDir.y, shotDir.z, speed, 0.0F);
				arrow.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
				world.spawnEntity(arrow);
				if (shooter instanceof PlayerEntity player) {
					SpellTriggers.onArrowShot((ArrowExtension) (Object) arrow, player, false);
				}
			}
		}

		world.playSound(
				null,
				shooter.getX(),
				shooter.getY(),
				shooter.getZ(),
				SoundEvents.BLOCK_NOTE_BLOCK_HARP.value(),
				SoundCategory.PLAYERS,
				0.9F,
				0.9F + world.getRandom().nextFloat() * 0.2F
		);

		if (world instanceof ServerWorld serverWorld) {
			ModEffects.onHarpCrossbowShot(serverWorld, shooter, stack);
		}
	}

	private static Vec3d resolveConvergencePoint(World world, LivingEntity shooter, Vec3d eyePos, Vec3d look, double maxDist) {
		Vec3d end = eyePos.add(look.multiply(maxDist));
		double bestDist = maxDist;
		Vec3d bestPoint = end;

		var blockHit = world.raycast(new RaycastContext(
				eyePos,
				end,
				RaycastContext.ShapeType.COLLIDER,
				RaycastContext.FluidHandling.NONE,
				shooter
		));
		if (blockHit.getType() != HitResult.Type.MISS) {
			double d = eyePos.distanceTo(blockHit.getPos());
			if (d < bestDist) {
				bestDist = d;
				bestPoint = blockHit.getPos();
			}
		}

		Box searchBox = shooter.getBoundingBox().stretch(look.multiply(bestDist)).expand(1.0);
		for (LivingEntity candidate : world.getEntitiesByClass(
				LivingEntity.class,
				searchBox,
				entity -> entity != shooter && entity.isAlive() && !entity.isSpectator()
		)) {
			var entityHit = candidate.getBoundingBox().expand(0.3).raycast(eyePos, bestPoint);
			if (entityHit.isPresent()) {
				double d = eyePos.distanceTo(entityHit.get());
				if (d < bestDist) {
					bestDist = d;
					bestPoint = entityHit.get();
				}
			}
		}

		if (bestDist < MIN_CONVERGENCE_DISTANCE) {
			return eyePos.add(look.multiply(MIN_CONVERGENCE_DISTANCE));
		}
		return bestPoint;
	}
}
