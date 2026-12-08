package net.checkm8ra1n.sound

import net.checkm8ra1n.LaraCraft
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry
import net.minecraft.sound.SoundEvent

/**
 * Sound events of the mod. Each one needs a matching entry in `sounds.json`.
 * Older sounds are still registered next to the items that use them.
 */
object ModSounds {

	/** TR2 door opening / closing. */
	val DOOR2: SoundEvent = register("door2")

	private fun register(name: String): SoundEvent =
		Registry.register(Registries.SOUND_EVENT, LaraCraft.id(name), SoundEvent.of(LaraCraft.id(name)))

	/** Forces class loading so that every sound declared above is registered. */
	fun init() {}
}
