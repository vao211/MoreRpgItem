package vao.morerpgitem.mixin;

import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes {@link MobEntity#targetSelector} so summoned command units can replace default hostile targeting.
 */
@Mixin(MobEntity.class)
public interface MobEntityTargetAccessor {
	@Accessor("targetSelector")
	GoalSelector morerpgitem$getTargetSelector();
}
