package vao.morerpgitem;

import com.mrpg_lib.compat.spell_power.MoreSpellSchools;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.util.Identifier;
import net.spell_engine.rpg_series.config.ConfigFile;
import net.spell_power.api.SpellSchool;
import net.spell_power.api.SpellSchools;
import net.tiny_config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vao.morerpgitem.config.FabricCompatibilityConfig;
import vao.morerpgitem.config.JewelryConfig;
import vao.morerpgitem.config.ModLootConfig;
import vao.morerpgitem.config.RangedWeaponsConfig;
import vao.morerpgitem.config.RelicConfig;
import vao.morerpgitem.config.TweaksConfig;
import vao.morerpgitem.effect.EternityReviveHandler;
import vao.morerpgitem.effect.ModAttributes;
import vao.morerpgitem.effect.ModEffects;
import vao.morerpgitem.gamerule.ModGameRules;
import vao.morerpgitem.item.ModEquipment;
import vao.morerpgitem.item.ModItemGroup;
import vao.morerpgitem.item.ModJewelry;
import vao.morerpgitem.item.ModRelics;
import vao.morerpgitem.loot.ModLootTables;
import vao.morerpgitem.mixin.PersistentProjectileEntityAccessor;
import vao.morerpgitem.spell.ModSpells;

public class MoreRpgItem implements ModInitializer {
	public static final String MOD_ID = "morerpgitem";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ConfigManager<FabricCompatibilityConfig> FABRIC_COMPAT_CONFIG = new ConfigManager<>(
			"fabric_compatibility", new FabricCompatibilityConfig()
	).builder().setDirectory(MOD_ID).sanitize(true).build();

	public static final ConfigManager<TweaksConfig> TWEAKS_CONFIG = new ConfigManager<>(
			"tweaks", new TweaksConfig()
	).builder().setDirectory(MOD_ID).sanitize(true).build();

	public static final ConfigManager<RelicConfig> RELIC_CONFIG = new ConfigManager<>(
			"relics_v1", new RelicConfig()
	).builder().setDirectory(MOD_ID).sanitize(true).build();

	public static final ConfigManager<JewelryConfig> JEWELRY_CONFIG = new ConfigManager<>(
			"jewelry_v1", new JewelryConfig()
	).builder().setDirectory(MOD_ID).sanitize(true).build();

	public static final ConfigManager<ConfigFile.Equipment> EQUIPMENT_CONFIG = new ConfigManager<>(
			"equipment_v2", new ConfigFile.Equipment()
	).builder().setDirectory(MOD_ID).sanitize(true).build();

	public static final ConfigManager<RangedWeaponsConfig> RANGED_EQUIPMENT_CONFIG = new ConfigManager<>(
			"ranged_v1", new RangedWeaponsConfig()
	).builder().setDirectory(MOD_ID).sanitize(true).build();

	public static final ConfigManager<ConfigFile.Shields> SHIELDS_CONFIG = new ConfigManager<>(
			"shields_v1", new ConfigFile.Shields()
	).builder().setDirectory(MOD_ID).sanitize(true).build();

	public static final ConfigManager<ConfigFile.Effects> EFFECT_CONFIG = new ConfigManager<>(
			"effects_v1", new ConfigFile.Effects()
	).builder().setDirectory(MOD_ID).sanitize(true).build();

	public static final ConfigManager<ModLootConfig> LOOT_CONFIG = new ConfigManager<>(
			"loot_v1", new ModLootConfig()
	).builder().setDirectory(MOD_ID).sanitize(true).build();

	@Override
	public void onInitialize() {
		FABRIC_COMPAT_CONFIG.refresh();
		FABRIC_COMPAT_CONFIG.save();

		TWEAKS_CONFIG.refresh();
		TWEAKS_CONFIG.save();

		RELIC_CONFIG.refresh();
		JEWELRY_CONFIG.refresh();
		EQUIPMENT_CONFIG.refresh();
		RANGED_EQUIPMENT_CONFIG.refresh();
		SHIELDS_CONFIG.refresh();
		EFFECT_CONFIG.refresh();
		LOOT_CONFIG.refresh();

		boolean ignoreRequiredMods = TWEAKS_CONFIG.value.ignore_items_required_mods;

		ensureSpellSchoolsRegistered();
		ModAttributes.register();
		ModGameRules.register();
		EternityReviveHandler.register();
		ModSpells.registerHandlers();
		ModItemGroup.register(ignoreRequiredMods);

		ModRelics.register(RELIC_CONFIG.value.entries, ignoreRequiredMods);
		RELIC_CONFIG.save();

		ModJewelry.register(JEWELRY_CONFIG.value.items, ignoreRequiredMods);
		JEWELRY_CONFIG.save();

		ModEquipment.register(EQUIPMENT_CONFIG.value, RANGED_EQUIPMENT_CONFIG.value, SHIELDS_CONFIG.value);
		EQUIPMENT_CONFIG.save();
		RANGED_EQUIPMENT_CONFIG.save();
		SHIELDS_CONFIG.save();

		ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
			if (entity instanceof PersistentProjectileEntity projectile) {
				ModEffects.onRangedProjectileSpawn(projectile, world);
			}
		});
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> ModEffects.onRangedProjectileUnload(entity));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
				ModEffects.onPlayerDisconnectRangedCleanup(handler.getPlayer())
		);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			ModEffects.clearServerRuntimeState();
			EternityReviveHandler.clearServerRuntimeState();
		});

		ModEffects.register(EFFECT_CONFIG.value);
		EFFECT_CONFIG.save();

		ModLootTables.register(LOOT_CONFIG.value);
		LOOT_CONFIG.save();

		registerCompatResourcePacks();

		LOGGER.info("Initialized More RPG Items ({})", MOD_ID);
	}

	private static void registerCompatResourcePacks() {
		var loader = FabricLoader.getInstance();
		loader.getModContainer(MOD_ID).ifPresent(container -> {
			if (loader.isModLoaded("berserker_rpg")) {
				ResourceManagerHelper.registerBuiltinResourcePack(
						id("berserker_compat"),
						container,
						ResourcePackActivationType.ALWAYS_ENABLED
				);
			}
			if (loader.isModLoaded("bards_rpg")) {
				ResourceManagerHelper.registerBuiltinResourcePack(
						id("bards_compat"),
						container,
						ResourcePackActivationType.ALWAYS_ENABLED
				);
			}
		});
	}

	private static void ensureSpellSchoolsRegistered() {
		// MoreSpellSchools creates EARTH/WATER/AIR/NATURE without calling SpellSchools.register(),
		// which otherwise makes SpellSchoolJSONAdapter deserialize those schools as null at runtime.
		SpellSchool[] mrpgSchools = {
				MoreSpellSchools.EARTH,
				MoreSpellSchools.WATER,
				MoreSpellSchools.AIR,
				MoreSpellSchools.NATURE
		};
		for (SpellSchool school : mrpgSchools) {
			if (SpellSchools.getSchool(school.id.toString()) == null) {
				SpellSchools.register(school);
			}
		}
	}

	public static boolean useTrinkets() {
		return FABRIC_COMPAT_CONFIG.value.isTrinketsPreferredAndLoaded();
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
