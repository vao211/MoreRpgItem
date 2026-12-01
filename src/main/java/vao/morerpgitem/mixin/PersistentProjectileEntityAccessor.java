package vao.morerpgitem.mixin;

import net.minecraft.entity.projectile.PersistentProjectileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Exposes {@link PersistentProjectileEntity#setPierceLevel(byte)} and {@code inGround} state.
 */
@Mixin(PersistentProjectileEntity.class)
public interface PersistentProjectileEntityAccessor {
	@Invoker("setPierceLevel")
	void morerpgitem$setPierceLevel(byte level);

	@Accessor("inGround")
	boolean morerpgitem$isInGround();
}
