package vao.morerpgitem.effect;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.item.ModRelics;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles Eternity Belt's fatal-damage interception, 2-second stasis, and in-place revival.
 */
public final class EternityReviveHandler {
	private static final class PendingRevive {
		final ServerWorld world;
		final double x;
		final double y;
		final double z;
		final float yaw;
		final float pitch;
		int remainingTicks;

		PendingRevive(ServerWorld world, double x, double y, double z, float yaw, float pitch, int remainingTicks) {
			this.world = world;
			this.x = x;
			this.y = y;
			this.z = z;
			this.yaw = yaw;
			this.pitch = pitch;
			this.remainingTicks = remainingTicks;
		}
	}

	public record ReviveStatePayload(boolean active, int remainingTicks) implements CustomPayload {
		public static final Id<ReviveStatePayload> ID = new Id<>(MoreRpgItem.id("eternity_revive_state"));
		public static final PacketCodec<RegistryByteBuf, ReviveStatePayload> CODEC = PacketCodec.tuple(
				PacketCodecs.BOOL,
				ReviveStatePayload::active,
				PacketCodecs.VAR_INT,
				ReviveStatePayload::remainingTicks,
				ReviveStatePayload::new
		);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	private static final Map<UUID, PendingRevive> ACTIVE_REVIVES = new ConcurrentHashMap<>();
	private static boolean registered = false;

	private EternityReviveHandler() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;

		PayloadTypeRegistry.playS2C().register(ReviveStatePayload.ID, ReviveStatePayload.CODEC);

		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (entity instanceof ServerPlayerEntity player && ACTIVE_REVIVES.containsKey(player.getUuid())) {
				return false;
			}
			return true;
		});

		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, damageSource, damageAmount) -> {
			if (!(entity instanceof ServerPlayerEntity player)) {
				return true;
			}
			if (ACTIVE_REVIVES.containsKey(player.getUuid())) {
				return false;
			}
			var beltItem = ModRelics.ETERNITY_BELT.item().get();
			if (!ModRelics.isItemEquipped(player, beltItem) || player.getItemCooldownManager().isCoolingDown(beltItem)) {
				return true;
			}

			int delayTicks = Math.max(1, (int) Math.round(Math.max(0.1, MoreRpgItem.TWEAKS_CONFIG.value.eternity_belt_revive_delay_seconds) * 20.0));
			int cooldownTicks = Math.max(20, (int) Math.round(Math.max(1.0, MoreRpgItem.TWEAKS_CONFIG.value.eternity_belt_cooldown_seconds) * 20.0));

			player.getItemCooldownManager().set(beltItem, cooldownTicks);
			player.setHealth(1.0F);
			player.extinguish();
			player.fallDistance = 0.0F;
			player.setVelocity(Vec3d.ZERO);
			player.velocityModified = true;

			for (StatusEffectInstance effect : List.copyOf(player.getStatusEffects())) {
				if (!effect.getEffectType().value().isBeneficial()) {
					player.removeStatusEffect(effect.getEffectType());
				}
			}

			ServerWorld world = player.getServerWorld();
			double safeY = Math.max(player.getY(), world.getBottomY() + 1.0);
			ACTIVE_REVIVES.put(player.getUuid(), new PendingRevive(
					world,
					player.getX(),
					safeY,
					player.getZ(),
					player.getYaw(),
					player.getPitch(),
					delayTicks
			));

			world.playSound(
					null,
					player.getX(),
					safeY,
					player.getZ(),
					SoundEvents.ITEM_TOTEM_USE,
					SoundCategory.PLAYERS,
					0.8F,
					1.1F
			);
			ServerPlayNetworking.send(player, new ReviveStatePayload(true, delayTicks));
			return false;
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (ACTIVE_REVIVES.isEmpty()) {
				return;
			}
			for (var entry : List.copyOf(ACTIVE_REVIVES.entrySet())) {
				UUID uuid = entry.getKey();
				PendingRevive pending = entry.getValue();
				ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
				if (player == null) {
					continue;
				}
				if (pending.remainingTicks > 0) {
					pending.remainingTicks--;
					player.setHealth(1.0F);
					player.extinguish();
					player.fallDistance = 0.0F;
					player.setVelocity(Vec3d.ZERO);
					player.velocityModified = true;
					if (player.getServerWorld() != pending.world
							|| player.squaredDistanceTo(pending.x, pending.y, pending.z) > 0.02) {
						player.teleport(pending.world, pending.x, pending.y, pending.z, pending.yaw, pending.pitch);
					}
					continue;
				}

				ACTIVE_REVIVES.remove(uuid);
				completeRevive(player, pending);
			}
		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			PendingRevive pending = ACTIVE_REVIVES.remove(player.getUuid());
			if (pending != null) {
				float reviveHp = (float) Math.min(
						player.getMaxHealth(),
						Math.max(1.0, MoreRpgItem.TWEAKS_CONFIG.value.eternity_belt_revive_health)
				);
				player.setHealth(reviveHp);
				player.fallDistance = 0.0F;
			}
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
				ServerPlayNetworking.send(handler.getPlayer(), new ReviveStatePayload(false, 0))
		);
	}

	public static void clearServerRuntimeState() {
		ACTIVE_REVIVES.clear();
	}

	private static void completeRevive(ServerPlayerEntity player, PendingRevive pending) {
		player.teleport(pending.world, pending.x, pending.y, pending.z, pending.yaw, pending.pitch);
		player.setVelocity(Vec3d.ZERO);
		player.velocityModified = true;
		player.fallDistance = 0.0F;
		player.extinguish();

		float reviveHp = (float) Math.min(
				player.getMaxHealth(),
				Math.max(1.0, MoreRpgItem.TWEAKS_CONFIG.value.eternity_belt_revive_health)
		);
		player.setHealth(reviveHp);

		pending.world.spawnParticles(ParticleTypes.FLAME, pending.x, pending.y + 1.0, pending.z, 28, 0.45, 0.75, 0.45, 0.06);
		pending.world.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, pending.x, pending.y + 1.0, pending.z, 24, 0.4, 0.7, 0.4, 0.25);
		pending.world.playSound(
				null,
				pending.x,
				pending.y,
				pending.z,
				SoundEvents.ENTITY_PLAYER_LEVELUP,
				SoundCategory.PLAYERS,
				0.9F,
				1.2F
		);
		ServerPlayNetworking.send(player, new ReviveStatePayload(false, 0));
	}
}
