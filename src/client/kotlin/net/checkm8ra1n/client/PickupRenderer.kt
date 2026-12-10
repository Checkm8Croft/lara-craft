package net.checkm8ra1n.client

import net.checkm8ra1n.pickup.PickupBlockEntity
import net.minecraft.client.MinecraftClient
import net.minecraft.client.render.VertexConsumerProvider
import net.minecraft.client.render.block.entity.BlockEntityRenderer
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory
import net.minecraft.client.render.model.json.ModelTransformationMode
import net.minecraft.client.util.math.MatrixStack
import net.minecraft.util.math.RotationAxis
import kotlin.math.sin

/**
 * Draws the item of a pickup floating and slowly spinning in its cell. It goes through the
 * normal item renderer, so any item works, including the ones drawn from OBJ models.
 */
class PickupRenderer(@Suppress("UNUSED_PARAMETER") context: BlockEntityRendererFactory.Context) :
	BlockEntityRenderer<PickupBlockEntity> {

	override fun render(
		entity: PickupBlockEntity,
		tickDelta: Float,
		matrices: MatrixStack,
		vertexConsumers: VertexConsumerProvider,
		light: Int,
		overlay: Int
	) {
		val world = entity.world ?: return
		if (entity.collected || entity.stack.isEmpty) return

		val time = world.time + tickDelta

		matrices.push()
		matrices.translate(0.5, 0.35 + sin(time / 10.0) * 0.05, 0.5)
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 3.0f))
		MinecraftClient.getInstance().itemRenderer.renderItem(
			entity.stack,
			ModelTransformationMode.GROUND,
			light,
			overlay,
			matrices,
			vertexConsumers,
			world,
			0
		)
		matrices.pop()
	}
}
