package vao.morerpgitem.client.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemModels;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import vao.morerpgitem.client.MoreRpgItemClient;
import vao.morerpgitem.item.ModEquipment;

/**
 * Renders crisp 2D item sprites for 3D-worn gauntlets in GUI/ground/frame contexts while keeping 3D models in hand.
 */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
	@Shadow
	@Final
	private ItemModels models;

	@ModifyVariable(
			method = "renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IILnet/minecraft/client/render/model/BakedModel;)V",
			at = @At("HEAD"),
			argsOnly = true
	)
	private BakedModel morerpgitem$use2DIconForGauntletGui(
			BakedModel model,
			ItemStack stack,
			ModelTransformationMode renderMode,
			boolean leftHanded,
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			int light,
			int overlay
	) {
		if (stack == null || stack.isEmpty()) {
			return model;
		}
		if (renderMode != ModelTransformationMode.GUI
				&& renderMode != ModelTransformationMode.GROUND
				&& renderMode != ModelTransformationMode.FIXED) {
			if (ModEquipment.LYRE_OF_BURNING_SUN.item() != null && stack.isOf(ModEquipment.LYRE_OF_BURNING_SUN.item())) {
				BakedModel heldModel = this.models.getModelManager().getModel(MoreRpgItemClient.LYRE_OF_BURNING_SUN_3D_MODEL);
				if (heldModel != null) {
					return heldModel;
				}
			} else if (ModEquipment.LYRE_OF_CHAOS.item() != null && stack.isOf(ModEquipment.LYRE_OF_CHAOS.item())) {
				BakedModel heldModel = this.models.getModelManager().getModel(MoreRpgItemClient.LYRE_OF_CHAOS_3D_MODEL);
				if (heldModel != null) {
					return heldModel;
				}
			} else if (ModEquipment.LUTE_OF_DESTRUCTION.item() != null && stack.isOf(ModEquipment.LUTE_OF_DESTRUCTION.item())) {
				BakedModel heldModel = this.models.getModelManager().getModel(MoreRpgItemClient.LUTE_OF_DESTRUCTION_3D_MODEL);
				if (heldModel != null) {
					return heldModel;
				}
			} else if (ModEquipment.LUTE_OF_HEAVEN.item() != null && stack.isOf(ModEquipment.LUTE_OF_HEAVEN.item())) {
				BakedModel heldModel = this.models.getModelManager().getModel(MoreRpgItemClient.LUTE_OF_HEAVEN_3D_MODEL);
				if (heldModel != null) {
					return heldModel;
				}
			}
			return model;
		}
		if (ModEquipment.BLACK_HOLE_GAUNTLET.item() != null && stack.isOf(ModEquipment.BLACK_HOLE_GAUNTLET.item())) {
			BakedModel guiModel = this.models.getModelManager().getModel(MoreRpgItemClient.BLACK_HOLE_GUI_MODEL);
			if (guiModel != null) {
				return guiModel;
			}
		} else if (ModEquipment.DEVIL_HANDSHAKE.item() != null && stack.isOf(ModEquipment.DEVIL_HANDSHAKE.item())) {
			BakedModel guiModel = this.models.getModelManager().getModel(MoreRpgItemClient.DEVIL_HANDSHAKE_GUI_MODEL);
			if (guiModel != null) {
				return guiModel;
			}
		}
		return model;
	}
}
