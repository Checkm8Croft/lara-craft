package net.checkm8ra1n.component

import net.checkm8ra1n.LaraCraft
import net.minecraft.component.ComponentType
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry

/**
 * Data component registry for the mod (e.g. the lock id carried by key and puzzle items).
 * Must be initialized before [net.checkm8ra1n.ModItems], since item settings may reference components.
 */
object ModComponents {

	fun <T> register(name: String, type: ComponentType<T>): ComponentType<T> =
		Registry.register(Registries.DATA_COMPONENT_TYPE, LaraCraft.id(name), type)

	/** Forces class loading so that every component declared above is registered. */
	fun init() {}
}
