package vao.morerpgitem.mixin;

import net.minecraft.util.Identifier;
import net.spell_engine.internals.cost.SpellCooldownManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/**
 * Exposes internal Spell Engine cooldown entries and tick counter for cooldown-reduction effects.
 */
@Mixin(value = SpellCooldownManager.class, remap = false)
public interface SpellCooldownManagerAccessor {
	@Accessor("entries")
	Map<Identifier, SpellCooldownManager.Entry> morerpgitem$getEntries();

	@Accessor("tick")
	int morerpgitem$getTick();
}
