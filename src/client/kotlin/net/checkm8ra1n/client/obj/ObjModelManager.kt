package net.checkm8ra1n.client.obj

import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener
import net.minecraft.resource.Resource
import net.minecraft.resource.ResourceManager
import net.minecraft.util.Identifier
import org.slf4j.LoggerFactory
import kotlin.math.sqrt

/**
 * Loads every `.obj` file in `assets/<namespace>/models/obj/` on resource reload, so new models only need
 * their files copied there (see `tools/import_obj.py`). A model is looked up by its file name
 * without extension, e.g. `key1.obj` -> `get("key1")`.
 *
 * Supported: `v`, `vt`, `vn`, `f` (any polygon, triangulated), `mtllib`, `usemtl`, and
 * `map_Kd` in the material file (relative to the obj; names are lowercased and spaces become
 * underscores, as `tools/import_obj.py` does). Faces are shaded flat, using the geometry to
 * compute normals, because the smoothed normals exported by Tomb Editor look odd on small
 * boxes. Faces are drawn double-sided.
 */
object ObjModelManager : SimpleSynchronousResourceReloadListener {

	private val logger = LoggerFactory.getLogger("lara-craft")
	private val models = HashMap<String, ObjModel>()

	private val RELOAD_ID: Identifier = Identifier.of("lara-craft", "obj_models")
	private val WHITE: Identifier = Identifier.of("minecraft", "textures/misc/white.png")
	private val WHITESPACE = Regex("\\s+")

	private const val FOLDER = "models/obj"

	/** The model with this file name (no extension), or null if it does not exist or failed to load. */
	fun get(name: String): ObjModel? = models[name]

	override fun getFabricId(): Identifier = RELOAD_ID

	override fun reload(manager: ResourceManager) {
		models.clear()

		for ((id, resource) in manager.findResources(FOLDER) { it.path.endsWith(".obj") }) {
			val name = id.path.substringAfterLast('/').removeSuffix(".obj")
			try {
				models[name] = parse(id, resource, manager)
			} catch (e: Exception) {
				logger.error("Failed to load OBJ model {}", id, e)
			}
		}
		logger.info("Loaded {} OBJ models", models.size)
	}

	/** Same normalization as tools/import_obj.py: valid resource path characters only. */
	private fun normalize(name: String): String = name.trim().lowercase().replace(' ', '_')

	private fun parse(id: Identifier, resource: Resource, manager: ResourceManager): ObjModel {
		val directory = id.path.substringBeforeLast('/')

		val positions = ArrayList<FloatArray>()
		val uvs = ArrayList<FloatArray>()
		val normals = ArrayList<FloatArray>()
		val materials = HashMap<String, Identifier>()
		val parts = LinkedHashMap<Identifier, ArrayList<Float>>()
		var current = WHITE

		resource.reader.use { reader ->
			reader.forEachLine { raw ->
				val line = raw.trim()
				if (line.isEmpty() || line.startsWith("#")) return@forEachLine

				val tokens = line.split(WHITESPACE)
				when (tokens[0]) {
					// Tomb Editor appends vertex colours after the position, they are ignored.
					"v" -> positions.add(floatArrayOf(tokens[1].toFloat(), tokens[2].toFloat(), tokens[3].toFloat()))
					// OBJ's v axis points up, textures count from the top.
					"vt" -> uvs.add(floatArrayOf(tokens[1].toFloat(), 1.0f - tokens[2].toFloat()))
					"vn" -> normals.add(floatArrayOf(tokens[1].toFloat(), tokens[2].toFloat(), tokens[3].toFloat()))
					"mtllib" -> materials.putAll(loadMaterials(id, directory, line.substringAfter("mtllib").trim(), manager))
					"usemtl" -> current = materials[tokens[1]] ?: WHITE
					"f" -> addFace(tokens.drop(1), positions, uvs, normals, parts.getOrPut(current) { ArrayList() })
				}
			}
		}

		if (parts.isEmpty()) throw IllegalArgumentException("model has no faces")

		var minX = Float.MAX_VALUE; var minY = Float.MAX_VALUE; var minZ = Float.MAX_VALUE
		var maxX = -Float.MAX_VALUE; var maxY = -Float.MAX_VALUE; var maxZ = -Float.MAX_VALUE
		for (p in positions) {
			minX = minOf(minX, p[0]); maxX = maxOf(maxX, p[0])
			minY = minOf(minY, p[1]); maxY = maxOf(maxY, p[1])
			minZ = minOf(minZ, p[2]); maxZ = maxOf(maxZ, p[2])
		}

		return ObjModel(
			parts.map { (texture, data) -> ObjPart(texture, data.toFloatArray()) },
			minX, minY, minZ, maxX, maxY, maxZ
		)
	}

	/** Maps material names to the texture of their `map_Kd`. Textures live next to the obj. */
	private fun loadMaterials(
		objId: Identifier,
		directory: String,
		mtlName: String,
		manager: ResourceManager
	): Map<String, Identifier> {
		val result = HashMap<String, Identifier>()
		val mtlId = Identifier.of(objId.namespace, "$directory/${normalize(mtlName)}")
		val mtl = manager.getResource(mtlId)
		if (mtl.isEmpty) {
			logger.warn("Material file {} not found for {}", mtlId, objId)
			return result
		}

		var material: String? = null
		mtl.get().reader.use { reader ->
			reader.forEachLine { raw ->
				val line = raw.trim()
				when {
					line.startsWith("newmtl") -> material = line.substringAfter("newmtl").trim()
					line.startsWith("map_Kd") && material != null -> {
						val file = normalize(line.substringAfter("map_Kd"))
						result[material] = Identifier.of(objId.namespace, "$directory/$file")
					}
				}
			}
		}
		return result
	}

	private class Corner(val x: Float, val y: Float, val z: Float, val u: Float, val v: Float, val normal: FloatArray?)

	private fun addFace(
		tokens: List<String>,
		positions: List<FloatArray>,
		uvs: List<FloatArray>,
		normals: List<FloatArray>,
		out: MutableList<Float>
	) {
		fun resolve(index: Int, size: Int) = if (index < 0) size + index else index - 1

		val corners = tokens.map { token ->
			val parts = token.split("/")
			val position = positions[resolve(parts[0].toInt(), positions.size)]
			val uv = parts.getOrNull(1)?.takeIf { it.isNotEmpty() }?.let { uvs[resolve(it.toInt(), uvs.size)] }
			val normal = parts.getOrNull(2)?.takeIf { it.isNotEmpty() }?.let { normals[resolve(it.toInt(), normals.size)] }
			Corner(position[0], position[1], position[2], uv?.get(0) ?: 0.0f, uv?.get(1) ?: 0.0f, normal)
		}
		if (corners.size < 3) return

		val normal = faceNormal(corners)

		fun emit(a: Corner, b: Corner, c: Corner, d: Corner) {
			for (corner in arrayOf(a, b, c, d)) {
				out.add(corner.x); out.add(corner.y); out.add(corner.z)
				out.add(corner.u); out.add(corner.v)
				out.add(normal[0]); out.add(normal[1]); out.add(normal[2])
			}
		}

		when (corners.size) {
			3 -> emit(corners[0], corners[1], corners[2], corners[2])
			4 -> emit(corners[0], corners[1], corners[2], corners[3])
			else -> for (i in 1 until corners.size - 1) {
				emit(corners[0], corners[i], corners[i + 1], corners[i + 1])
			}
		}
	}

	/**
	 * Flat normal from the geometry (counter-clockwise winding), flipped if it disagrees with
	 * the normals stored in the file, so inverted winding does not make a face dark.
	 */
	private fun faceNormal(corners: List<Corner>): FloatArray {
		val a = corners[0]; val b = corners[1]; val c = corners[2]
		val ux = b.x - a.x; val uy = b.y - a.y; val uz = b.z - a.z
		val vx = c.x - a.x; val vy = c.y - a.y; val vz = c.z - a.z
		var nx = uy * vz - uz * vy
		var ny = uz * vx - ux * vz
		var nz = ux * vy - uy * vx

		val length = sqrt(nx * nx + ny * ny + nz * nz)
		if (length < 1.0e-9f) return floatArrayOf(0.0f, 1.0f, 0.0f)
		nx /= length; ny /= length; nz /= length

		var sx = 0.0f; var sy = 0.0f; var sz = 0.0f
		for (corner in corners) {
			val n = corner.normal ?: continue
			sx += n[0]; sy += n[1]; sz += n[2]
		}
		if (nx * sx + ny * sy + nz * sz < 0.0f) {
			nx = -nx; ny = -ny; nz = -nz
		}
		return floatArrayOf(nx, ny, nz)
	}
}
