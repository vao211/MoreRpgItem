package vao.morerpgitem.gamerule;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import vao.morerpgitem.MoreRpgItem;

/**
 * Registers the {@code friendlyFire} world gamerule (default {@code false}) and synchronizes
 * its value to connected clients so client-side targeting matches server-side enforcement.
 */
public final class ModGameRules {
	public static final String FRIENDLY_FIRE_NAME = "friendlyFire";

	public static final GameRules.Key<GameRules.BooleanRule> FRIENDLY_FIRE = GameRuleRegistry.register(
			FRIENDLY_FIRE_NAME,
			GameRules.Category.PLAYER,
			GameRuleFactory.createBooleanRule(false, (server, rule) -> syncToAll(server, rule.get()))
	);

	private static volatile boolean clientFriendlyFireEnabled = false;
	private static boolean registered = false;

	public record FriendlyFireSyncPayload(boolean enabled) implements CustomPayload {
		public static final Id<FriendlyFireSyncPayload> ID = new Id<>(MoreRpgItem.id("friendly_fire_sync"));
		public static final PacketCodec<RegistryByteBuf, FriendlyFireSyncPayload> CODEC = PacketCodec.tuple(
				PacketCodecs.BOOL,
				FriendlyFireSyncPayload::enabled,
				FriendlyFireSyncPayload::new
		);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;

		PayloadTypeRegistry.playS2C().register(FriendlyFireSyncPayload.ID, FriendlyFireSyncPayload.CODEC);

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			boolean enabled = server.getGameRules().getBoolean(FRIENDLY_FIRE);
			ServerPlayNetworking.send(handler.getPlayer(), new FriendlyFireSyncPayload(enabled));
		});
	}

	public static void syncToAll(MinecraftServer server, boolean enabled) {
		var payload = new FriendlyFireSyncPayload(enabled);
		for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
			ServerPlayNetworking.send(player, payload);
		}
	}

	public static void setClientFriendlyFire(boolean enabled) {
		clientFriendlyFireEnabled = enabled;
	}

	/**
	 * Returns whether this mod's custom Friendly Fire system is enabled in {@code tweaks.json}.
	 */
	public static boolean isCustomFriendlyFireEnabled() {
		return MoreRpgItem.TWEAKS_CONFIG.value.customFriendlyFire;
	}

	/**
	 * Returns whether the {@code friendlyFire} gamerule is currently enabled in the given world.
	 */
	public static boolean isFriendlyFireEnabled(@Nullable World world) {
		if (!isCustomFriendlyFireEnabled()) {
			return false;
		}
		if (world != null && !world.isClient()) {
			return world.getGameRules().getBoolean(FRIENDLY_FIRE);
		}
		return clientFriendlyFireEnabled;
	}

	/**
	 * Resolves the controlling {@link PlayerEntity} for a player or a player-owned {@link Tameable}.
	 */
	@Nullable
	public static PlayerEntity resolveControllingPlayer(@Nullable Entity entity) {
		if (entity instanceof PlayerEntity player) {
			return player;
		}
		if (entity instanceof Tameable tameable && tameable.getOwner() instanceof PlayerEntity owner) {
			return owner;
		}
		return null;
	}

	private ModGameRules() {
	}
}
