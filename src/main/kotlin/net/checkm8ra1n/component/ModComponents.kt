package net.checkm8ra1n.component

import com.mojang.serialization.Codec
import net.checkm8ra1n.LaraCraft
import net.minecraft.component.ComponentType
import net.minecraft.network.codec.PacketCodecs
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry
import net.minecraft.util.math.BlockPos

/**
 * Data component registry for the mod (e.g. the lock id carried by key and puzzle items).
 * Must be initialized before [net.checkm8ra1n.ModItems], since item settings may reference components.
 */
object ModComponents {

	fun <T> register(name: String, type: ComponentType<T>): ComponentType<T> =
		Registry.register(Registries.DATA_COMPONENT_TYPE, LaraCraft.id(name), type)

	/** Lock id used by keys and keyholes that have not been given one explicitly. */
	const val DEFAULT_LOCK_ID = "default"

	/** Id of the lock a key opens: a key only works on keyholes with the same id. */
	val LOCK_ID: ComponentType<String> = register(
		"lock_id",
		ComponentType.builder<String>()
			.codec(Codec.STRING)
			.packetCodec(PacketCodecs.STRING)
			.build()
	)

	/** Position of the trigger or keyhole currently selected with the Trigger Wand. */
	val TRIGGER_SELECTION: ComponentType<BlockPos> = register(
		"trigger_selection",
		ComponentType.builder<BlockPos>()
			.codec(BlockPos.CODEC)
			.packetCodec(BlockPos.PACKET_CODEC)
			.build()
	)

	/** Forces class loading so that every component declared above is registered. */
	fun init() {}
}
