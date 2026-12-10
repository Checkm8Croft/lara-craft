package net.checkm8ra1n.block

import net.checkm8ra1n.LaraCraft
import net.checkm8ra1n.lock.KeyholeBlock
import net.checkm8ra1n.pickup.PickupBlock
import net.checkm8ra1n.switches.Tr2SwitchBlock
import net.checkm8ra1n.trigger.TriggerBlock
import net.minecraft.block.AbstractBlock
import net.minecraft.block.Block
import net.minecraft.block.piston.PistonBehavior
import net.minecraft.item.BlockItem
import net.minecraft.item.Item
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry

/**
 * Block registry for the mod. Blocks are declared here as `val`s and registered
 * when this object is initialized from [LaraCraft.onInitialize].
 */
object ModBlocks {

	/** Invisible marker that turns the cell it occupies into a trigger. Unbreakable outside creative. */
	val TRIGGER_BLOCK: TriggerBlock = registerWithItem(
		"trigger_block",
		TriggerBlock(
			AbstractBlock.Settings.create()
				.strength(-1.0f, 3600000.0f)
				.noCollision()
				.nonOpaque()
				.dropsNothing()
		)
	)

	/** TR2 sliding door (2x2 blocks) opened and closed by triggers. Has no loot table: it drops itself in onBreak. */
	val TR2_DOOR: Tr2DoorBlock = registerWithItem(
		"tr2_door",
		Tr2DoorBlock(
			AbstractBlock.Settings.create()
				.strength(5.0f, 6.0f)
				.nonOpaque()
				.dropsNothing()
		)
	)

	/** Wall-mounted keyhole opened with a key; drawn from an OBJ model. */
	val KEYHOLE1: KeyholeBlock = registerWithItem(
		"keyhole1",
		KeyholeBlock(
			AbstractBlock.Settings.create()
				.strength(2.0f, 6.0f)
				.noCollision()
				.nonOpaque()
		)
	)

	/** TR2 wall switch: a button that stays on until used again, and fires its linked targets. */
	val TR2_SWITCH: Tr2SwitchBlock = registerWithItem(
		"tr2_switch",
		Tr2SwitchBlock(
			AbstractBlock.Settings.create()
				.noCollision()
				.strength(0.5f)
				.pistonBehavior(PistonBehavior.DESTROY)
		)
	)

	/** Invisible marker holding an item that floats in its cell until a player collects it. */
	val PICKUP: PickupBlock = registerWithItem(
		"pickup",
		PickupBlock(
			AbstractBlock.Settings.create()
				.strength(-1.0f, 3600000.0f)
				.noCollision()
				.nonOpaque()
				.dropsNothing()
		)
	)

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
