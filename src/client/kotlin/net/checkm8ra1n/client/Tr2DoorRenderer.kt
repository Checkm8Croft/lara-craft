package net.checkm8ra1n.client

import net.checkm8ra1n.block.ModBlocks
import net.checkm8ra1n.block.Tr2DoorBlock
import net.checkm8ra1n.block.Tr2DoorBlockEntity
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager
import net.minecraft.client.MinecraftClient
import net.minecraft.client.render.RenderLayer
import net.minecraft.client.render.VertexConsumerProvider
import net.minecraft.client.render.block.entity.BlockEntityRenderer
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory
import net.minecraft.client.util.math.MatrixStack
import net.minecraft.screen.PlayerScreenHandler
import net.minecraft.util.math.Direction
import net.minecraft.util.math.RotationAxis

/**
 * Draws the TR2 door as one 2x2 panel that swings 90 degrees around a vertical hinge at one
 * end of the doorway. The panel model is a single element loaded separately
 * (see [CustomModelManager.TR2_DOOR_ID]); this renderer turns it according to the
 * open/closed state of the block.
 */
class Tr2DoorRenderer(@Suppress("UNUSED_PARAMETER") context: BlockEntityRendererFactory.Context) :
	BlockEntityRenderer<Tr2DoorBlockEntity> {

	companion object {
		/** Matches the length of the door2 sound (about 2 seconds). */
		const val DURATION_TICKS = 40.0f

		const val OPEN_ANGLE_DEGREES = 90.0f

		/** Width of the door in blocks: the hinge is this far from the origin block's edge when on the positive end. */
		const val DOOR_WIDTH_BLOCKS = 2.0
	}

	override fun render(
		entity: Tr2DoorBlockEntity,
		tickDelta: Float,
		matrices: MatrixStack,
		vertexConsumers: VertexConsumerProvider,
		light: Int,
		overlay: Int
	) {
		val world = entity.world ?: return
		val state = entity.cachedState
		if (!state.isOf(ModBlocks.TR2_DOOR)) return

		// Advance the animation towards the state the server set.
		val target = if (state.get(Tr2DoorBlock.OPEN)) 1.0f else 0.0f
		val now = world.time + tickDelta
		if (entity.progress < 0.0f) {
			entity.progress = target
		} else {
			val step = (now - entity.lastTime).coerceAtLeast(0.0f) / DURATION_TICKS
			entity.progress = if (target > entity.progress) {
				minOf(target, entity.progress + step)
			} else {
				maxOf(target, entity.progress - step)
			}
		}
		entity.lastTime = now

		val client = MinecraftClient.getInstance()
		val modelManager = client.bakedModelManager as? FabricBakedModelManager ?: return
		val model = modelManager.getModel(CustomModelManager.TR2_DOOR_ID) ?: return
		if (model == client.bakedModelManager.missingModel) return

		val p = entity.progress
		val eased = p * p * (3.0f - 2.0f * p)

		val alongX = state.get(Tr2DoorBlock.AXIS) == Direction.Axis.X
		val hingePositive = state.get(Tr2DoorBlock.HINGE_POSITIVE)
		val swingPositive = state.get(Tr2DoorBlock.SWING_POSITIVE)

		// In the model frame the panel runs along +X and its thickness along Z. For doors along Z the
		// whole frame is turned by -90 degrees below, which maps model +Z to world -X.
		val swingTowardModelPositiveZ = if (alongX) swingPositive else !swingPositive

		// A positive turn about Y moves a point at -X (hinge at the positive end) toward +Z, and a
		// point at +X (hinge at the negative end) toward -Z.
		val sign = (if (swingTowardModelPositiveZ) 1.0f else -1.0f) * (if (hingePositive) 1.0f else -1.0f)
		val angle = eased * OPEN_ANGLE_DEGREES * sign
		val hingeX = if (hingePositive) DOOR_WIDTH_BLOCKS else 0.0

		matrices.push()
		if (!alongX) {
			// Turn the model so it runs along +Z, around the origin block's centre.
			matrices.translate(0.5, 0.0, 0.5)
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0f))
			matrices.translate(-0.5, 0.0, -0.5)
		}
		// Swing around the vertical hinge line, which runs through the middle of the panel's thickness.
		matrices.translate(hingeX, 0.0, 0.5)
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(angle))
		matrices.translate(-hingeX, 0.0, -0.5)

		val consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(PlayerScreenHandler.BLOCK_ATLAS_TEXTURE))
		client.blockRenderManager.modelRenderer.render(
			matrices.peek(), consumer, null, model, 1.0f, 1.0f, 1.0f, light, overlay
		)
		matrices.pop()
	}

	/** The panel swings outside the origin block, up to two blocks away. */
	override fun rendersOutsideBoundingBox(blockEntity: Tr2DoorBlockEntity): Boolean = true
}
