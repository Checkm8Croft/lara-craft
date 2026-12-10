package net.checkm8ra1n.pickup

import com.mojang.serialization.MapCodec
import net.checkm8ra1n.block.ModBlockEntities
import net.checkm8ra1n.item.TriggerWandItem
import net.checkm8ra1n.trigger.TriggerMarkerDisplay
import net.minecraft.block.BlockRenderType
import net.minecraft.block.BlockState
import net.minecraft.block.BlockWithEntity
import net.minecraft.block.ShapeContext
import net.minecraft.block.entity.BlockEntity
import net.minecraft.block.entity.BlockEntityTicker
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.ItemStack
import net.minecraft.text.Text
import net.minecraft.util.ActionResult
import net.minecraft.util.Hand
import net.minecraft.util.ItemActionResult
import net.minecraft.util.hit.BlockHitResult
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.random.Random
import net.minecraft.util.shape.VoxelShape
import net.minecraft.world.BlockView
import net.minecraft.world.World

/**
 * Invisible, non-solid marker that hosts a [PickupBlockEntity]; the item it holds is drawn
 * floating in the cell by a block entity renderer.
 *
 * Setting it up: a creative player uses any item on the marker to put a copy of the held stack
 * inside (this also puts a collected pickup back); with an empty hand it shows what it holds.
 * Other players collect it by walking into it or using it. Targets are linked with the Trigger Wand.
 */
class PickupBlock(settings: Settings) : BlockWithEntity(settings) {

	companion object {
		val CODEC: MapCodec<PickupBlock> = createCodec { PickupBlock(it) }

		// Small box in the middle of the cell, enough to aim at and to select with the wand.
		private val SHAPE: VoxelShape = createCuboidShape(4.0, 2.0, 4.0, 12.0, 12.0, 12.0)
	}

	override fun getCodec(): MapCodec<out BlockWithEntity> = CODEC

	override fun createBlockEntity(pos: BlockPos, state: BlockState): BlockEntity = PickupBlockEntity(pos, state)

	override fun <T : BlockEntity> getTicker(
		world: World,
		state: BlockState,
		type: BlockEntityType<T>
	): BlockEntityTicker<T>? {
		if (world.isClient) return null
		return validateTicker(type, ModBlockEntities.PICKUP) { w, _, _, entity -> entity.serverTick(w) }
	}

	override fun getRenderType(state: BlockState): BlockRenderType = BlockRenderType.INVISIBLE

	override fun getOutlineShape(
		state: BlockState,
		world: BlockView,
		pos: BlockPos,
		context: ShapeContext
	): VoxelShape = SHAPE

	override fun onUseWithItem(
		stack: ItemStack,
		state: BlockState,
		world: World,
		pos: BlockPos,
		player: PlayerEntity,
		hand: Hand,
		hit: BlockHitResult
	): ItemActionResult {
		if (stack.isEmpty) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
		// The Trigger Wand must reach its own use handler (selecting the pickup to link targets).
		if (stack.item is TriggerWandItem) return ItemActionResult.SKIP_DEFAULT_BLOCK_INTERACTION
		if (!player.isCreative) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
		if (world.isClient) return ItemActionResult.SUCCESS

		val pickup = world.getBlockEntity(pos) as? PickupBlockEntity ?: return ItemActionResult.FAIL
		pickup.setStack(stack.copy())
		player.sendMessage(Text.translatable("message.lara-craft.pickup.set", stack.count, stack.name), true)
		return ItemActionResult.SUCCESS
	}

	override fun onUse(
		state: BlockState,
		world: World,
		pos: BlockPos,
		player: PlayerEntity,
		hit: BlockHitResult
	): ActionResult {
		if (world.isClient) return ActionResult.SUCCESS

		val pickup = world.getBlockEntity(pos) as? PickupBlockEntity ?: return ActionResult.FAIL
		if (player.isCreative) {
			// Builders only look: collecting would hide the pickup they are editing.
			val stack = pickup.stack
			val message = if (stack.isEmpty) {
				Text.translatable("message.lara-craft.pickup.empty")
			} else {
				Text.translatable("message.lara-craft.pickup.contents", stack.count, stack.name)
			}
			player.sendMessage(message, true)
		} else {
			pickup.collect(world, player)
		}
		return ActionResult.SUCCESS
	}

	/** Sparks while a Trigger Wand is held, so the otherwise invisible marker can be found. */
	override fun randomDisplayTick(state: BlockState, world: World, pos: BlockPos, random: Random) {
		if (world.isClient) TriggerMarkerDisplay.hook?.invoke(world, pos, random)
	}
}
