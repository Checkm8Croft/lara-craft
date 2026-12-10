package net.checkm8ra1n.block

import net.checkm8ra1n.LaraCraft
import net.checkm8ra1n.lock.KeyholeBlockEntity
import net.checkm8ra1n.pickup.PickupBlockEntity
import net.checkm8ra1n.switches.Tr2SwitchBlockEntity
import net.checkm8ra1n.trigger.TriggerBlockEntity
import net.minecraft.block.entity.BlockEntity
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry

/**
 * Block entity type registry for the mod. Must be initialized after [ModBlocks],
 * since every block entity type is bound to one or more blocks.
 */
object ModBlockEntities {

	val TRIGGER_BLOCK: BlockEntityType<TriggerBlockEntity> = register(
		"trigger_block",
		BlockEntityType.Builder.create(::TriggerBlockEntity, ModBlocks.TRIGGER_BLOCK).build()
	)

	val KEYHOLE: BlockEntityType<KeyholeBlockEntity> = register(
		"keyhole",
		BlockEntityType.Builder.create(::KeyholeBlockEntity, ModBlocks.KEYHOLE1).build()
	)

	val TR2_SWITCH: BlockEntityType<Tr2SwitchBlockEntity> = register(
		"tr2_switch",
		BlockEntityType.Builder.create(::Tr2SwitchBlockEntity, ModBlocks.TR2_SWITCH).build()
	)

	val PICKUP: BlockEntityType<PickupBlockEntity> = register(
		"pickup",
		BlockEntityType.Builder.create(::PickupBlockEntity, ModBlocks.PICKUP).build()
	)

	/** Render-only block entity of the TR2 door origin block. */
	val TR2_DOOR: BlockEntityType<Tr2DoorBlockEntity> = register(
		"tr2_door",
		BlockEntityType.Builder.create(::Tr2DoorBlockEntity, ModBlocks.TR2_DOOR).build()
	)

	fun <T : BlockEntity> register(name: String, type: BlockEntityType<T>): BlockEntityType<T> =
		Registry.register(Registries.BLOCK_ENTITY_TYPE, LaraCraft.id(name), type)

	/** Forces class loading so that every type declared above is registered. */
	fun init() {}
}
