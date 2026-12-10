package net.checkm8ra1n.pickup

import net.checkm8ra1n.block.ModBlockEntities
import net.checkm8ra1n.trigger.TargetHolder
import net.checkm8ra1n.trigger.TriggerAction
import net.checkm8ra1n.trigger.TriggerManager
import net.minecraft.block.Block
import net.minecraft.block.BlockState
import net.minecraft.block.entity.BlockEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NbtCompound
import net.minecraft.network.listener.ClientPlayPacketListener
import net.minecraft.network.packet.Packet
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket
import net.minecraft.registry.RegistryWrapper
import net.minecraft.sound.SoundCategory
import net.minecraft.sound.SoundEvents
import net.minecraft.text.Text
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Box
import net.minecraft.world.World

/**
 * A collectable item floating in the world, like the pickups of Tomb Raider. It holds the
 * [stack] it gives and the [targets] it fires (ACTIVATE) when collected. Collecting hides it
 * (the configuration stays; putting an item in again with [setStack] puts it back).
 *
 * The stack and the collected flag are synced to clients, so the renderer can draw the item.
 */
class PickupBlockEntity(pos: BlockPos, state: BlockState) :
	BlockEntity(ModBlockEntities.PICKUP, pos, state), TargetHolder {

	companion object {
		/** The proximity check runs every this many ticks. */
		const val CHECK_INTERVAL = 4

		/** How far from the block's cell a player still picks the item up. */
		const val PICKUP_RANGE = 0.25
	}

	/** What the pickup gives, components included (for example a key's lock id). */
	var stack: ItemStack = ItemStack.EMPTY
		private set

	var collected: Boolean = false
		private set

	override val targets: MutableList<BlockPos> = mutableListOf()

	fun setStack(newStack: ItemStack) {
		stack = newStack
		collected = false
		changed()
	}

	/** Saves the block entity and sends the new state to nearby clients. */
	private fun changed() {
		markDirty()
		world?.updateListeners(pos, cachedState, cachedState, Block.NOTIFY_LISTENERS)
	}

	fun serverTick(world: World) {
		if (collected || stack.isEmpty) return
		if (world.time % CHECK_INTERVAL != 0L) return

		// Creative players are skipped so editing a map does not collect the items by walking past them.
		val player = world.getEntitiesByClass(PlayerEntity::class.java, Box(pos).expand(PICKUP_RANGE)) {
			!it.isSpectator && !it.isCreative && it.isAlive
		}.firstOrNull() ?: return

		collect(world, player)
	}

	/** Gives the item to [player], hides the pickup and fires the targets. */
	fun collect(world: World, player: PlayerEntity) {
		if (collected || stack.isEmpty || world.isClient) return

		collected = true
		player.giveItemStack(stack.copy())
		world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.4f, 1.2f)
		player.sendMessage(Text.translatable("message.lara-craft.pickup.collected", stack.name), true)
		changed()

		TriggerManager.fire(world, targets, TriggerAction.ACTIVATE)
	}

	override fun writeNbt(nbt: NbtCompound, registryLookup: RegistryWrapper.WrapperLookup) {
		super.writeNbt(nbt, registryLookup)
		if (!stack.isEmpty) nbt.put("Item", stack.encode(registryLookup))
		nbt.putBoolean("Collected", collected)
		nbt.putLongArray("Targets", targets.map { it.asLong() }.toLongArray())
	}

	override fun readNbt(nbt: NbtCompound, registryLookup: RegistryWrapper.WrapperLookup) {
		super.readNbt(nbt, registryLookup)
		stack = if (nbt.contains("Item")) {
			ItemStack.fromNbt(registryLookup, nbt.get("Item")).orElse(ItemStack.EMPTY)
		} else {
			ItemStack.EMPTY
		}
		collected = nbt.getBoolean("Collected")
		targets.clear()
		nbt.getLongArray("Targets").mapTo(targets) { BlockPos.fromLong(it) }
	}

	override fun toUpdatePacket(): Packet<ClientPlayPacketListener>? = BlockEntityUpdateS2CPacket.create(this)

	override fun toInitialChunkDataNbt(registryLookup: RegistryWrapper.WrapperLookup): NbtCompound =
		createNbt(registryLookup)
}
