package net.checkm8ra1n.client.obj

import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry
import net.minecraft.client.render.VertexConsumerProvider
import net.minecraft.client.util.math.MatrixStack
import net.minecraft.item.ItemStack
import net.minecraft.client.render.model.json.ModelTransformationMode

/**
 * Draws an item from an OBJ model (see [ObjModelManager]). The item's JSON model must use the
 * parent `builtin/entity`; its `display` transforms still apply for each view (gui, hand, ...),
 * so they can be tuned in the JSON without touching the code. [scale] converts the file's
 * units into the item's 1x1x1 space; the model is centred on its own origin.
 */
class ObjItemRenderer(private val modelName: String, private val scale: Float) :
	BuiltinItemRendererRegistry.DynamicItemRenderer {

	override fun render(
		stack: ItemStack,
		mode: ModelTransformationMode,
		matrices: MatrixStack,
		vertexConsumers: VertexConsumerProvider,
		light: Int,
		overlay: Int
	) {
		val model = ObjModelManager.get(modelName) ?: return

		matrices.push()
		matrices.translate(0.5, 0.5, 0.5)
		matrices.scale(scale, scale, scale)
		model.render(matrices, vertexConsumers, light, overlay)
		matrices.pop()
	}
}
