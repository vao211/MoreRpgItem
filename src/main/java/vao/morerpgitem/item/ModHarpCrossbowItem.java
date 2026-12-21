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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.spell_engine.internals.SpellTriggers;
import net.spell_engine.internals.delivery.arrow.ArrowExtension;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.effect.ModEffects;

import java.util.function.Supplier;

/**
 * Custom Harp Crossbow that fires a 3-projectile scatter volley (center + 2 side projectiles)
 * and triggers weapon-specific passive effects.
 */
public class ModHarpCrossbowItem extends ModRangedCrossbowItem {
	public static final String INFERNO_HARP_CROSSBOW_PASSIVE_KEY = "item.morerpgitem.inferno_harp_crossbow.passive";
	public static final String VENOMINAGA_HARP_CROSSBOW_PASSIVE_KEY = "item.morerpgitem.venominaga_harp_crossbow.passive";

	private static final double[] SCATTER_SIDES = new double[]{-1.0, 1.0};
	private static final double LATERAL_SPAWN_OFFSET = 0.35;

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

		double spreadRadians = Math.toRadians(Math.clamp(MoreRpgItem.TWEAKS_CONFIG.value.harp_crossbow_spread_angle_degrees, 1.0, 45.0));
		double cosSpread = Math.cos(spreadRadians);
		double sinSpread = Math.sin(spreadRadians);

		Vec3d eyePos = shooter.getEyePos();
		for (double side : SCATTER_SIDES) {
			Vec3d spawnPos = eyePos.add(right.multiply(side * LATERAL_SPAWN_OFFSET));
			Vec3d shotDir = look.multiply(cosSpread).add(right.multiply(side * sinSpread)).normalize();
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
				arrow.setVelocity(shotDir.x, shotDir.y, shotDir.z, speed, divergence);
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
}
