package net.checkm8ra1n.block

import net.checkm8ra1n.LaraCraft
import net.minecraft.block.Block
import net.minecraft.item.BlockItem
import net.minecraft.item.Item
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry

/**
 * Block registry for the mod. Blocks are declared here as `val`s and registered
 * when this object is initialized from [LaraCraft.onInitialize].
 */
object ModBlocks {

	/** Registers a block without an item form. */
	fun <T : Block> register(name: String, block: T): T =
		Registry.register(Registries.BLOCK, LaraCraft.id(name), block)

	/** Registers a block together with its [BlockItem]. */
	fun <T : Block> registerWithItem(name: String, block: T): T {
		register(name, block)
		Registry.register(Registries.ITEM, LaraCraft.id(name), BlockItem(block, Item.Settings()))
		return block
	}

	/** Forces class loading so that every block declared above is registered. */
	fun init() {}
}
