package net.checkm8ra1n.client

import net.checkm8ra1n.block.ModBlocks
import net.checkm8ra1n.client.obj.ObjModelManager
import net.checkm8ra1n.lock.KeyholeBlock
import net.checkm8ra1n.lock.KeyholeBlockEntity
import net.minecraft.client.render.VertexConsumerProvider
import net.minecraft.client.render.block.entity.BlockEntityRenderer
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory
import net.minecraft.client.util.math.MatrixStack
import net.minecraft.util.math.RotationAxis

/**
 * Draws the keyhole OBJ model against the wall it is mounted on. The model's front is +Z and its
 * back is open (Tomb Editor keyholes have no back face), so the back is placed flush with the wall.
 */
class KeyholeRenderer(@Suppress("UNUSED_PARAMETER") context: BlockEntityRendererFactory.Context) :
	BlockEntityRenderer<KeyholeBlockEntity> {

	companion object {
		const val MODEL_NAME = "keyhole1"

		/** Converts the OBJ's units (1.0 = one block) to blocks. 1.0 keeps the original Tomb Raider proportions. */
		const val SCALE = 1.0f
	}

	override fun render(
		entity: KeyholeBlockEntity,
		tickDelta: Float,
		matrices: MatrixStack,
		vertexConsumers: VertexConsumerProvider,
		light: Int,
		overlay: Int
	) {
		val state = entity.cachedState
		if (!state.isOf(ModBlocks.KEYHOLE1)) return
		val model = ObjModelManager.get(MODEL_NAME) ?: return

		val facing = state.get(KeyholeBlock.FACING)

		matrices.push()
		matrices.translate(0.5, 0.5, 0.5)
		// Turn the model's +Z front towards the direction the keyhole faces.
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-facing.asRotation()))
		// Push the model back until its back plane touches the wall behind the block.
		matrices.translate(0.0, 0.0, -0.5 - model.minZ * SCALE.toDouble())
		matrices.scale(SCALE, SCALE, SCALE)
		model.render(matrices, vertexConsumers, light, overlay)
		matrices.pop()
	}
}
