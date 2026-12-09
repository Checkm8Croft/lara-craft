package net.checkm8ra1n.client.obj

import net.minecraft.client.render.RenderLayer
import net.minecraft.client.render.VertexConsumerProvider
import net.minecraft.client.util.math.MatrixStack
import net.minecraft.util.Identifier

/**
 * Geometry drawn with one texture. [vertices] holds 8 floats per vertex
 * (x, y, z, u, v, normal x, y, z) and 4 vertices per quad (triangles repeat their last vertex).
 */
class ObjPart(val texture: Identifier, val vertices: FloatArray)

/**
 * A model loaded from a Wavefront OBJ file, in the file's own units (the models exported by
 * Tomb Editor use 1.0 = one block). It is drawn directly with vertex consumers, so it is not
 * limited by the cuboid shapes of JSON models.
 */
class ObjModel(
	val parts: List<ObjPart>,
	val minX: Float, val minY: Float, val minZ: Float,
	val maxX: Float, val maxY: Float, val maxZ: Float
) {

	/** Draws the model with the current transformation of [matrices]. */
	fun render(matrices: MatrixStack, vertexConsumers: VertexConsumerProvider, light: Int, overlay: Int) {
		val entry = matrices.peek()
		val matrix = entry.positionMatrix

		for (part in parts) {
			val consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(part.texture))
			val data = part.vertices
			var i = 0
			while (i < data.size) {
				consumer.vertex(matrix, data[i], data[i + 1], data[i + 2])
					.color(255, 255, 255, 255)
					.texture(data[i + 3], data[i + 4])
					.overlay(overlay)
					.light(light)
					.normal(entry, data[i + 5], data[i + 6], data[i + 7])
				i += 8
			}
		}
	}
}
