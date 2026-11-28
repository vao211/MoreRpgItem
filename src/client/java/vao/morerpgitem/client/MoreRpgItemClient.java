package vao.morerpgitem.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.spell_engine.api.effect.CustomParticleStatusEffect;
import net.spell_engine.api.render.BuffParticleSpawner;
import net.spell_engine.api.spell.fx.ParticleGroup;
import net.spell_engine.api.spell.fx.ParticleGroupBuilder;
import net.spell_engine.client.util.Color;
import net.spell_engine.fx.SpellEngineParticles;
import vao.morerpgitem.effect.EternityReviveHandler;
import vao.morerpgitem.effect.ModEffects;
import vao.morerpgitem.gamerule.ModGameRules;

public class MoreRpgItemClient implements ClientModInitializer {
	private static volatile boolean eternityRevivingActive = false;

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(
				ModGameRules.FriendlyFireSyncPayload.ID,
				(payload, context) -> ModGameRules.setClientFriendlyFire(payload.enabled())
		);
		ClientPlayNetworking.registerGlobalReceiver(
				EternityReviveHandler.ReviveStatePayload.ID,
				(payload, context) -> context.client().execute(() -> {
					eternityRevivingActive = payload.active();
					if (payload.active()) {
						context.client().setScreen(new EternityRevivingScreen());
					} else if (context.client().currentScreen instanceof EternityRevivingScreen) {
						context.client().setScreen(null);
					}
				})
		);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (eternityRevivingActive && !(client.currentScreen instanceof EternityRevivingScreen)) {
				client.setScreen(new EternityRevivingScreen());
			}
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ModGameRules.setClientFriendlyFire(false);
			eternityRevivingActive = false;
		});

		CustomParticleStatusEffect.register(
				ModEffects.FROST_RELIC_SLOW.effect,
				new BuffParticleSpawner(SpellEngineParticles.snowflake.id().toString(), 0.5F)
		);

		CustomParticleStatusEffect.register(
				ModEffects.FLAME_RELIC_BURN.effect,
				new BuffParticleSpawner(SpellEngineParticles.flame_spark.id().toString(), 0.75F)
		);

		CustomParticleStatusEffect.register(
				ModEffects.STUN.effect,
				new BuffParticleSpawner(
						ParticleGroupBuilder.magic(SpellEngineParticles.magic_star, ParticleGroup.Motion.FLOAT)
								.color(Color.ELECTRIC)
								.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
										.verticalOrigin(ParticleGroupBuilder.Batches.HEAD)
										.count(2)
										.speed(0.06F, 0.10F))
				).withFrequency(5)
		);
	}
}