package net.checkm8ra1n.block

import net.checkm8ra1n.LaraCraft
import net.minecraft.block.entity.BlockEntity
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry

/**
 * Block entity type registry for the mod. Must be initialized after [ModBlocks],
 * since every block entity type is bound to one or more blocks.
 */
object ModBlockEntities {

	fun <T : BlockEntity> register(name: String, type: BlockEntityType<T>): BlockEntityType<T> =
		Registry.register(Registries.BLOCK_ENTITY_TYPE, LaraCraft.id(name), type)

	/** Forces class loading so that every type declared above is registered. */
	fun init() {}
}
