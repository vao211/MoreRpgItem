package vao.morerpgitem.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import net.spell_engine.api.item.weapon.SpellSwordItem;
import vao.morerpgitem.effect.ModEffects;

import java.util.List;

/**
 * Custom melee spell weapon item supporting a localized passive tooltip line and held aura ticks.
 */
public class FafnirRedSwordItem extends SpellSwordItem {
	public static final String PASSIVE_TRANSLATION_KEY = "item.morerpgitem.fafnir_red_sword.passive";
	public static final String LONGINUS_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.longinus_glaive.passive";
	public static final String DINISTER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.the_dinister.passive";
	public static final String RANK_BREAKER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.rank_breaker.passive";
	public static final String CLAVE_SANTI_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.clave_santi.passive";
	public static final String CURSE_OF_DEATH_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.curse_of_death.passive";
	public static final String FROST_HAMMER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.frost_hammer.passive";
	public static final String HULLBREAKER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.hullbreaker.passive";
	public static final String ECLIPSE_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.eclipse.passive";
	public static final String PHANTOM_DANCER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.phantom_dancer.passive";
	public static final String SUNDERED_SKY_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.sundered_sky.passive";
	public static final String UMBRAL_GLAIVE_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.umbral_glaive.passive";
	public static final String DEATH_SICKLE_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.death_sickle.passive";
	public static final String ESSENCE_REAVER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.essence_reaver.passive";
	public static final String NIGHT_HARVESTER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.night_harvester.passive";
	public static final String TIAMAT_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.tiamat.passive";
	public static final String GALLANT_RAPIER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.gallant_rapier.passive";
	public static final String DISCIPLINED_RAPIER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.disciplined_rapier.passive";
	public static final String GORE_DRINKER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.gore_drinker.passive";
	public static final String STRIPE_BREAKER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.stripe_breaker.passive";
	public static final String GNOLL_CLEAVER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.gnoll_cleaver.passive";
	public static final String HYOGA_EDGE_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.hyoga_edge.passive";
	public static final String BLACK_CLEAVER_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.black_cleaver.passive";
	public static final String RAVENOUS_HYDRA_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.ravenous_hydra.passive";
	public static final String BLACK_HOLE_GAUNTLET_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.black_hole_gauntlet.passive";
	public static final String DEVIL_HANDSHAKE_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.devil_handshake.passive";
	public static final String ANUBIS_SWORD_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.anubis_sword.passive";
	public static final String OSIRIS_SWORD_PASSIVE_TRANSLATION_KEY = "item.morerpgitem.osiris_sword.passive";

	private final String passiveTranslationKey;

	public FafnirRedSwordItem(ToolMaterial material, Settings settings) {
		this(material, settings, PASSIVE_TRANSLATION_KEY);
	}

	public FafnirRedSwordItem(ToolMaterial material, Settings settings, String passiveTranslationKey) {
		super(material, settings);
		this.passiveTranslationKey = passiveTranslationKey;
	}

	@Override
	public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(stack, world, entity, slot, selected);
		if (!world.isClient() && entity instanceof LivingEntity wearer) {
			boolean heldInHand = selected || wearer.getOffHandStack() == stack;
			if (heldInHand
					&& world.getTime() % 10L == 0L
					&& ModEquipment.HULLBREAKER.item() != null
					&& stack.isOf(ModEquipment.HULLBREAKER.item())) {
				ModEffects.updateHullbreakerAura(wearer);
			}
			if (heldInHand && ModEquipment.PHANTOM_DANCER.item() != null && stack.isOf(ModEquipment.PHANTOM_DANCER.item())) {
				ModEffects.updatePhantomDancerModifiers(wearer, true);
			}
			if (heldInHand && ModEquipment.UMBRAL_GLAIVE.item() != null && stack.isOf(ModEquipment.UMBRAL_GLAIVE.item())) {
				ModEffects.updateUmbralGlaiveModifiers(wearer, true);
			}
		}
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		super.appendTooltip(stack, context, tooltip, type);
		if (this.passiveTranslationKey != null && !this.passiveTranslationKey.isEmpty()) {
			tooltip.add(Text.translatable(this.passiveTranslationKey).formatted(Formatting.DARK_GREEN));
		}
	}
}
