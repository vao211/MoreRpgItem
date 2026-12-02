package vao.morerpgitem.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.Identifier;
import net.spell_engine.api.effect.CustomParticleStatusEffect;
import net.spell_engine.api.render.BuffParticleSpawner;
import net.spell_engine.api.spell.fx.ParticleGroup;
import net.spell_engine.api.spell.fx.ParticleGroupBuilder;
import net.spell_engine.client.util.Color;
import net.spell_engine.fx.SpellEngineParticles;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.effect.EternityReviveHandler;
import vao.morerpgitem.effect.ModEffects;
import vao.morerpgitem.gamerule.ModGameRules;

public class MoreRpgItemClient implements ClientModInitializer {
	public static final Identifier BLACK_HOLE_GUI_MODEL = MoreRpgItem.id("item/black_hole_gauntlet_gui");
	public static final Identifier DEVIL_HANDSHAKE_GUI_MODEL = MoreRpgItem.id("item/devil_handshake_gui");
	public static final Identifier LYRE_OF_BURNING_SUN_3D_MODEL = MoreRpgItem.id("item/lyre_of_burning_sun_model");
	public static final Identifier LYRE_OF_CHAOS_3D_MODEL = MoreRpgItem.id("item/lyre_of_chaos_model");
	public static final Identifier LUTE_OF_DESTRUCTION_3D_MODEL = MoreRpgItem.id("item/lute_of_destruction_model");
	public static final Identifier LUTE_OF_HEAVEN_3D_MODEL = MoreRpgItem.id("item/lute_of_heaven_model");
	private static volatile boolean eternityRevivingActive = false;

	@Override
	public void onInitializeClient() {
		var afterSpellsPhase = MoreRpgItem.id("after_spell_tooltip");
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.addPhaseOrdering(
				net.fabricmc.fabric.api.event.Event.DEFAULT_PHASE,
				afterSpellsPhase
		);
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register(
				afterSpellsPhase,
				(stack, tooltipContext, tooltipType, lines) -> {
					if (stack.getItem() instanceof vao.morerpgitem.item.PassiveTooltipHelper.Provider provider) {
						String passiveKey = provider.getPassiveTranslationKey();
						if (passiveKey != null && !passiveKey.isEmpty()) {
							appendSpellEngineStylePassiveTooltip(lines, passiveKey);
						}
					}
				}
		);
		ModelLoadingPlugin.register(context -> context.addModels(
				BLACK_HOLE_GUI_MODEL,
				DEVIL_HANDSHAKE_GUI_MODEL,
				LYRE_OF_BURNING_SUN_3D_MODEL,
				LYRE_OF_CHAOS_3D_MODEL,
				LUTE_OF_DESTRUCTION_3D_MODEL,
				LUTE_OF_HEAVEN_3D_MODEL
		));
		for (var shield : vao.morerpgitem.item.ModEquipment.SHIELDS) {
			if (shield.item() != null) {
				net.minecraft.client.item.ModelPredicateProviderRegistry.register(
						shield.item(),
						Identifier.ofVanilla("blocking"),
						(stack, world, entity, seed) ->
								entity != null && entity.isUsingItem() && entity.getActiveItem() == stack ? 1.0F : 0.0F
				);
			}
		}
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

		HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
			var client = MinecraftClient.getInstance();
			var player = client.player;
			if (player == null || client.options.hudHidden || ModEffects.TERMINUS_FOCUS.entry == null) {
				return;
			}
			int beneficialIndex = 0;
			int scaledWidth = client.getWindow().getScaledWidth();
			for (StatusEffectInstance effect : player.getStatusEffects()) {
				if (!effect.shouldShowIcon() || !effect.getEffectType().value().isBeneficial()) {
					continue;
				}
				beneficialIndex++;
				if (effect.getEffectType().equals(ModEffects.TERMINUS_FOCUS.entry)) {
					int iconX = scaledWidth - 25 * beneficialIndex;
					int iconY = 1;
					String countText = String.valueOf(effect.getAmplifier() + 1);
					int textWidth = client.textRenderer.getWidth(countText);
					drawContext.drawTextWithShadow(
							client.textRenderer,
							countText,
							iconX + 22 - textWidth,
							iconY + 14,
							0xFFF2B3
					);
					break;
				}
			}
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

	private static void appendSpellEngineStylePassiveTooltip(java.util.List<net.minecraft.text.Text> tooltip, String passiveKey) {
		var keybinding = net.spell_engine.client.input.Keybindings.tooltip_details;
		if (keybinding.isUnbound()) {
			keybinding = net.spell_engine.client.input.Keybindings.bypass_spell_hotbar;
		}
		boolean showDetails = net.spell_engine.client.SpellEngineClient.config.alwaysShowFullTooltip
				|| (!keybinding.isUnbound() && isKeybindingPressedInGui(keybinding));

		int holdHintIndex = -1;
		for (int i = tooltip.size() - 1; i >= 0; i--) {
			if (tooltip.get(i).getContent() instanceof net.minecraft.text.TranslatableTextContent translatable
					&& "spell.tooltip.hold_for_details".equals(translatable.getKey())) {
				holdHintIndex = i;
				break;
			}
		}

		var passiveLines = new java.util.ArrayList<net.minecraft.text.Text>();
		passiveLines.add(net.minecraft.text.Text.translatable("spell.tooltip.container.list.passives")
				.formatted(net.minecraft.util.Formatting.GRAY));
		passiveLines.add(net.minecraft.text.Text.literal(" ")
				.append(net.minecraft.text.Text.translatable(passiveKey + ".name")
						.formatted(net.minecraft.util.Formatting.GRAY, net.minecraft.util.Formatting.BOLD)));
		if (showDetails) {
			passiveLines.add(net.minecraft.text.Text.literal("  ")
					.append(net.minecraft.text.Text.translatable(passiveKey))
					.formatted(net.minecraft.util.Formatting.DARK_GREEN));
		}

		if (holdHintIndex >= 0) {
			tooltip.addAll(holdHintIndex, passiveLines);
		} else {
			if (!showDetails && !keybinding.isUnbound()) {
				passiveLines.add(net.minecraft.text.Text.translatable(
								"spell.tooltip.hold_for_details",
								keybinding.getBoundKeyLocalizedText())
						.formatted(net.minecraft.util.Formatting.DARK_GRAY));
			}
			tooltip.addAll(passiveLines);
		}
	}

	private static boolean isKeybindingPressedInGui(net.minecraft.client.option.KeyBinding keybinding) {
		var client = MinecraftClient.getInstance();
		if (client == null || client.getWindow() == null) {
			return false;
		}
		var boundKey = net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.getBoundKeyOf(keybinding);
		if (boundKey.getCategory() == net.minecraft.client.util.InputUtil.Type.MOUSE) {
			return org.lwjgl.glfw.GLFW.glfwGetMouseButton(client.getWindow().getHandle(), boundKey.getCode()) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
		}
		return net.minecraft.client.util.InputUtil.isKeyPressed(client.getWindow().getHandle(), boundKey.getCode());
	}
}