package vao.morerpgitem.spell;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.mrpg_lib.compat.spell_engine.particle.MoreSpellParticles;
import com.mrpg_lib.compat.spell_power.MoreSpellSchools;
import com.mrpg_lib.sounds.MRPGLibSounds;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.spell_engine.api.event.CombatEvents;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.event.SpellHandlers;
import net.spell_engine.api.spell.fx.Fx;
import net.spell_engine.api.spell.fx.ParticleGroup;
import net.spell_engine.api.spell.fx.ParticleGroupBuilder;
import net.spell_engine.api.spell.fx.PlayerAnimation;
import net.spell_engine.api.spell.fx.Sound;
import net.spell_engine.api.spell.tooltip.TooltipTokens;
import net.spell_engine.client.util.Color;
import net.spell_engine.compat.MultipartEntityCompat;
import net.spell_engine.fx.SpellEngineParticles;
import net.spell_engine.fx.SpellEngineSounds;
import net.spell_engine.internals.SpellExecution;
import net.spell_engine.internals.delivery.arrow.ArrowExtension;
import net.spell_engine.internals.impact.SpellImpacts;
import net.spell_engine.internals.target.EntityRelations;
import net.spell_engine.internals.target.SpellTarget;
import net.spell_engine.utils.TargetHelper;
import net.spell_power.api.SpellPower;
import net.spell_power.api.SpellSchools;
import vao.morerpgitem.MoreRpgItem;
import vao.morerpgitem.effect.ModEffects;
import vao.morerpgitem.mixin.MobEntityTargetAccessor;

/**
 * Spell definitions, reusable impact builders, and custom delivery handlers for More RPG Items.
 */
public class ModSpells {
	public record Entry(Identifier id, Spell spell, String titleEn, String descriptionEn, String titleVi, String descriptionVi) {
	}

	public static final List<Entry> ENTRIES = new ArrayList<>();

	private static Entry add(Entry entry) {
		ENTRIES.add(entry);
		return entry;
	}

	public static final Identifier FROST_BOX_8X8X2_HANDLER = MoreRpgItem.id("frost_box_8x8x2");
	public static final Identifier FLAME_BOX_8X8X2_HANDLER = MoreRpgItem.id("flame_box_8x8x2");
	public static final Identifier ARCANA_NEAREST_TARGETS_HANDLER = MoreRpgItem.id("arcana_nearest_targets");
	public static final Identifier EARTH_BOX_8X8X2_HANDLER = MoreRpgItem.id("earth_box_8x8x2");
	public static final Identifier WATER_BOX_4X4X2_HANDLER = MoreRpgItem.id("water_box_4x4x2");
	public static final Identifier AIR_BOX_8X8X2_HANDLER = MoreRpgItem.id("air_box_8x8x2");
	public static final Identifier HOLY_BOX_8X8X2_HANDLER = MoreRpgItem.id("holy_box_8x8x2");
	public static final Identifier HEART_OF_COURAGE_HANDLER = MoreRpgItem.id("heart_of_courage_bastion");
	public static final Identifier HEART_OF_WARRIOR_HANDLER = MoreRpgItem.id("heart_of_warrior_bloodlust");
	public static final Identifier HEART_OF_BERSERKER_HANDLER = MoreRpgItem.id("heart_of_berserker_frenzy");
	public static final Identifier CHARM_OF_ARCHER_HANDLER = MoreRpgItem.id("glove_of_archer_focus");
	public static final Identifier MEDAL_OF_WAR_ARCHER_HANDLER = MoreRpgItem.id("medal_of_war_archer_valor");
	public static final Identifier OCULAR_OF_DEADEYE_HANDLER = MoreRpgItem.id("ocular_of_deadeye_sight");
	public static final Identifier TUNDRA_RELIC_HANDLER = MoreRpgItem.id("tundra_relic_hunt");
	public static final Identifier MUSICAL_NOTE_OF_BARD_HANDLER = MoreRpgItem.id("musical_note_of_bard_anthem");
	public static final Identifier CERTIFICATE_OF_FORCE_MASTER_HANDLER = MoreRpgItem.id("certificate_of_force_master_focus");
	public static final Identifier MOON_STONE_OF_WITCHER_HANDLER = MoreRpgItem.id("moon_stone_of_witcher_trance");
	public static final Identifier POISON_OF_ROGUE_HANDLER = MoreRpgItem.id("poison_of_rogue_ambush");
	public static final Identifier BANNER_OF_COMMAND_HANDLER = MoreRpgItem.id("banner_of_command_rally");
	public static final Identifier SHADOW_CLOAK_HANDLER = MoreRpgItem.id("shadow_cloak_recall");
	public static final Identifier MAGICIAN_CLOAK_HANDLER = MoreRpgItem.id("magician_cloak_surge");
	public static final Identifier ZEPHYR_CLOAK_HANDLER = MoreRpgItem.id("zephyr_cloak_gust");
	public static final Identifier WOODEN_BACK_SHIELD_HANDLER = MoreRpgItem.id("wooden_back_shield_brace");
	public static final Identifier SHIELD_OF_THE_LOST_HANDLER = MoreRpgItem.id("shield_of_the_lost_ward");
	public static final Identifier DEMONIC_MASK_HANDLER = MoreRpgItem.id("demonic_mask_hunt");
	public static final Identifier FLOWER_WIDGET_HANDLER = MoreRpgItem.id("flower_widget_cleanse");

	public static final float RELIC_DEFAULT_COOLDOWN = 30.0F;
	public static final float BANNER_OF_COMMAND_COOLDOWN = 80.0F;
	public static final float SHADOW_CLOAK_COOLDOWN = 40.0F;
	public static final float MAGICIAN_CLOAK_COOLDOWN = 70.0F;
	public static final float ZEPHYR_CLOAK_COOLDOWN = 70.0F;
	public static final float WOODEN_BACK_SHIELD_COOLDOWN = 50.0F;
	public static final float SHIELD_OF_THE_LOST_COOLDOWN = 40.0F;
	public static final float DEMONIC_MASK_COOLDOWN = 80.0F;
	public static final float FLOWER_WIDGET_COOLDOWN = 60.0F;
	public static final float FLOWER_WIDGET_HEAL_COEFFICIENT = 1.0F;
	public static final float FROST_RELIC_SLOW_DURATION = 5.0F;
	public static final float FLAME_RELIC_BURN_DURATION = 3.0F;
	public static final float FLAME_RELIC_BURN_PERCENT = 0.02F;
	public static final float ARCANA_RELIC_STUN_DURATION = 2.0F;
	public static final float ARCANA_RELIC_DAMAGE_COEFFICIENT = 1.0F;
	public static final float EARTH_RELIC_SOFTEN_DURATION = 4.0F;
	public static final float EARTH_RELIC_SOFTEN_PERCENT = 0.20F;
	public static final float WATER_RELIC_WEAKNESS_DURATION = 4.0F;
	public static final float WATER_RELIC_WEAKNESS_PERCENT = 0.60F;
	public static final float AIR_RELIC_DAMAGE_COEFFICIENT = 0.50F;
	public static final float HOLY_RELIC_HEAL_COEFFICIENT = 0.80F;
	public static final float HOLY_RELIC_DAMAGE_COEFFICIENT = 0.75F;
	public static final float HEART_OF_COURAGE_DURATION = 8.0F;
	public static final float HEART_OF_WARRIOR_DURATION = 8.0F;
	public static final float HEART_OF_WARRIOR_LIFESTEAL_PERCENT = 0.20F;
	public static final float HEART_OF_BERSERKER_DURATION = 8.0F;
	public static final float HEART_OF_BERSERKER_HEALTH_COST_PERCENT = 0.20F;
	public static final float HEART_OF_BERSERKER_RAGE_PERCENT = 0.20F;
	public static final float CHARM_OF_ARCHER_DURATION = 8.0F;
	public static final float MEDAL_OF_WAR_ARCHER_DURATION = 8.0F;
	public static final float OCULAR_OF_DEADEYE_DURATION = 8.0F;
	public static final float TUNDRA_RELIC_FROST_DURATION = 8.0F;
	public static final float MUSICAL_NOTE_OF_BARD_DURATION = 8.0F;
	public static final float CERTIFICATE_OF_FORCE_MASTER_DURATION = 8.0F;
	public static final float MOON_STONE_OF_WITCHER_DURATION = 8.0F;
	public static final float POISON_OF_ROGUE_DURATION = 5.0F;

	public static final Entry FROST_RELIC_CHILL = add(createFrostRelicChill());
	public static final Entry FLAME_RELIC_IGNITE = add(createFlameRelicIgnite());
	public static final Entry ARCANA_RELIC_SURGE = add(createArcanaRelicSurge());
	public static final Entry EARTH_RELIC_SOFTEN = add(createEarthRelicSoften());
	public static final Entry WATER_RELIC_WAVE = add(createWaterRelicWave());
	public static final Entry AIR_RELIC_TEMPEST = add(createAirRelicTempest());
	public static final Entry HOLY_RELIC_RADIANCE = add(createHolyRelicRadiance());
	public static final Entry HEART_OF_COURAGE_BASTION = add(createHeartOfCourageBastion());
	public static final Entry HEART_OF_WARRIOR_BLOODLUST = add(createHeartOfWarriorBloodlust());
	public static final Entry HEART_OF_BERSERKER_FRENZY = add(createHeartOfBerserkerFrenzy());
	public static final Entry CHARM_OF_ARCHER_FOCUS = add(createCharmOfArcherFocus());
	public static final Entry MEDAL_OF_WAR_ARCHER_VALOR = add(createMedalOfWarArcherValor());
	public static final Entry OCULAR_OF_DEADEYE_SIGHT = add(createOcularOfDeadeyeSight());
	public static final Entry TUNDRA_RELIC_HUNT = add(createTundraRelicHunt());
	public static final Entry MUSICAL_NOTE_OF_BARD_ANTHEM = add(createMusicalNoteOfBardAnthem());
	public static final Entry CERTIFICATE_OF_FORCE_MASTER_FOCUS = add(createCertificateOfForceMasterFocus());
	public static final Entry MOON_STONE_OF_WITCHER_TRANCE = add(createMoonStoneOfWitcherTrance());
	public static final Entry POISON_OF_ROGUE_AMBUSH = add(createPoisonOfRogueAmbush());
	public static final Entry BANNER_OF_COMMAND_RALLY = add(createBannerOfCommandRally());
	public static final Entry SHADOW_CLOAK_RECALL = add(createShadowCloakRecall());
	public static final Entry MAGICIAN_CLOAK_SURGE = add(createMagicianCloakSurge());
	public static final Entry ZEPHYR_CLOAK_GUST = add(createZephyrCloakGust());
	public static final Entry WOODEN_BACK_SHIELD_BRACE = add(createWoodenBackShieldBrace());
	public static final Entry SHIELD_OF_THE_LOST_WARD = add(createShieldOfTheLostWard());
	public static final Entry DEMONIC_MASK_HUNT = add(createDemonicMaskHunt());
	public static final Entry FLOWER_WIDGET_CLEANSE = add(createFlowerWidgetCleanse());

	private static final class PendingAirExplosion {
		final RegistryKey<World> worldKey;
		final UUID casterId;
		final UUID targetId;
		Vec3d fallbackPos;
		int ticksRemaining;
		final float damage;
		final double explosionRadius;

		PendingAirExplosion(
				RegistryKey<World> worldKey,
				UUID casterId,
				UUID targetId,
				Vec3d fallbackPos,
				int ticksRemaining,
				float damage,
				double explosionRadius
		) {
			this.worldKey = worldKey;
			this.casterId = casterId;
			this.targetId = targetId;
			this.fallbackPos = fallbackPos;
			this.ticksRemaining = ticksRemaining;
			this.damage = damage;
			this.explosionRadius = explosionRadius;
		}
	}

	private static final class CommandedZombie {
		final RegistryKey<World> worldKey;
		final UUID zombieId;
		final UUID ownerId;
		final long despawnTick;

		CommandedZombie(RegistryKey<World> worldKey, UUID zombieId, UUID ownerId, long despawnTick) {
			this.worldKey = worldKey;
			this.zombieId = zombieId;
			this.ownerId = ownerId;
			this.despawnTick = despawnTick;
		}
	}

	private record PriorityTarget(UUID targetId, long expiryTick) {
	}

	private static final class PendingShadowRecall {
		final RegistryKey<World> worldKey;
		final UUID casterId;
		final Vec3d originPos;
		final float originYaw;
		int ticksRemaining;

		PendingShadowRecall(RegistryKey<World> worldKey, UUID casterId, Vec3d originPos, float originYaw, int ticksRemaining) {
			this.worldKey = worldKey;
			this.casterId = casterId;
			this.originPos = originPos;
			this.originYaw = originYaw;
			this.ticksRemaining = ticksRemaining;
		}
	}

	private static final String BANNER_SUMMON_TAG = "morerpgitem_banner_summon";
	private static final String BANNER_DESPAWN_PREFIX = "morerpgitem_despawn_";
	private static final List<PendingAirExplosion> PENDING_AIR_EXPLOSIONS = new ArrayList<>();
	private static final List<PendingShadowRecall> PENDING_SHADOW_RECALLS = new ArrayList<>();
	private static final List<CommandedZombie> COMMANDED_ZOMBIES = new ArrayList<>();
	private static final Map<UUID, UUID> COMMANDED_ZOMBIE_OWNERS = new ConcurrentHashMap<>();
	private static final Map<UUID, PriorityTarget> OWNER_PRIORITY_TARGETS = new ConcurrentHashMap<>();
	private static final Map<UUID, Integer> PENDING_ROLL_BUFF_REMOVALS = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> TUNDRA_FROST_ARROW_EXPIRY = new ConcurrentHashMap<>();
	private static final Map<UUID, Integer> ROGUE_CRIT_STACKS_LEFT = new ConcurrentHashMap<>();
	private static long tundraPruneTick = 0L;
	private static boolean serverTickRegistered = false;

	private static Spell activeRelicSpellBase() {
		var spell = new Spell();
		spell.secondary_archetype = Spell.ExtendedArchetype.ANY;
		spell.range = 0;
		spell.tier = 4;

		spell.type = Spell.Type.ACTIVE;
		spell.active = new Spell.Active();

		spell.tooltip = new Spell.Tooltip();
		spell.tooltip.show_header = false;
		spell.tooltip.show_range = false;
		spell.tooltip.name = new Spell.Tooltip.LineOptions(false, false);
		spell.tooltip.description.color = Formatting.DARK_GREEN.asString();
		spell.tooltip.description.show_in_compact = true;

		return spell;
	}

	private static void configureCustomDelivery(Spell spell, Identifier handlerId) {
		spell.target.type = Spell.Target.Type.NONE;
		spell.deliver.type = Spell.Delivery.Type.CUSTOM;
		spell.deliver.custom = new Spell.Delivery.Custom();
		spell.deliver.custom.handler = handlerId.toString();
	}

	private static void configureCooldown(Spell spell, float seconds) {
		spell.cost = new Spell.Cost();
		spell.cost.cooldown = new Spell.Cost.Cooldown();
		spell.cost.cooldown.duration = seconds;
	}

	/**
	 * Reusable builder creating a Spell Engine {@link Spell.Impact} that applies {@link ModEffects#STUN}
	 * with stun sound and overhead star burst particles.
	 */
	public static Spell.Impact createStunImpact(float durationSeconds) {
		var stunImpact = new Spell.Impact();
		stunImpact.action = new Spell.Impact.Action();
		stunImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		stunImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		stunImpact.action.status_effect.effect_id = ModEffects.STUN.id.toString();
		stunImpact.action.status_effect.duration = durationSeconds;
		stunImpact.action.status_effect.show_particles = true;
		stunImpact.sound = new Sound(SpellEngineSounds.STUN_GENERIC.id());
		stunImpact.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_star, ParticleGroup.Motion.DECELERATE)
						.color(Color.ELECTRIC)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.HEAD)
								.count(14)
								.speed(0.18F, 0.30F))
		);
		return stunImpact;
	}

	private static Entry createFrostRelicChill() {
		var id = MoreRpgItem.id("frost_relic_chill");
		var effect = ModEffects.FROST_RELIC_SLOW;
		var slowToken = TooltipTokens.effect(
				effect.id,
				0,
				Identifier.of(EntityAttributes.GENERIC_MOVEMENT_SPEED.getIdAsString()),
				TooltipTokens.Format.ABS
		);

		var titleEn = "Glacial Nova";
		var descriptionEn = "Use: Releases a freezing wave within an 8x8x2 radius around you, slowing nearby mobs by "
				+ slowToken + " for {effect_duration} seconds.";

		var titleVi = "Hàn Băng Tỏa Kích";
		var descriptionVi = "Kích hoạt: Giải phóng luồng hàn khí trong bán kính 8x8x2 quanh bản thân, làm chậm các mob xung quanh đi "
				+ slowToken + " trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.FROST;
		configureCustomDelivery(spell, FROST_BOX_8X8X2_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(MRPGLibSounds.FROST_CRACKLE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_frost, ParticleGroup.Motion.DECELERATE)
						.color(Color.FROST)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(80)
								.speed(0.75F, 1.15F)),
				ParticleGroupBuilder.of(SpellEngineParticles.snowflake)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(55)
								.speed(0.55F, 0.95F))
		);

		var slowImpact = new Spell.Impact();
		slowImpact.action = new Spell.Impact.Action();
		slowImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		slowImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		slowImpact.action.status_effect.effect_id = effect.id.toString();
		slowImpact.action.status_effect.duration = FROST_RELIC_SLOW_DURATION;
		slowImpact.action.status_effect.show_particles = true;
		slowImpact.sound = new Sound(SpellEngineSounds.GENERIC_FROST_IMPACT.id());
		slowImpact.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(SpellEngineParticles.frost_shard)
						.batch(b -> b.shape(ParticleGroup.Shape.SPHERE)
								.count(20)
								.speed(0.45F, 0.75F)),
				ParticleGroupBuilder.of(SpellEngineParticles.snowflake)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.5F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(12)
								.speed(0.15F, 0.25F))
		);

		spell.impacts = List.of(slowImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createFlameRelicIgnite() {
		var id = MoreRpgItem.id("flame_relic_ignite");
		var effect = ModEffects.FLAME_RELIC_BURN;

		var titleEn = "Infernal Pulse";
		var descriptionEn = "Use: Releases a searing wave within an 8x8x2 radius around you, burning nearby mobs for "
				+ TooltipTokens.bakedPercent(FLAME_RELIC_BURN_PERCENT)
				+ " of their current health per second for {effect_duration} seconds.";

		var titleVi = "Hỏa Ngục Tỏa Xung";
		var descriptionVi = "Kích hoạt: Giải phóng sóng lửa trong bán kính 8x8x2 quanh bản thân, thiêu đốt các mob xung quanh gây sát thương bằng "
				+ TooltipTokens.bakedPercent(FLAME_RELIC_BURN_PERCENT)
				+ " máu hiện tại mỗi giây trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.FIRE;
		configureCustomDelivery(spell, FLAME_BOX_8X8X2_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_FIRE_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(SpellEngineParticles.flame_medium_a)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(75)
								.speed(0.75F, 1.15F)),
				ParticleGroupBuilder.of(SpellEngineParticles.flame_spark)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(60)
								.speed(0.55F, 0.95F))
		);

		var burnImpact = new Spell.Impact();
		burnImpact.action = new Spell.Impact.Action();
		burnImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		burnImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		burnImpact.action.status_effect.effect_id = effect.id.toString();
		burnImpact.action.status_effect.duration = FLAME_RELIC_BURN_DURATION;
		burnImpact.action.status_effect.show_particles = true;
		burnImpact.sound = new Sound(SpellEngineSounds.GENERIC_FIRE_IGNITE.id());
		burnImpact.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(SpellEngineParticles.flame)
						.batch(b -> b.shape(ParticleGroup.Shape.SPHERE)
								.count(18)
								.speed(0.35F, 0.65F)),
				ParticleGroupBuilder.of(SpellEngineParticles.flame_spark)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.5F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(14)
								.speed(0.15F, 0.28F))
		);

		spell.impacts = List.of(burnImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createArcanaRelicSurge() {
		var id = MoreRpgItem.id("arcana_relic_surge");

		var titleEn = "Arcane Convergence";
		var descriptionEn = "Use: Strikes up to 3 nearest mobs within an 8x8x2 radius, dealing {damage} Arcane damage and stunning them for {effect_duration} seconds.";

		var titleVi = "Bí Thuật Hội Tụ";
		var descriptionVi = "Kích hoạt: Giáng tia bí thuật lên tối đa 3 mob từ gần đến xa trong bán kính 8x8x2, gây {damage} sát thương Bí Thuật và làm Choáng chúng trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.ARCANE;
		configureCustomDelivery(spell, ARCANA_NEAREST_TARGETS_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_ARCANE_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_arcane, ParticleGroup.Motion.DECELERATE)
						.color(Color.ARCANE)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(65)
								.speed(0.65F, 1.05F)),
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_spell, ParticleGroup.Motion.ASCEND)
						.color(Color.ARCANE)
						.batch(b -> b.shape(ParticleGroup.Shape.SPHERE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(30)
								.speed(0.25F, 0.45F))
		);

		var arcaneDamageImpact = new Spell.Impact();
		arcaneDamageImpact.school = SpellSchools.ARCANE;
		arcaneDamageImpact.action = new Spell.Impact.Action();
		arcaneDamageImpact.action.type = Spell.Impact.Action.Type.DAMAGE;
		arcaneDamageImpact.action.damage = new Spell.Impact.Action.Damage();
		arcaneDamageImpact.action.damage.spell_power_coefficient = ARCANA_RELIC_DAMAGE_COEFFICIENT;
		arcaneDamageImpact.action.damage.knockback = 0.0F;
		arcaneDamageImpact.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_arcane, ParticleGroup.Motion.BURST)
						.color(Color.ARCANE)
						.batch(b -> b.shape(ParticleGroup.Shape.SPHERE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(28)
								.speed(0.45F, 0.80F)),
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_stripe, ParticleGroup.Motion.ASCEND)
						.color(Color.ARCANE)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.4F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(16)
								.speed(0.15F, 0.30F))
		);

		var stunImpact = createStunImpact(ARCANA_RELIC_STUN_DURATION);

		spell.impacts = List.of(arcaneDamageImpact, stunImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createEarthRelicSoften() {
		var id = MoreRpgItem.id("earth_relic_soften");
		var effect = ModEffects.SOFTEN;

		var titleEn = "Tectonic Rupture";
		var descriptionEn = "Use: Releases an earthen shockwave within an 8x8x2 radius around you, softening nearby enemies so they take "
				+ TooltipTokens.bakedPercent(EARTH_RELIC_SOFTEN_PERCENT)
				+ " more damage for {effect_duration} seconds.";

		var titleVi = "Địa Chấn Làm Mềm";
		var descriptionVi = "Kích hoạt: Giải phóng xung chấn đất trong bán kính 8x8x2 quanh bản thân, gây Làm Mềm tất cả kẻ địch xung quanh, tăng "
				+ TooltipTokens.bakedPercent(EARTH_RELIC_SOFTEN_PERCENT)
				+ " sát thương nhận vào trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = MoreSpellSchools.EARTH;
		configureCustomDelivery(spell, EARTH_BOX_8X8X2_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(MRPGLibSounds.EARTH_MAGIC_CAST_1.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(MoreSpellParticles.STONE_PARTICLE)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(24)
								.speed(0.75F, 1.15F)),
				ParticleGroupBuilder.of(MoreSpellParticles.STONE_EXPLOSION)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(8)
								.speed(0.45F, 0.85F))
		);

		var softenImpact = new Spell.Impact();
		softenImpact.action = new Spell.Impact.Action();
		softenImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		softenImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		softenImpact.action.status_effect.effect_id = effect.id.toString();
		softenImpact.action.status_effect.duration = EARTH_RELIC_SOFTEN_DURATION;
		softenImpact.action.status_effect.show_particles = true;
		softenImpact.sound = new Sound(MRPGLibSounds.EARTH_MAGIC_IMPACT_1.id());
		softenImpact.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(MoreSpellParticles.STONE_EXPLOSION)
						.batch(b -> b.shape(ParticleGroup.Shape.SPHERE)
								.count(4)
								.speed(0.35F, 0.65F)),
				ParticleGroupBuilder.of(MoreSpellParticles.STONE_PARTICLE)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.5F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(5)
								.speed(0.15F, 0.28F))
		);

		spell.impacts = List.of(softenImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createWaterRelicWave() {
		var id = MoreRpgItem.id("water_relic_wave");
		var effect = ModEffects.WATER_RELIC_WEAKNESS;

		var titleEn = "Tidal Surge";
		var descriptionEn = "Use: Releases a water wave within a 4x4x2 radius around you, knocking nearby mobs back 4 blocks and weakening them so they deal "
				+ TooltipTokens.bakedPercent(WATER_RELIC_WEAKNESS_PERCENT)
				+ " less damage for {effect_duration} seconds.";

		var titleVi = "Sóng Thủy Triều";
		var descriptionVi = "Kích hoạt: Phát ra sóng nước trong bán kính 4x4x2 quanh bản thân, đẩy lùi các mob ra 4 block và khiến chúng bị Suy Yếu, giảm "
				+ TooltipTokens.bakedPercent(WATER_RELIC_WEAKNESS_PERCENT)
				+ " sát thương gây ra trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = MoreSpellSchools.WATER;
		configureCustomDelivery(spell, WATER_BOX_4X4X2_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(MRPGLibSounds.WATER_WAVE_RELEASE_1.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(MoreSpellParticles.WATER_CIRCLE)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(12)
								.speed(0.55F, 0.85F)),
				ParticleGroupBuilder.of(MoreSpellParticles.WATER_SPLASH)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(20)
								.speed(0.45F, 0.80F))
		);

		var weakenImpact = new Spell.Impact();
		weakenImpact.action = new Spell.Impact.Action();
		weakenImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		weakenImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		weakenImpact.action.status_effect.effect_id = effect.id.toString();
		weakenImpact.action.status_effect.duration = WATER_RELIC_WEAKNESS_DURATION;
		weakenImpact.action.status_effect.show_particles = true;
		weakenImpact.sound = new Sound(MRPGLibSounds.WATER_MAGIC_IMPACT_1.id());
		weakenImpact.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(MoreSpellParticles.WATER_SPLASH)
						.batch(b -> b.shape(ParticleGroup.Shape.SPHERE)
								.count(6)
								.speed(0.30F, 0.55F)),
				ParticleGroupBuilder.of(MoreSpellParticles.WATER_MIST)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.4F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(5)
								.speed(0.12F, 0.24F))
		);

		spell.impacts = List.of(weakenImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createAirRelicTempest() {
		var id = MoreRpgItem.id("air_relic_tempest");

		var titleEn = "Updraft Blast";
		var descriptionEn = "Use: Launches nearby mobs within an 8x8x2 radius 4 blocks into the air. After 3 seconds, each mob explodes for {damage} Air damage to itself and nearby enemies (excluding you).";

		var titleVi = "Cuồng Phong Bùng Nổ";
		var descriptionVi = "Kích hoạt: Hất tung các mob trong bán kính 8x8x2 lên 4 block. Sau 3 giây, tại vị trí của mỗi mob sẽ phát nổ gây {damage} sát thương Gió lên mục tiêu và kẻ địch xung quanh (trừ người ra đòn).";

		var spell = activeRelicSpellBase();
		spell.school = MoreSpellSchools.AIR;
		configureCustomDelivery(spell, AIR_BOX_8X8X2_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(MRPGLibSounds.AIR_MAGIC_CAST_1.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(MoreSpellParticles.GUST)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(14)
								.speed(0.65F, 1.05F)),
				ParticleGroupBuilder.of(MoreSpellParticles.SMALL_GUST)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(18)
								.speed(0.45F, 0.85F))
		);

		var airDamageImpact = new Spell.Impact();
		airDamageImpact.school = MoreSpellSchools.AIR;
		airDamageImpact.action = new Spell.Impact.Action();
		airDamageImpact.action.type = Spell.Impact.Action.Type.DAMAGE;
		airDamageImpact.action.damage = new Spell.Impact.Action.Damage();
		airDamageImpact.action.damage.spell_power_coefficient = AIR_RELIC_DAMAGE_COEFFICIENT;
		airDamageImpact.action.damage.knockback = 0.0F;

		spell.impacts = List.of(airDamageImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createHolyRelicRadiance() {
		var id = MoreRpgItem.id("holy_relic_radiance");

		var titleEn = "Sacred Radiance";
		var descriptionEn = "Use: Releases holy light within an 8x8x2 radius, healing you, your pets, and allied players for {heal} and dealing {damage} damage to nearby enemies.";

		var titleVi = "Ánh Sáng Thần Thánh";
		var descriptionVi = "Kích hoạt: Tỏa ra ánh sáng thần thánh trong bán kính 8x8x2, hồi {heal} máu cho bản thân, thú cưng và đồng đội, đồng thời gây {damage} sát thương lên kẻ địch xung quanh.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.HEALING;
		configureCustomDelivery(spell, HOLY_BOX_8X8X2_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_HEALING_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_holy, ParticleGroup.Motion.DECELERATE)
						.color(Color.HOLY)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(24)
								.speed(0.55F, 0.90F)),
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_heal, ParticleGroup.Motion.ASCEND)
						.color(Color.HOLY)
						.batch(b -> b.shape(ParticleGroup.Shape.SPHERE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(16)
								.speed(0.20F, 0.40F))
		);

		var healImpact = new Spell.Impact();
		healImpact.school = SpellSchools.HEALING;
		healImpact.action = new Spell.Impact.Action();
		healImpact.action.type = Spell.Impact.Action.Type.HEAL;
		healImpact.action.heal = new Spell.Impact.Action.Heal();
		healImpact.action.heal.spell_power_coefficient = HOLY_RELIC_HEAL_COEFFICIENT;
		healImpact.sound = new Sound(SpellEngineSounds.GENERIC_HEALING_IMPACT_1.id());
		healImpact.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_heal, ParticleGroup.Motion.ASCEND)
						.color(Color.HOLY)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.2F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(8)
								.speed(0.15F, 0.30F))
		);

		var damageImpact = new Spell.Impact();
		damageImpact.school = SpellSchools.HEALING;
		damageImpact.action = new Spell.Impact.Action();
		damageImpact.action.type = Spell.Impact.Action.Type.DAMAGE;
		damageImpact.action.damage = new Spell.Impact.Action.Damage();
		damageImpact.action.damage.spell_power_coefficient = HOLY_RELIC_DAMAGE_COEFFICIENT;
		damageImpact.action.damage.knockback = 0.0F;
		damageImpact.sound = new Sound(SpellEngineSounds.GENERIC_HEALING_IMPACT_2.id());
		damageImpact.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_holy, ParticleGroup.Motion.BURST)
						.color(Color.HOLY)
						.batch(b -> b.shape(ParticleGroup.Shape.SPHERE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(8)
								.speed(0.30F, 0.55F))
		);

		spell.impacts = List.of(healImpact, damageImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createHeartOfCourageBastion() {
		var id = MoreRpgItem.id("heart_of_courage_bastion");
		var effect = ModEffects.COURAGE;

		var titleEn = "Bastion of Courage";
		var descriptionEn = "Use: Grants +1 Armor and +1 Armor Toughness for each nearby enemy (up to 6 stacks) for {effect_duration} seconds.";

		var titleVi = "Pháo Đài Dũng Khí";
		var descriptionVi = "Kích hoạt: Tăng 1 Giáp và 1 Độ Cứng Giáp với mỗi kẻ địch xung quanh (tối đa 6 tầng) trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.HEALING;
		configureCustomDelivery(spell, HEART_OF_COURAGE_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_HEALING_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_holy, ParticleGroup.Motion.ASCEND)
						.color(Color.HOLY)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.3F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(16)
								.speed(0.20F, 0.45F))
		);

		var courageImpact = new Spell.Impact();
		courageImpact.action = new Spell.Impact.Action();
		courageImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		courageImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		courageImpact.action.status_effect.effect_id = effect.id.toString();
		courageImpact.action.status_effect.duration = HEART_OF_COURAGE_DURATION;
		courageImpact.action.status_effect.show_particles = true;
		courageImpact.sound = new Sound(SpellEngineSounds.GENERIC_HEALING_IMPACT_1.id());

		spell.impacts = List.of(courageImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createHeartOfWarriorBloodlust() {
		var id = MoreRpgItem.id("heart_of_warrior_bloodlust");
		var effect = ModEffects.WARRIOR_LIFESTEAL;

		var titleEn = "Warrior's Bloodlust";
		var descriptionEn = "Use: Increases Lifesteal by "
				+ TooltipTokens.bakedPercent(HEART_OF_WARRIOR_LIFESTEAL_PERCENT)
				+ " for {effect_duration} seconds.";

		var titleVi = "Khát Máu Chiến Binh";
		var descriptionVi = "Kích hoạt: Tăng "
				+ TooltipTokens.bakedPercent(HEART_OF_WARRIOR_LIFESTEAL_PERCENT)
				+ " hút máu trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.GENERIC;
		configureCustomDelivery(spell, HEART_OF_WARRIOR_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(MRPGLibSounds.STRONG_ATTACK.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(MoreSpellParticles.BLOOD_DROP)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(16)
								.speed(0.25F, 0.50F))
		);

		var lifestealImpact = new Spell.Impact();
		lifestealImpact.action = new Spell.Impact.Action();
		lifestealImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		lifestealImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		lifestealImpact.action.status_effect.effect_id = effect.id.toString();
		lifestealImpact.action.status_effect.duration = HEART_OF_WARRIOR_DURATION;
		lifestealImpact.action.status_effect.show_particles = true;

		spell.impacts = List.of(lifestealImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createHeartOfBerserkerFrenzy() {
		var id = MoreRpgItem.id("heart_of_berserker_frenzy");
		var effect = ModEffects.BERSERKER_RAGE;

		var titleEn = "Berserker's Frenzy";
		var descriptionEn = "Use: Sacrifices "
				+ TooltipTokens.bakedPercent(HEART_OF_BERSERKER_HEALTH_COST_PERCENT)
				+ " of your current health (bypassing absorption) to increase Rage Power by "
				+ TooltipTokens.bakedPercent(HEART_OF_BERSERKER_RAGE_PERCENT)
				+ " for {effect_duration} seconds.";

		var titleVi = "Cuồng Nộ Hủy Diệt";
		var descriptionVi = "Kích hoạt: Nhận sát thương bằng "
				+ TooltipTokens.bakedPercent(HEART_OF_BERSERKER_HEALTH_COST_PERCENT)
				+ " máu hiện tại (bỏ qua tim vàng) để tăng Rage Power lên "
				+ TooltipTokens.bakedPercent(HEART_OF_BERSERKER_RAGE_PERCENT)
				+ " trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.GENERIC;
		configureCustomDelivery(spell, HEART_OF_BERSERKER_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(MRPGLibSounds.CRIPPLING_STRIKE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(MoreSpellParticles.RAGE_PAR)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(18)
								.speed(0.30F, 0.60F))
		);

		var rageImpact = new Spell.Impact();
		rageImpact.action = new Spell.Impact.Action();
		rageImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		rageImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		rageImpact.action.status_effect.effect_id = effect.id.toString();
		rageImpact.action.status_effect.duration = HEART_OF_BERSERKER_DURATION;
		rageImpact.action.status_effect.show_particles = true;

		spell.impacts = List.of(rageImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createCharmOfArcherFocus() {
		var id = MoreRpgItem.id("glove_of_archer_focus");
		var effect = ModEffects.ARCHER_GLOVE_BUFF;

		var titleEn = "Archer's Focus";
		var descriptionEn = "Use: Increases Draw Speed by 15%% and Arrow Velocity by 1 for {effect_duration} seconds, and increases your next Combat Roll distance by 20%%.";

		var titleVi = "Tập Trung Xạ Thủ";
		var descriptionVi = "Kích hoạt: Tăng 15%% tốc độ kéo cung và 1 tốc độ mũi tên trong {effect_duration} giây, đồng thời tăng 20%% tầm lướt cho lần roll tiếp theo.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.GENERIC;
		configureCustomDelivery(spell, CHARM_OF_ARCHER_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(MRPGLibSounds.AIR_MAGIC_CAST_1.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(MoreSpellParticles.SMALL_GUST)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(12)
								.speed(0.25F, 0.50F))
		);

		var buffImpact = new Spell.Impact();
		buffImpact.action = new Spell.Impact.Action();
		buffImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		buffImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		buffImpact.action.status_effect.effect_id = effect.id.toString();
		buffImpact.action.status_effect.duration = CHARM_OF_ARCHER_DURATION;
		buffImpact.action.status_effect.show_particles = true;

		spell.impacts = List.of(buffImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createMedalOfWarArcherValor() {
		var id = MoreRpgItem.id("medal_of_war_archer_valor");
		var effect = ModEffects.WAR_ARCHER_VALOR;

		var titleEn = "War Archer's Valor";
		var descriptionEn = "Use: Restores 20%% of your max health and increases Ranged Damage by 15%% and Critical Chance by 10%% for {effect_duration} seconds.";

		var titleVi = "Khí Phách Chiến Cung";
		var descriptionVi = "Kích hoạt: Hồi 20%% máu tối đa, tăng 15%% sát thương tầm xa và 10%% tỷ lệ chí mạng trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.GENERIC;
		configureCustomDelivery(spell, MEDAL_OF_WAR_ARCHER_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_HEALING_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_heal, ParticleGroup.Motion.ASCEND)
						.color(Color.HOLY)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.2F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(12)
								.speed(0.18F, 0.35F))
		);

		var valorImpact = new Spell.Impact();
		valorImpact.action = new Spell.Impact.Action();
		valorImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		valorImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		valorImpact.action.status_effect.effect_id = effect.id.toString();
		valorImpact.action.status_effect.duration = MEDAL_OF_WAR_ARCHER_DURATION;
		valorImpact.action.status_effect.show_particles = true;

		spell.impacts = List.of(valorImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createOcularOfDeadeyeSight() {
		var id = MoreRpgItem.id("ocular_of_deadeye_sight");
		var effect = ModEffects.DEADEYE_SIGHT;

		var titleEn = "Deadeye Sight";
		var descriptionEn = "Use: Increases Critical Damage by 15%%, Draw Speed by 10%%, and Arrow Velocity by 0.25 for {effect_duration} seconds.";

		var titleVi = "Tầm Nhìn Xạ Thần";
		var descriptionVi = "Kích hoạt: Tăng 15%% sát thương chí mạng, 10%% tốc độ kéo cung và 0.25 tốc độ mũi tên trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.GENERIC;
		configureCustomDelivery(spell, OCULAR_OF_DEADEYE_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_ARCANE_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_star, ParticleGroup.Motion.ASCEND)
						.color(Color.ARCANE)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.HEAD)
								.count(12)
								.speed(0.15F, 0.35F))
		);

		var sightImpact = new Spell.Impact();
		sightImpact.action = new Spell.Impact.Action();
		sightImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		sightImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		sightImpact.action.status_effect.effect_id = effect.id.toString();
		sightImpact.action.status_effect.duration = OCULAR_OF_DEADEYE_DURATION;
		sightImpact.action.status_effect.show_particles = true;

		spell.impacts = List.of(sightImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createTundraRelicHunt() {
		var id = MoreRpgItem.id("tundra_relic_hunt");
		var effect = ModEffects.TUNDRA_FROST_POWER;

		var titleEn = "Tundra Hunt";
		var descriptionEn = "Use: Increases Frost Power by 5%% for {effect_duration} seconds. For 4 seconds, gain +10%% movement speed and your arrows slow enemies by 60%% for 4 seconds.";

		var titleVi = "Săn Đuổi Băng Nguyên";
		var descriptionVi = "Kích hoạt: Tăng 5%% sức mạnh Băng trong {effect_duration} giây. Trong 4 giây tiếp theo, tăng 10%% tốc chạy và các mũi tên bắn ra làm chậm kẻ địch 60%% trong 4 giây.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.FROST;
		configureCustomDelivery(spell, TUNDRA_RELIC_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(MRPGLibSounds.FROST_CRACKLE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(SpellEngineParticles.snowflake)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(16)
								.speed(0.25F, 0.55F))
		);

		var frostImpact = new Spell.Impact();
		frostImpact.action = new Spell.Impact.Action();
		frostImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		frostImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		frostImpact.action.status_effect.effect_id = effect.id.toString();
		frostImpact.action.status_effect.duration = TUNDRA_RELIC_FROST_DURATION;
		frostImpact.action.status_effect.show_particles = true;

		spell.impacts = List.of(frostImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createMusicalNoteOfBardAnthem() {
		var id = MoreRpgItem.id("musical_note_of_bard_anthem");
		var effect = ModEffects.BARD_ANTHEM;

		var titleEn = "Bard's Anthem";
		var descriptionEn = "Use: Plays an inspiring melody within an 8x8x2 radius, increasing movement speed, attack speed, and healing received by 15%% for you and nearby allies for {effect_duration} seconds.";

		var titleVi = "Khúc Ca Thi Sĩ";
		var descriptionVi = "Kích hoạt: Tấu lên giai điệu cổ vũ trong bán kính 8x8x2, tăng 15%% tốc độ chạy, tốc độ đánh và khả năng hồi phục cho bản thân và đồng minh trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.ARCANE;
		configureCustomDelivery(spell, MUSICAL_NOTE_OF_BARD_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_HEALING_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(MoreSpellParticles.MUSIC_NOTE)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(16)
								.speed(0.35F, 0.70F))
		);

		var anthemImpact = new Spell.Impact();
		anthemImpact.action = new Spell.Impact.Action();
		anthemImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		anthemImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		anthemImpact.action.status_effect.effect_id = effect.id.toString();
		anthemImpact.action.status_effect.duration = MUSICAL_NOTE_OF_BARD_DURATION;
		anthemImpact.action.status_effect.show_particles = true;
		anthemImpact.sound = new Sound(SpellEngineSounds.GENERIC_HEALING_IMPACT_1.id());

		spell.impacts = List.of(anthemImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createCertificateOfForceMasterFocus() {
		var id = MoreRpgItem.id("certificate_of_force_master_focus");
		var effect = ModEffects.FORCE_MASTER_FOCUS;

		var titleEn = "Force Master's Focus";
		var descriptionEn = "Use: Increases Armor by 10%%, Attack Range by 1, and Attack Speed by 10%% for {effect_duration} seconds, while your attacks have a 15%% chance to stun enemies.";

		var titleVi = "Khí Công Tập Trung";
		var descriptionVi = "Kích hoạt: Tăng 10%% Giáp, 1 tầm đánh và 10%% tốc đánh trong {effect_duration} giây, đồng thời các đòn đánh có 15%% tỷ lệ làm choáng địch.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.ARCANE;
		configureCustomDelivery(spell, CERTIFICATE_OF_FORCE_MASTER_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_ARCANE_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_arcane, ParticleGroup.Motion.ASCEND)
						.color(Color.ARCANE)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.2F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(16)
								.speed(0.20F, 0.45F))
		);

		var focusImpact = new Spell.Impact();
		focusImpact.action = new Spell.Impact.Action();
		focusImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		focusImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		focusImpact.action.status_effect.effect_id = effect.id.toString();
		focusImpact.action.status_effect.duration = CERTIFICATE_OF_FORCE_MASTER_DURATION;
		focusImpact.action.status_effect.show_particles = true;

		spell.impacts = List.of(focusImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createMoonStoneOfWitcherTrance() {
		var id = MoreRpgItem.id("moon_stone_of_witcher_trance");
		var effect = ModEffects.WITCHER_MOON_TRANCE;

		var titleEn = "Moon Trance";
		var descriptionEn = "Use: Increases Adrenaline gain by 15%% and Spell Haste by 5%% for {effect_duration} seconds.";

		var titleVi = "Nguyệt Thần Nhập Định";
		var descriptionVi = "Kích hoạt: Tăng 15%% Adrenaline gain và 5%% tốc độ thi triển phép trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.GENERIC;
		configureCustomDelivery(spell, MOON_STONE_OF_WITCHER_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_ARCANE_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_star, ParticleGroup.Motion.ASCEND)
						.color(Color.FROST)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(14)
								.speed(0.20F, 0.45F))
		);

		var tranceImpact = new Spell.Impact();
		tranceImpact.action = new Spell.Impact.Action();
		tranceImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		tranceImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		tranceImpact.action.status_effect.effect_id = effect.id.toString();
		tranceImpact.action.status_effect.duration = MOON_STONE_OF_WITCHER_DURATION;
		tranceImpact.action.status_effect.show_particles = true;

		spell.impacts = List.of(tranceImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createPoisonOfRogueAmbush() {
		var id = MoreRpgItem.id("poison_of_rogue_ambush");
		var effect = ModEffects.ROGUE_ASSASSINATE;

		var titleEn = "Shadow Ambush";
		var descriptionEn = "Use: Teleports behind the target, inflicts Armor Shred (-30%% Armor) for {effect_duration} seconds, and grants 100%% Critical Chance for your next 2 normal attacks within 5 seconds.";

		var titleVi = "Ám Ảnh Tập Kích";
		var descriptionVi = "Kích hoạt: Dịch chuyển ra sau lưng mục tiêu, gây Phá Giáp (-30%% Giáp) trong {effect_duration} giây và tăng 100%% tỷ lệ chí mạng cho 2 đòn đánh thường tiếp theo (hết 5 giây sẽ mất).";

		var spell = activeRelicSpellBase();
		spell.school = SpellSchools.GENERIC;
		configureCustomDelivery(spell, POISON_OF_ROGUE_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(MRPGLibSounds.STEALTH_VANISH.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(SpellEngineParticles.smoke_medium)
						.batch(b -> b.shape(ParticleGroup.Shape.SPHERE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(12)
								.speed(0.20F, 0.40F))
		);

		var ambushImpact = new Spell.Impact();
		ambushImpact.action = new Spell.Impact.Action();
		ambushImpact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		ambushImpact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		ambushImpact.action.status_effect.effect_id = effect.id.toString();
		ambushImpact.action.status_effect.duration = POISON_OF_ROGUE_DURATION;
		ambushImpact.action.status_effect.show_particles = true;

		spell.impacts = List.of(ambushImpact);
		configureCooldown(spell, RELIC_DEFAULT_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createBannerOfCommandRally() {
		var id = MoreRpgItem.id("banner_of_command_rally");

		var titleEn = "Commanding Rally";
		var descriptionEn = "Use: Summons 3 empowered Zombies (3x Health, 10 Attack Damage, 10 Spell Power, 5 Suppression) for 15 seconds to attack hostile mobs and prioritize targets you attack.";

		var titleVi = "Hiệu Triệu Quân Đoàn";
		var descriptionVi = "Kích hoạt: Triệu hồi 3 Zombie cường hóa (x3 Máu, 10 Sát thương, 10 Sức mạnh phép, 5 Kháng phép) trong 15 giây để tấn công quái thù địch và ưu tiên mục tiêu bạn đánh.";

		var spell = activeRelicSpellBase();
		spell.tier = 3;
		spell.school = SpellSchools.GENERIC;
		configureCustomDelivery(spell, BANNER_OF_COMMAND_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:one_handed_area_release");
		spell.release.sound = Sound.withVolume(SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON.getId(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(SpellEngineParticles.flame_medium_a)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(18)
								.speed(0.15F, 0.35F))
		);

		spell.impacts = List.of();
		configureCooldown(spell, BANNER_OF_COMMAND_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createShadowCloakRecall() {
		var id = MoreRpgItem.id("shadow_cloak_recall");

		var titleEn = "Shadow Recall";
		var descriptionEn = "Use: Leaves a shadowy remnant at your current location and teleports you back to it after 6 seconds.";

		var titleVi = "Tàn Ảnh Quy Vị";
		var descriptionVi = "Kích hoạt: Để lại một bóng tàn ảnh tại vị trí hiện tại, sau 6 giây tự động dịch chuyển bạn quay về vị trí đó.";

		var spell = activeRelicSpellBase();
		spell.tier = 3;
		spell.school = SpellSchools.GENERIC;
		configureCustomDelivery(spell, SHADOW_CLOAK_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:one_handed_area_release");
		spell.release.sound = Sound.withVolume(MRPGLibSounds.STEALTH_VANISH.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(SpellEngineParticles.smoke_medium)
						.batch(b -> b.shape(ParticleGroup.Shape.SPHERE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(16)
								.speed(0.15F, 0.30F))
		);

		spell.impacts = List.of();
		configureCooldown(spell, SHADOW_CLOAK_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createMagicianCloakSurge() {
		var id = MoreRpgItem.id("magician_cloak_surge");
		var effect = ModEffects.MAGICIAN_CLOAK_HASTE;

		var titleEn = "Arcane Alacrity";
		var descriptionEn = "Use: Increases Spell Haste by 15%% for {effect_duration} seconds.";

		var titleVi = "Bí Thuật Gia Tốc";
		var descriptionVi = "Kích hoạt: Tăng 15%% tốc độ thi triển phép (Spell Haste) trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.tier = 4;
		spell.school = SpellSchools.ARCANE;
		configureCustomDelivery(spell, MAGICIAN_CLOAK_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:one_handed_area_release");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_ARCANE_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_arcane, ParticleGroup.Motion.ASCEND)
						.color(Color.ARCANE)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.3F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(16)
								.speed(0.20F, 0.40F))
		);

		var impact = new Spell.Impact();
		impact.action = new Spell.Impact.Action();
		impact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		impact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		impact.action.status_effect.effect_id = effect.id.toString();
		impact.action.status_effect.duration = 8.0F;
		impact.action.status_effect.show_particles = true;

		spell.impacts = List.of(impact);
		configureCooldown(spell, MAGICIAN_CLOAK_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createZephyrCloakGust() {
		var id = MoreRpgItem.id("zephyr_cloak_gust");
		var effect = ModEffects.ZEPHYR_EVASION;

		var titleEn = "Zephyr Backstep";
		var descriptionEn = "Use: Dashes 6 blocks backward from your look direction and increases Evasion Chance by 20%% for {effect_duration} seconds.";

		var titleVi = "Nghịch Phong Phi Vũ";
		var descriptionVi = "Kích hoạt: Lướt ngược 6 block so với hướng nhìn và tăng 20%% tỷ lệ né (Evasion) trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.tier = 4;
		spell.school = MoreSpellSchools.AIR;
		configureCustomDelivery(spell, ZEPHYR_CLOAK_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:one_handed_area_release");
		spell.release.sound = Sound.withVolume(MRPGLibSounds.AIR_EXPLOSION.id(), 0.85F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(MoreSpellParticles.GUST)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(16)
								.speed(0.25F, 0.50F))
		);

		var impact = new Spell.Impact();
		impact.action = new Spell.Impact.Action();
		impact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		impact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		impact.action.status_effect.effect_id = effect.id.toString();
		impact.action.status_effect.duration = 4.0F;
		impact.action.status_effect.show_particles = true;

		spell.impacts = List.of(impact);
		configureCooldown(spell, ZEPHYR_CLOAK_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createWoodenBackShieldBrace() {
		var id = MoreRpgItem.id("wooden_back_shield_brace");
		var effect = ModEffects.WOODEN_SHIELD_BRACE;

		var titleEn = "Wooden Brace";
		var descriptionEn = "Use: Reduces incoming damage taken by 15%% for {effect_duration} seconds.";

		var titleVi = "Thủ Thế Kiên Định";
		var descriptionVi = "Kích hoạt: Giảm 15%% sát thương nhận vào trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.tier = 3;
		spell.school = SpellSchools.GENERIC;
		configureCustomDelivery(spell, WOODEN_BACK_SHIELD_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:one_handed_area_release");
		spell.release.sound = Sound.withVolume(SoundEvents.ITEM_SHIELD_BLOCK.getId(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(MoreSpellParticles.STONE_PARTICLE)
						.batch(b -> b.shape(ParticleGroup.Shape.SPHERE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(10)
								.speed(0.10F, 0.22F))
		);

		var impact = new Spell.Impact();
		impact.action = new Spell.Impact.Action();
		impact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		impact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		impact.action.status_effect.effect_id = effect.id.toString();
		impact.action.status_effect.duration = 5.0F;
		impact.action.status_effect.show_particles = true;

		spell.impacts = List.of(impact);
		configureCooldown(spell, WOODEN_BACK_SHIELD_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createShieldOfTheLostWard() {
		var id = MoreRpgItem.id("shield_of_the_lost_ward");
		var effect = ModEffects.LOST_SHIELD_WARD;

		var titleEn = "Ward of the Lost";
		var descriptionEn = "Passive: Enemies hitting you lose 30%% Attack Speed. Use: For {effect_duration} seconds, enemies that attack you are slowed by 20%% for 4 seconds.";

		var titleVi = "Hàn Khiên Phản Chấn";
		var descriptionVi = "Nội tại: Kẻ ra đòn vào bạn mất 30%% tốc độ đánh. Kích hoạt: Trong {effect_duration} giây, làm chậm kẻ địch ra đòn vào bạn 20%% trong 4 giây.";

		var spell = activeRelicSpellBase();
		spell.tier = 4;
		spell.school = SpellSchools.FROST;
		configureCustomDelivery(spell, SHIELD_OF_THE_LOST_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:one_handed_area_release");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_FROST_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_frost, ParticleGroup.Motion.DECELERATE)
						.color(Color.FROST)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.CENTER)
								.count(16)
								.speed(0.20F, 0.40F))
		);

		var impact = new Spell.Impact();
		impact.action = new Spell.Impact.Action();
		impact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		impact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		impact.action.status_effect.effect_id = effect.id.toString();
		impact.action.status_effect.duration = 8.0F;
		impact.action.status_effect.show_particles = true;

		spell.impacts = List.of(impact);
		configureCooldown(spell, SHIELD_OF_THE_LOST_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createDemonicMaskHunt() {
		var id = MoreRpgItem.id("demonic_mask_hunt");
		var effect = ModEffects.DEMONIC_MASK_FRENZY;

		var titleEn = "Demonic Pursuit";
		var descriptionEn = "Use: Increases movement speed by 20%%, reduces damage taken by 10%%, and causes your attacks to inflict Incinerate (-40%% healing received for 4 seconds) for {effect_duration} seconds.";

		var titleVi = "Ác Quỷ Truy Sát";
		var descriptionVi = "Kích hoạt: Tăng 20%% tốc chạy, giảm 10%% sát thương nhận vào và đòn đánh gây hiệu ứng Tróc Nã (giảm 40%% khả năng hồi phục của mục tiêu trong 4 giây) trong {effect_duration} giây.";

		var spell = activeRelicSpellBase();
		spell.tier = 4;
		spell.school = SpellSchools.GENERIC;
		configureCustomDelivery(spell, DEMONIC_MASK_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:one_handed_area_release");
		spell.release.sound = Sound.withVolume(SoundEvents.ENTITY_WITHER_AMBIENT.getId(), 0.9F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.of(SpellEngineParticles.flame_medium_a)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.3F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(16)
								.speed(0.20F, 0.40F))
		);

		var impact = new Spell.Impact();
		impact.action = new Spell.Impact.Action();
		impact.action.type = Spell.Impact.Action.Type.STATUS_EFFECT;
		impact.action.status_effect = new Spell.Impact.Action.StatusEffect();
		impact.action.status_effect.effect_id = effect.id.toString();
		impact.action.status_effect.duration = 6.0F;
		impact.action.status_effect.show_particles = true;

		spell.impacts = List.of(impact);
		configureCooldown(spell, DEMONIC_MASK_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static Entry createFlowerWidgetCleanse() {
		var id = MoreRpgItem.id("flower_widget_cleanse");

		var titleEn = "Blossoming Purification";
		var descriptionEn = "Use: Cleanses all harmful effects from you and nearby allies within a 4x4 radius and heals for {heal}.";

		var titleVi = "Tịnh Hóa Bách Hoa";
		var descriptionVi = "Kích hoạt: Giải trừ toàn bộ hiệu ứng bất lợi cho bản thân và đồng minh xung quanh phạm vi 4x4, đồng thời hồi {heal} máu.";

		var spell = activeRelicSpellBase();
		spell.tier = 4;
		spell.school = SpellSchools.HEALING;
		configureCustomDelivery(spell, FLOWER_WIDGET_HANDLER);

		spell.release.animation = PlayerAnimation.of("spell_engine:dual_handed_weapon_charge");
		spell.release.sound = Sound.withVolume(SpellEngineSounds.GENERIC_HEALING_RELEASE.id(), 1.0F);
		spell.release.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_heal, ParticleGroup.Motion.ASCEND)
						.color(Color.HOLY)
						.batch(b -> b.shape(ParticleGroup.Shape.CIRCLE)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(20)
								.speed(0.30F, 0.60F))
		);

		var healImpact = new Spell.Impact();
		healImpact.school = SpellSchools.HEALING;
		healImpact.action = new Spell.Impact.Action();
		healImpact.action.type = Spell.Impact.Action.Type.HEAL;
		healImpact.action.heal = new Spell.Impact.Action.Heal();
		healImpact.action.heal.spell_power_coefficient = FLOWER_WIDGET_HEAL_COEFFICIENT;
		healImpact.sound = new Sound(SpellEngineSounds.GENERIC_HEALING_IMPACT_1.id());
		healImpact.visuals = Fx.Visuals.of(
				ParticleGroupBuilder.magic(SpellEngineParticles.magic_heal, ParticleGroup.Motion.ASCEND)
						.color(Color.HOLY)
						.batch(b -> b.shape(ParticleGroup.Shape.PIPE)
								.widthFactor(1.2F)
								.verticalOrigin(ParticleGroupBuilder.Batches.FEET)
								.count(8)
								.speed(0.15F, 0.30F))
		);

		spell.impacts = List.of(healImpact);
		configureCooldown(spell, FLOWER_WIDGET_COOLDOWN);

		return new Entry(id, spell, titleEn, descriptionEn, titleVi, descriptionVi);
	}

	private static boolean isHarmfulTargetAllowed(LivingEntity caster, LivingEntity target) {
		if (target == caster || !target.isAlive() || !target.isAttackable()) {
			return false;
		}
		return EntityRelations.actionAllowed(
				SpellTarget.FocusMode.AREA,
				SpellTarget.Intent.HARMFUL,
				caster,
				target
		);
	}

	private static Set<LivingEntity> collectAreaTargets(World world, LivingEntity caster, double radiusXZ, double radiusY) {
		Box areaBox = caster.getBoundingBox().expand(radiusXZ, radiusY, radiusXZ);
		List<Entity> rawEntities = world.getOtherEntities(caster, areaBox, entity -> !entity.isSpectator());
		Set<LivingEntity> validTargets = new LinkedHashSet<>();
		for (Entity raw : rawEntities) {
			Entity resolved = MultipartEntityCompat.coalesce(raw);
			if (resolved instanceof LivingEntity living && isHarmfulTargetAllowed(caster, living)) {
				validTargets.add(living);
			}
		}
		return validTargets;
	}

	public static Set<LivingEntity> collectHelpfulTargets(World world, LivingEntity caster, double radiusXZ, double radiusY) {
		Set<LivingEntity> helpfulTargets = new LinkedHashSet<>();
		if (caster.isAlive()) {
			helpfulTargets.add(caster);
		}
		Box areaBox = caster.getBoundingBox().expand(radiusXZ, radiusY, radiusXZ);
		List<Entity> rawEntities = world.getOtherEntities(caster, areaBox, entity -> !entity.isSpectator());
		for (Entity raw : rawEntities) {
			Entity resolved = MultipartEntityCompat.coalesce(raw);
			if (resolved instanceof LivingEntity living && living.isAlive()) {
				boolean isOwnedPet = living instanceof Tameable tameable
						&& caster.getUuid().equals(tameable.getOwnerUuid());
				if (isOwnedPet) {
					helpfulTargets.add(living);
					continue;
				}
				boolean isPlayerOrPlayerPet = living instanceof PlayerEntity
						|| (living instanceof Tameable tameable && tameable.getOwnerUuid() != null);
				if (isPlayerOrPlayerPet && EntityRelations.actionAllowed(
						SpellTarget.FocusMode.AREA,
						SpellTarget.Intent.HELPFUL,
						caster,
						living
				)) {
					helpfulTargets.add(living);
				}
			}
		}
		return helpfulTargets;
	}

	private static void applyAreaImpacts(
			World world,
			LivingEntity caster,
			Collection<LivingEntity> targets,
			RegistryEntry<Spell> spellEntry,
			SpellExecution.ImpactContext context
	) {
		applyAreaImpacts(world, caster, targets, spellEntry, context, spellEntry.value().impacts);
	}

	private static void applyAreaImpacts(
			World world,
			LivingEntity caster,
			Collection<LivingEntity> targets,
			RegistryEntry<Spell> spellEntry,
			SpellExecution.ImpactContext context,
			List<Spell.Impact> impacts
	) {
		var spell = spellEntry.value();
		if (impacts == null || impacts.isEmpty() || targets.isEmpty()) {
			return;
		}

		SpellExecution.ImpactContext resolvedContext = context;
		if (resolvedContext.power() == null && spell.school != null) {
			resolvedContext = resolvedContext.power(SpellPower.getSpellPower(spell.school, caster));
		}
		SpellExecution.ImpactContext areaBaseContext = resolvedContext.target(SpellTarget.FocusMode.AREA);
		Vec3d casterCenter = caster.getPos().add(0.0, caster.getHeight() * 0.5, 0.0);

		for (LivingEntity target : targets) {
			Vec3d targetPos = target.getPos().add(0.0, target.getHeight() * 0.5, 0.0).lerp(casterCenter, 0.01F);
			SpellImpacts.performImpacts(
					world,
					caster,
					target,
					target,
					spellEntry,
					impacts,
					areaBaseContext.position(targetPos),
					false,
					null
			);
		}
	}

	/**
	 * Registers server/common custom spell delivery handlers.
	 */
	public static void registerHandlers() {
		SpellHandlers.registerCustomDelivery(FROST_BOX_8X8X2_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			double radiusXZ = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.frost_relic_horizontal_radius);
			double radiusY = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.frost_relic_vertical_radius);
			Set<LivingEntity> validTargets = collectAreaTargets(world, caster, radiusXZ, radiusY);
			applyAreaImpacts(world, caster, validTargets, spellEntry, context);
			return true;
		});

		SpellHandlers.registerCustomDelivery(FLAME_BOX_8X8X2_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			double radiusXZ = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.flame_relic_horizontal_radius);
			double radiusY = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.flame_relic_vertical_radius);
			Set<LivingEntity> validTargets = collectAreaTargets(world, caster, radiusXZ, radiusY);
			applyAreaImpacts(world, caster, validTargets, spellEntry, context);
			return true;
		});

		SpellHandlers.registerCustomDelivery(ARCANA_NEAREST_TARGETS_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			double radiusXZ = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.arcana_relic_horizontal_radius);
			double radiusY = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.arcana_relic_vertical_radius);
			int maxTargets = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.arcana_relic_max_targets);

			List<LivingEntity> nearestTargets = collectAreaTargets(world, caster, radiusXZ, radiusY).stream()
					.sorted(Comparator.comparingDouble(caster::squaredDistanceTo))
					.limit(maxTargets)
					.toList();

			applyAreaImpacts(world, caster, nearestTargets, spellEntry, context);
			return true;
		});

		SpellHandlers.registerCustomDelivery(EARTH_BOX_8X8X2_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			double radiusXZ = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.earth_relic_horizontal_radius);
			double radiusY = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.earth_relic_vertical_radius);
			Set<LivingEntity> validTargets = collectAreaTargets(world, caster, radiusXZ, radiusY);
			applyAreaImpacts(world, caster, validTargets, spellEntry, context);

			float configuredDuration = (float) MoreRpgItem.TWEAKS_CONFIG.value.earth_relic_soften_duration_seconds;
			if (configuredDuration != EARTH_RELIC_SOFTEN_DURATION && ModEffects.SOFTEN.entry != null) {
				for (LivingEntity target : validTargets) {
					target.removeStatusEffect(ModEffects.SOFTEN.entry);
					if (configuredDuration > 0.0F) {
						ModEffects.applySoften(target, caster, configuredDuration);
					}
				}
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(WATER_BOX_4X4X2_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			double radiusXZ = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.water_relic_horizontal_radius);
			double radiusY = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.water_relic_vertical_radius);
			double knockbackStrength = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.water_relic_knockback_strength);

			Set<LivingEntity> validTargets = collectAreaTargets(world, caster, radiusXZ, radiusY);
			applyAreaImpacts(world, caster, validTargets, spellEntry, context);

			float configuredDuration = (float) MoreRpgItem.TWEAKS_CONFIG.value.water_relic_weakness_duration_seconds;
			for (LivingEntity target : validTargets) {
				if (knockbackStrength > 0.0) {
					double dx = caster.getX() - target.getX();
					double dz = caster.getZ() - target.getZ();
					if (dx * dx + dz * dz < 1.0E-4) {
						dx = -Math.sin(Math.toRadians(caster.getYaw()));
						dz = Math.cos(Math.toRadians(caster.getYaw()));
					}
					target.takeKnockback(knockbackStrength, dx, dz);
					target.velocityModified = true;
				}
				if (configuredDuration != WATER_RELIC_WEAKNESS_DURATION && ModEffects.WATER_RELIC_WEAKNESS.entry != null) {
					target.removeStatusEffect(ModEffects.WATER_RELIC_WEAKNESS.entry);
					if (configuredDuration > 0.0F) {
						ModEffects.applyWaterWeakness(target, caster, configuredDuration);
					}
				}
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(AIR_BOX_8X8X2_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			double radiusXZ = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.air_relic_horizontal_radius);
			double radiusY = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.air_relic_vertical_radius);
			double launchVelocity = Math.max(0.1, MoreRpgItem.TWEAKS_CONFIG.value.air_relic_launch_velocity);
			int delayTicks = Math.max(1, (int) Math.round(MoreRpgItem.TWEAKS_CONFIG.value.air_relic_explosion_delay_seconds * 20.0));
			double explosionRadius = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.air_relic_explosion_radius);
			double powerCoefficient = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.air_relic_explosion_power_coefficient);

			Set<LivingEntity> validTargets = collectAreaTargets(world, caster, radiusXZ, radiusY);
			double airPower = SpellPower.getSpellPower(MoreSpellSchools.AIR, caster).randomValue();
			float explosionDamage = (float) (airPower * powerCoefficient);

			for (LivingEntity target : validTargets) {
				Vec3d velocity = target.getVelocity();
				target.setVelocity(velocity.x, Math.max(velocity.y, launchVelocity), velocity.z);
				target.fallDistance = 0.0F;
				target.velocityModified = true;

				if (!world.isClient()) {
					PENDING_AIR_EXPLOSIONS.add(new PendingAirExplosion(
							world.getRegistryKey(),
							caster.getUuid(),
							target.getUuid(),
							target.getPos().add(0.0, target.getHeight() * 0.5, 0.0),
							delayTicks,
							explosionDamage,
							explosionRadius
					));
				}
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(HOLY_BOX_8X8X2_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			double radiusXZ = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.holy_relic_horizontal_radius);
			double radiusY = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.holy_relic_vertical_radius);

			var impacts = spellEntry.value().impacts;
			if (impacts == null || impacts.isEmpty()) {
				return true;
			}

			List<Spell.Impact> healImpacts = new ArrayList<>();
			List<Spell.Impact> damageImpacts = new ArrayList<>();
			for (var impact : impacts) {
				if (impact.action != null && impact.action.type == Spell.Impact.Action.Type.HEAL) {
					healImpacts.add(impact);
				} else if (impact.action != null && impact.action.type == Spell.Impact.Action.Type.DAMAGE) {
					damageImpacts.add(impact);
				}
			}

			Set<LivingEntity> helpfulTargets = collectHelpfulTargets(world, caster, radiusXZ, radiusY);
			applyAreaImpacts(world, caster, helpfulTargets, spellEntry, context, healImpacts);

			Set<LivingEntity> hostileTargets = collectAreaTargets(world, caster, radiusXZ, radiusY);
			applyAreaImpacts(world, caster, hostileTargets, spellEntry, context, damageImpacts);
			return true;
		});

		SpellHandlers.registerCustomDelivery(HEART_OF_COURAGE_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			double radiusXZ = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.heart_of_courage_horizontal_radius);
			double radiusY = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.heart_of_courage_vertical_radius);
			int maxStacks = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.heart_of_courage_max_stacks);
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.heart_of_courage_duration_seconds);

			Set<LivingEntity> nearbyEnemies = collectAreaTargets(world, caster, radiusXZ, radiusY);
			int stacks = Math.min(maxStacks, nearbyEnemies.size());
			if (stacks > 0 && durationSeconds > 0.0F) {
				ModEffects.applyCourage(caster, caster, durationSeconds, stacks);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(HEART_OF_WARRIOR_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.heart_of_warrior_duration_seconds);
			if (durationSeconds > 0.0F) {
				ModEffects.applyWarriorLifesteal(caster, caster, durationSeconds);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(HEART_OF_BERSERKER_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float healthCostPercent = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.heart_of_berserker_health_cost_percent);
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.heart_of_berserker_duration_seconds);

			if (!world.isClient() && healthCostPercent > 0.0F && caster.isAlive()) {
				float currentHealth = caster.getHealth();
				float healthCost = currentHealth * healthCostPercent;
				if (healthCost > 0.0F) {
					caster.setHealth(Math.max(1.0F, currentHealth - healthCost));
					caster.animateDamage(0.0F);
					world.playSound(
							null,
							caster.getX(),
							caster.getY(),
							caster.getZ(),
							SoundEvents.ENTITY_PLAYER_HURT,
							SoundCategory.PLAYERS,
							0.8F,
							1.0F
					);
				}
			}

			if (durationSeconds > 0.0F) {
				ModEffects.applyBerserkerRage(caster, caster, durationSeconds);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(CHARM_OF_ARCHER_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.glove_of_archer_duration_seconds);
			float rollDurationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.glove_of_archer_roll_buff_duration_seconds);
			if (durationSeconds > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.ARCHER_GLOVE_BUFF, caster, caster, durationSeconds);
			}
			if (rollDurationSeconds > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.ARCHER_ROLL_BOOST, caster, caster, rollDurationSeconds);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(MEDAL_OF_WAR_ARCHER_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.medal_of_war_archer_duration_seconds);
			float healPercent = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.medal_of_war_archer_heal_max_health_percent);
			if (!world.isClient() && healPercent > 0.0F && caster.isAlive()) {
				caster.heal(caster.getMaxHealth() * healPercent);
			}
			if (durationSeconds > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.WAR_ARCHER_VALOR, caster, caster, durationSeconds);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(OCULAR_OF_DEADEYE_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.ocular_of_deadeye_duration_seconds);
			if (durationSeconds > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.DEADEYE_SIGHT, caster, caster, durationSeconds);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(TUNDRA_RELIC_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float frostDuration = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.tundra_relic_frost_power_duration_seconds);
			float arrowDuration = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.tundra_relic_arrow_buff_duration_seconds);
			if (frostDuration > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.TUNDRA_FROST_POWER, caster, caster, frostDuration);
			}
			if (arrowDuration > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.TUNDRA_FROST_ARROWS, caster, caster, arrowDuration);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(MUSICAL_NOTE_OF_BARD_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			double radiusXZ = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.musical_note_of_bard_horizontal_radius);
			double radiusY = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.musical_note_of_bard_vertical_radius);
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.musical_note_of_bard_duration_seconds);

			if (durationSeconds > 0.0F) {
				Set<LivingEntity> allies = collectHelpfulTargets(world, caster, radiusXZ, radiusY);
				for (LivingEntity ally : allies) {
					ModEffects.applyBeneficialEffect(ModEffects.BARD_ANTHEM, ally, caster, durationSeconds);
				}
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(CERTIFICATE_OF_FORCE_MASTER_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.certificate_of_force_master_duration_seconds);
			if (durationSeconds > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.FORCE_MASTER_FOCUS, caster, caster, durationSeconds);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(MOON_STONE_OF_WITCHER_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.moon_stone_of_witcher_duration_seconds);
			if (durationSeconds > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.WITCHER_MOON_TRANCE, caster, caster, durationSeconds);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(POISON_OF_ROGUE_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.poison_of_rogue_duration_seconds);
			double range = Math.max(2.0, MoreRpgItem.TWEAKS_CONFIG.value.poison_of_rogue_teleport_range);
			int critAttacks = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.poison_of_rogue_crit_attacks);

			Entity rayTarget = TargetHelper.targetFromRaycast(
					caster,
					(float) range,
					e -> e instanceof LivingEntity living && isHarmfulTargetAllowed(caster, living)
			);
			LivingEntity target = rayTarget instanceof LivingEntity living ? living : null;
			if (target == null) {
				target = collectAreaTargets(world, caster, 8.0, 2.5).stream()
						.min(Comparator.comparingDouble(caster::squaredDistanceTo))
						.orElse(null);
			}

			if (!world.isClient() && target != null) {
				Vec3d facingXZ = Vec3d.fromPolar(0.0F, target.getYaw()).normalize();
				Vec3d rawBehind = target.getPos().subtract(facingXZ.multiply(1.5));
				Vec3d dest = TargetHelper.findSolidBlockBelow(caster, rawBehind, world, 2.0F);
				if (dest == null) {
					dest = target.getPos();
				}
				caster.requestTeleport(dest.x, dest.y, dest.z);
				double dx = target.getX() - dest.x;
				double dz = target.getZ() - dest.z;
				float yawToTarget = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
				caster.setYaw(yawToTarget);
				caster.setHeadYaw(yawToTarget);

				if (durationSeconds > 0.0F) {
					ModEffects.applyArmorShred(target, caster, durationSeconds);
				}
			}

			if (durationSeconds > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.ROGUE_ASSASSINATE, caster, caster, durationSeconds);
				ROGUE_CRIT_STACKS_LEFT.put(caster.getUuid(), critAttacks);
			}
			return true;
		});

		if (!serverTickRegistered) {
			serverTickRegistered = true;
			ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, entity, killedEntity) -> {
				if (entity instanceof LivingEntity killer && killedEntity instanceof LivingEntity killed) {
					ModEffects.onMobKilledWithEssenceReaver(killer, killed);
				}
			});
			CombatEvents.PLAYER_SHIELD_BLOCK.register(args -> {
				if (args != null && args.player() != null) {
					ModEffects.onPlayerShieldBlock(args.player(), args.source());
				}
			});
			ServerTickEvents.END_SERVER_TICK.register(server -> {
				ModEffects.tickServerWeaponPassives(server);
				if (!PENDING_ROLL_BUFF_REMOVALS.isEmpty() && ModEffects.ARCHER_ROLL_BOOST.entry != null) {
					var rollIter = PENDING_ROLL_BUFF_REMOVALS.entrySet().iterator();
					while (rollIter.hasNext()) {
						var entry = rollIter.next();
						int remaining = entry.getValue() - 1;
						if (remaining > 0) {
							entry.setValue(remaining);
							continue;
						}
						rollIter.remove();
						var player = server.getPlayerManager().getPlayer(entry.getKey());
						if (player != null) {
							player.removeStatusEffect(ModEffects.ARCHER_ROLL_BOOST.entry);
						}
					}
				}

				if (!TUNDRA_FROST_ARROW_EXPIRY.isEmpty() && ++tundraPruneTick >= 100L) {
					tundraPruneTick = 0L;
					long overworldTime = server.getOverworld().getTime();
					TUNDRA_FROST_ARROW_EXPIRY.values().removeIf(expiry -> overworldTime > expiry);
				}

				if (!PENDING_AIR_EXPLOSIONS.isEmpty()) {
					Iterator<PendingAirExplosion> iterator = PENDING_AIR_EXPLOSIONS.iterator();
					while (iterator.hasNext()) {
						PendingAirExplosion pending = iterator.next();
						ServerWorld world = server.getWorld(pending.worldKey);
						if (world == null) {
							iterator.remove();
							continue;
						}
						Entity trackedTarget = world.getEntity(pending.targetId);
						if (trackedTarget != null && trackedTarget.isAlive()) {
							pending.fallbackPos = trackedTarget.getPos().add(0.0, trackedTarget.getHeight() * 0.5, 0.0);
						}
						pending.ticksRemaining--;
						if (pending.ticksRemaining > 0) {
							continue;
						}
						iterator.remove();

						Vec3d center = pending.fallbackPos;
						Entity casterEntity = world.getEntity(pending.casterId);
						LivingEntity caster = casterEntity instanceof LivingEntity livingCaster ? livingCaster : null;

						world.playSound(
								null,
								center.x,
								center.y,
								center.z,
								MRPGLibSounds.AIR_EXPLOSION.soundEvent(),
								SoundCategory.PLAYERS,
								0.85F,
								1.0F
						);
						world.spawnParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z, 1, 0.0, 0.0, 0.0, 0.0);
						world.spawnParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 8, 0.4, 0.3, 0.4, 0.08);

						if (pending.damage <= 0.0F) {
							continue;
						}
						Box explosionBox = new Box(
								center.x - pending.explosionRadius,
								center.y - pending.explosionRadius,
								center.z - pending.explosionRadius,
								center.x + pending.explosionRadius,
								center.y + pending.explosionRadius,
								center.z + pending.explosionRadius
						);
						List<Entity> nearby = world.getOtherEntities(caster, explosionBox, e -> !e.isSpectator());
						Set<LivingEntity> hitTargets = new LinkedHashSet<>();
						for (Entity raw : nearby) {
							Entity resolved = MultipartEntityCompat.coalesce(raw);
							if (resolved instanceof LivingEntity living) {
								if (caster != null) {
									if (isHarmfulTargetAllowed(caster, living)) {
										hitTargets.add(living);
									}
								} else if (living.isAlive() && living.isAttackable()) {
									hitTargets.add(living);
								}
							}
						}
						var damageSource = caster != null
								? world.getDamageSources().indirectMagic(caster, caster)
								: world.getDamageSources().magic();
						for (LivingEntity hitTarget : hitTargets) {
							hitTarget.damage(damageSource, pending.damage);
						}
					}
				}

				Iterator<CommandedZombie> zombieIt = COMMANDED_ZOMBIES.iterator();
				while (zombieIt.hasNext()) {
					CommandedZombie summoned = zombieIt.next();
					ServerWorld world = server.getWorld(summoned.worldKey);
					if (world == null) {
						COMMANDED_ZOMBIE_OWNERS.remove(summoned.zombieId);
						zombieIt.remove();
						continue;
					}
					Entity entity = world.getEntity(summoned.zombieId);
					if (entity == null) {
						if (world.getTime() >= summoned.despawnTick + 1200L) {
							COMMANDED_ZOMBIE_OWNERS.remove(summoned.zombieId);
							zombieIt.remove();
						}
						continue;
					}
					if (!(entity instanceof ZombieEntity zombie) || zombie.isRemoved() || !zombie.isAlive()) {
						COMMANDED_ZOMBIE_OWNERS.remove(summoned.zombieId);
						zombieIt.remove();
						continue;
					}
					if (world.getTime() >= summoned.despawnTick) {
						world.spawnParticles(
								ParticleTypes.SMOKE,
								zombie.getX(),
								zombie.getY() + zombie.getHeight() * 0.5,
								zombie.getZ(),
								10,
								0.3,
								0.4,
								0.3,
								0.03
						);
						zombie.discard();
						COMMANDED_ZOMBIE_OWNERS.remove(summoned.zombieId);
						zombieIt.remove();
					}
				}

				if (!PENDING_SHADOW_RECALLS.isEmpty()) {
					Iterator<PendingShadowRecall> recallIt = PENDING_SHADOW_RECALLS.iterator();
					while (recallIt.hasNext()) {
						PendingShadowRecall recall = recallIt.next();
						ServerWorld world = server.getWorld(recall.worldKey);
						if (world == null) {
							recallIt.remove();
							continue;
						}
						recall.ticksRemaining--;
						if (recall.ticksRemaining > 0) {
							if (recall.ticksRemaining % 2 == 0) {
								Vec3d p = recall.originPos;
								world.spawnParticles(ParticleTypes.SQUID_INK, p.x, p.y + 0.5, p.z, 2, 0.16, 0.25, 0.16, 0.0);
								world.spawnParticles(ParticleTypes.SQUID_INK, p.x, p.y + 1.1, p.z, 3, 0.20, 0.22, 0.20, 0.0);
								world.spawnParticles(ParticleTypes.SQUID_INK, p.x, p.y + 1.6, p.z, 2, 0.12, 0.12, 0.12, 0.0);
								world.spawnParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y + 0.9, p.z, 3, 0.22, 0.45, 0.22, 0.02);
							}
							continue;
						}
						recallIt.remove();
						ServerPlayerEntity player = server.getPlayerManager().getPlayer(recall.casterId);
						if (player != null && player.isAlive() && player.getWorld() == world) {
							world.spawnParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 0.9, player.getZ(), 10, 0.3, 0.4, 0.3, 0.04);
							player.fallDistance = 0.0F;
							player.requestTeleport(recall.originPos.x, recall.originPos.y, recall.originPos.z);
							player.setYaw(recall.originYaw);
							player.setHeadYaw(recall.originYaw);
							world.spawnParticles(ParticleTypes.PORTAL, recall.originPos.x, recall.originPos.y + 0.9, recall.originPos.z, 20, 0.35, 0.5, 0.35, 0.15);
							world.playSound(
									null,
									recall.originPos.x,
									recall.originPos.y,
									recall.originPos.z,
									SoundEvents.ENTITY_ENDERMAN_TELEPORT,
									SoundCategory.PLAYERS,
									0.9F,
									1.1F
							);
						}
					}
				}
			});
		}

		SpellHandlers.registerCustomDelivery(BANNER_OF_COMMAND_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			if (world.isClient() || !(world instanceof ServerWorld serverWorld)) {
				return true;
			}
			int count = Math.max(1, MoreRpgItem.TWEAKS_CONFIG.value.banner_of_command_summon_count);
			int durationTicks = Math.max(20, (int) Math.round(MoreRpgItem.TWEAKS_CONFIG.value.banner_of_command_duration_seconds * 20.0));
			double healthMultiplier = Math.max(1.0, MoreRpgItem.TWEAKS_CONFIG.value.banner_of_command_health_multiplier);
			double attackDamage = Math.max(1.0, MoreRpgItem.TWEAKS_CONFIG.value.banner_of_command_attack_damage);
			double spellPower = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.banner_of_command_spell_power);
			double suppressionRating = Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.banner_of_command_suppression_rating);
			long despawnTick = serverWorld.getTime() + durationTicks;

			for (int i = 0; i < count; i++) {
				ZombieEntity zombie = EntityType.ZOMBIE.create(serverWorld);
				if (zombie == null) {
					continue;
				}
				double angle = (2.0 * Math.PI * i) / count;
				double spawnX = caster.getX() + Math.cos(angle) * 1.8;
				double spawnZ = caster.getZ() + Math.sin(angle) * 1.8;
				zombie.refreshPositionAndAngles(spawnX, caster.getY(), spawnZ, caster.getYaw(), 0.0F);
				zombie.setBaby(false);
				zombie.disableExperienceDropping();
				zombie.addCommandTag(BANNER_SUMMON_TAG);
				zombie.addCommandTag(BANNER_DESPAWN_PREFIX + despawnTick);
				zombie.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, durationTicks + 20, 0, true, false, false));

				var healthAttr = zombie.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
				if (healthAttr != null && healthMultiplier > 1.0) {
					healthAttr.addPersistentModifier(new EntityAttributeModifier(
							MoreRpgItem.id("banner_health_mult"),
							healthMultiplier - 1.0,
							EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
					));
					zombie.setHealth(zombie.getMaxHealth());
				}

				var damageAttr = zombie.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
				if (damageAttr != null) {
					damageAttr.setBaseValue(attackDamage);
				}

				var spellPowerAttr = zombie.getAttributeInstance(SpellSchools.GENERIC.getAttributeEntry());
				if (spellPowerAttr != null && spellPower > 0.0) {
					spellPowerAttr.addPersistentModifier(new EntityAttributeModifier(
							MoreRpgItem.id("banner_spell_power"),
							spellPower,
							EntityAttributeModifier.Operation.ADD_VALUE
					));
				}

				Registries.ATTRIBUTE.getEntry(Identifier.of("extraspellattributes", "suppression_rating")).ifPresent(suppressionEntry -> {
					var suppressionAttr = zombie.getAttributeInstance(suppressionEntry);
					if (suppressionAttr != null && suppressionRating > 0.0) {
						suppressionAttr.addPersistentModifier(new EntityAttributeModifier(
								MoreRpgItem.id("banner_suppression"),
								suppressionRating,
								EntityAttributeModifier.Operation.ADD_VALUE
						));
					}
				});

				var targetSelector = ((MobEntityTargetAccessor) zombie).morerpgitem$getTargetSelector();
				targetSelector.clear(goal -> true);
				UUID ownerId = caster.getUuid();
				targetSelector.add(1, new CommandedZombiePriorityTargetGoal(zombie, ownerId));
				targetSelector.add(2, new ActiveTargetGoal<>(
						zombie,
						HostileEntity.class,
						10,
						true,
						false,
						target -> isValidCommandedZombieTarget(ownerId, target)
				));

				serverWorld.spawnEntity(zombie);
				serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, spawnX, caster.getY() + 0.8, spawnZ, 8, 0.25, 0.35, 0.25, 0.03);
				COMMANDED_ZOMBIE_OWNERS.put(zombie.getUuid(), ownerId);
				COMMANDED_ZOMBIES.add(new CommandedZombie(serverWorld.getRegistryKey(), zombie.getUuid(), ownerId, despawnTick));
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(SHADOW_CLOAK_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			if (world.isClient() || !(world instanceof ServerWorld serverWorld)) {
				return true;
			}
			float delaySeconds = (float) Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.shadow_cloak_recall_delay_seconds);
			int ticks = Math.max(10, Math.round(delaySeconds * 20.0F));
			ModEffects.applyBeneficialEffect(ModEffects.SHADOW_CLOAK_MARK, caster, caster, delaySeconds);
			PENDING_SHADOW_RECALLS.removeIf(r -> r.casterId.equals(caster.getUuid()));
			PENDING_SHADOW_RECALLS.add(new PendingShadowRecall(
					serverWorld.getRegistryKey(),
					caster.getUuid(),
					caster.getPos(),
					caster.getYaw(),
					ticks
			));
			serverWorld.spawnParticles(ParticleTypes.SQUID_INK, caster.getX(), caster.getY() + 1.0, caster.getZ(), 14, 0.25, 0.5, 0.25, 0.02);
			return true;
		});

		SpellHandlers.registerCustomDelivery(MAGICIAN_CLOAK_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.magician_cloak_duration_seconds);
			if (durationSeconds > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.MAGICIAN_CLOAK_HASTE, caster, caster, durationSeconds);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(ZEPHYR_CLOAK_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			double dashBlocks = Math.max(1.0, MoreRpgItem.TWEAKS_CONFIG.value.zephyr_cloak_dash_distance);
			float evasionSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.zephyr_cloak_evasion_duration_seconds);
			if (!world.isClient()) {
				Vec3d forwardXZ = Vec3d.fromPolar(0.0F, caster.getYaw()).normalize();
				double horizontalSpeed = dashBlocks * 0.295;
				caster.setVelocity(-forwardXZ.x * horizontalSpeed, 0.36, -forwardXZ.z * horizontalSpeed);
				caster.velocityModified = true;
				caster.fallDistance = 0.0F;
				if (caster instanceof ServerPlayerEntity serverPlayer) {
					serverPlayer.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(serverPlayer));
				}
				if (evasionSeconds > 0.0F) {
					ModEffects.applyBeneficialEffect(ModEffects.ZEPHYR_EVASION, caster, caster, evasionSeconds);
				}
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(WOODEN_BACK_SHIELD_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.wooden_back_shield_duration_seconds);
			if (durationSeconds > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.WOODEN_SHIELD_BRACE, caster, caster, durationSeconds);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(SHIELD_OF_THE_LOST_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float wardSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.shield_of_the_lost_ward_duration_seconds);
			float slowSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.shield_of_the_lost_slow_duration_seconds);
			if (wardSeconds > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.LOST_SHIELD_WARD, caster, caster, wardSeconds);
			}
			LivingEntity recentAttacker = caster.getAttacker();
			if (!world.isClient() && recentAttacker != null && recentAttacker.isAlive() && slowSeconds > 0.0F) {
				ModEffects.applyHarmfulEffect(ModEffects.LOST_SHIELD_SLOW, recentAttacker, caster, slowSeconds);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(DEMONIC_MASK_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			float durationSeconds = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.demonic_mask_duration_seconds);
			if (durationSeconds > 0.0F) {
				ModEffects.applyBeneficialEffect(ModEffects.DEMONIC_MASK_FRENZY, caster, caster, durationSeconds);
			}
			return true;
		});

		SpellHandlers.registerCustomDelivery(FLOWER_WIDGET_HANDLER, (world, spellEntry, caster, targets, context, targetLocation) -> {
			double radiusXZ = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.flower_widget_horizontal_radius);
			double radiusY = Math.max(0.5, MoreRpgItem.TWEAKS_CONFIG.value.flower_widget_vertical_radius);
			Set<LivingEntity> allies = collectHelpfulTargets(world, caster, radiusXZ, radiusY);
			if (!world.isClient()) {
				for (LivingEntity ally : allies) {
					var toRemove = ally.getStatusEffects().stream()
							.map(StatusEffectInstance::getEffectType)
							.filter(type -> type.value().getCategory() == StatusEffectCategory.HARMFUL)
							.toList();
					for (var effectType : toRemove) {
						ally.removeStatusEffect(effectType);
					}
				}
			}
			applyAreaImpacts(world, caster, allies, spellEntry, context);
			return true;
		});
	}

	/**
	 * Consumes {@link ModEffects#ARCHER_ROLL_BOOST} shortly after a player initiates a Combat Roll.
	 */
	public static void onPlayerRoll(PlayerEntity player) {
		if (player == null || player.getWorld().isClient() || ModEffects.ARCHER_ROLL_BOOST.entry == null) {
			return;
		}
		if (player.hasStatusEffect(ModEffects.ARCHER_ROLL_BOOST.entry)) {
			PENDING_ROLL_BUFF_REMOVALS.putIfAbsent(player.getUuid(), 2);
		}
	}

	/**
	 * Marks fired arrows with Tundra Frost chill while {@link ModEffects#TUNDRA_FROST_ARROWS} is active.
	 */
	public static void onPlayerArrowShot(ArrowExtension arrow, PlayerEntity player) {
		if (player == null || player.getWorld().isClient() || ModEffects.TUNDRA_FROST_ARROWS.entry == null) {
			return;
		}
		if (arrow instanceof Entity arrowEntity && player.hasStatusEffect(ModEffects.TUNDRA_FROST_ARROWS.entry)) {
			long expiryTick = player.getWorld().getTime() + 600L;
			TUNDRA_FROST_ARROW_EXPIRY.put(arrowEntity.getUuid(), expiryTick);
		}
	}

	/**
	 * Applies {@link ModEffects#TUNDRA_SLOW} when a Tundra-imbued arrow hits a living target.
	 */
	public static void onPlayerArrowImpact(ArrowExtension arrow, PlayerEntity player, Entity target) {
		if (player == null || player.getWorld().isClient() || !(arrow instanceof Entity arrowEntity)) {
			return;
		}
		Long expiry = TUNDRA_FROST_ARROW_EXPIRY.remove(arrowEntity.getUuid());
		if (expiry == null || !(target instanceof LivingEntity livingTarget)) {
			return;
		}
		float slowDuration = (float) Math.max(0.0, MoreRpgItem.TWEAKS_CONFIG.value.tundra_relic_slow_duration_seconds);
		if (ModEffects.applyTundraSlow(livingTarget, player, slowDuration)
				&& livingTarget.getWorld() instanceof ServerWorld serverWorld) {
			serverWorld.spawnParticles(
					ParticleTypes.SNOWFLAKE,
					livingTarget.getX(),
					livingTarget.getY() + livingTarget.getHeight() * 0.5,
					livingTarget.getZ(),
					6,
					0.3,
					0.3,
					0.3,
					0.04
			);
		}
	}

	/**
	 * Consumes one guaranteed-crit stack when an attacker with {@link ModEffects#ROGUE_ASSASSINATE} lands a direct hit.
	 */
	public static void onRogueNormalAttack(LivingEntity attacker) {
		if (attacker == null || attacker.getWorld().isClient() || ModEffects.ROGUE_ASSASSINATE.entry == null) {
			return;
		}
		if (!attacker.hasStatusEffect(ModEffects.ROGUE_ASSASSINATE.entry)) {
			ROGUE_CRIT_STACKS_LEFT.remove(attacker.getUuid());
			return;
		}
		Integer left = ROGUE_CRIT_STACKS_LEFT.get(attacker.getUuid());
		if (left == null || left <= 1) {
			ROGUE_CRIT_STACKS_LEFT.remove(attacker.getUuid());
			attacker.removeStatusEffect(ModEffects.ROGUE_ASSASSINATE.entry);
		} else {
			ROGUE_CRIT_STACKS_LEFT.put(attacker.getUuid(), left - 1);
		}
	}

	/**
	 * Despawns Banner of Command summoned mobs once their world-time expiry tag is reached.
	 */
	public static void tickBannerSummonDespawn(net.minecraft.entity.mob.MobEntity mob) {
		if (!mob.isAlive() || mob.isRemoved() || !mob.getCommandTags().contains(BANNER_SUMMON_TAG)) {
			return;
		}
		long currentTime = mob.getWorld().getTime();
		long despawnTick = -1L;
		for (String tag : mob.getCommandTags()) {
			if (tag.startsWith(BANNER_DESPAWN_PREFIX)) {
				try {
					despawnTick = Long.parseLong(tag.substring(BANNER_DESPAWN_PREFIX.length()));
				} catch (NumberFormatException ignored) {
				}
				break;
			}
		}
		int fallbackDurationTicks = Math.max(20, (int) Math.round(MoreRpgItem.TWEAKS_CONFIG.value.banner_of_command_duration_seconds * 20.0));
		if ((despawnTick >= 0L && currentTime >= despawnTick) || (despawnTick < 0L && mob.age >= fallbackDurationTicks)) {
			if (mob.getWorld() instanceof ServerWorld serverWorld) {
				serverWorld.spawnParticles(
						ParticleTypes.SMOKE,
						mob.getX(),
						mob.getY() + mob.getHeight() * 0.5,
						mob.getZ(),
						10,
						0.3,
						0.4,
						0.3,
						0.03
				);
			}
			mob.discard();
			COMMANDED_ZOMBIE_OWNERS.remove(mob.getUuid());
		}
	}

	/**
	 * Records the latest target attacked by a player so Zombies summoned by Banner of Command prioritize it.
	 */
	public static void onBannerOwnerAttack(LivingEntity attacker, LivingEntity target) {
		if (attacker == null || target == null || attacker.getWorld().isClient() || !(attacker instanceof PlayerEntity)) {
			return;
		}
		if (COMMANDED_ZOMBIE_OWNERS.containsValue(attacker.getUuid()) && isValidCommandedZombieTarget(attacker.getUuid(), target)) {
			long expiry = attacker.getWorld().getTime() + 200L;
			OWNER_PRIORITY_TARGETS.put(attacker.getUuid(), new PriorityTarget(target.getUuid(), expiry));
		}
	}

	private static boolean isValidCommandedZombieTarget(UUID ownerId, LivingEntity target) {
		if (target == null || !target.isAlive() || !target.isAttackable()) {
			return false;
		}
		if (target.getUuid().equals(ownerId) || COMMANDED_ZOMBIE_OWNERS.containsKey(target.getUuid())) {
			return false;
		}
		if (target instanceof Tameable tameable && ownerId.equals(tameable.getOwnerUuid())) {
			return false;
		}
		if (target.getWorld() instanceof ServerWorld serverWorld) {
			Entity owner = serverWorld.getEntity(ownerId);
			if (owner instanceof LivingEntity livingOwner && !EntityRelations.actionAllowed(
					SpellTarget.FocusMode.DIRECT,
					SpellTarget.Intent.HARMFUL,
					livingOwner,
					target
			)) {
				return false;
			}
		}
		return true;
	}

	private static final class CommandedZombiePriorityTargetGoal extends Goal {
		private final ZombieEntity zombie;
		private final UUID ownerId;

		CommandedZombiePriorityTargetGoal(ZombieEntity zombie, UUID ownerId) {
			this.zombie = zombie;
			this.ownerId = ownerId;
		}

		@Override
		public boolean canStart() {
			return resolvePriorityTarget() != null;
		}

		@Override
		public boolean shouldContinue() {
			LivingEntity current = zombie.getTarget();
			LivingEntity priority = resolvePriorityTarget();
			return priority != null && (current == null || !current.getUuid().equals(priority.getUuid()));
		}

		@Override
		public void start() {
			LivingEntity priority = resolvePriorityTarget();
			if (priority != null) {
				zombie.setTarget(priority);
			}
		}

		@Override
		public void tick() {
			LivingEntity priority = resolvePriorityTarget();
			if (priority != null && zombie.getTarget() != priority) {
				zombie.setTarget(priority);
			}
		}

		private LivingEntity resolvePriorityTarget() {
			PriorityTarget entry = OWNER_PRIORITY_TARGETS.get(ownerId);
			if (entry == null || !(zombie.getWorld() instanceof ServerWorld serverWorld)) {
				return null;
			}
			if (serverWorld.getTime() > entry.expiryTick()) {
				OWNER_PRIORITY_TARGETS.remove(ownerId, entry);
				return null;
			}
			Entity targetEntity = serverWorld.getEntity(entry.targetId());
			if (!(targetEntity instanceof LivingEntity target) || !isValidCommandedZombieTarget(ownerId, target)) {
				return null;
			}
			double maxRange = Math.max(4.0, MoreRpgItem.TWEAKS_CONFIG.value.banner_of_command_aggro_range);
			return zombie.squaredDistanceTo(target) <= maxRange * maxRange ? target : null;
		}
	}
}
