package net.checkm8ra1n.lock

import com.mojang.serialization.MapCodec
import net.checkm8ra1n.block.ModBlockEntities
import net.checkm8ra1n.component.ModComponents
import net.checkm8ra1n.item.KeyItem
import net.checkm8ra1n.item.TriggerWandItem
import net.checkm8ra1n.trigger.TriggerAction
import net.checkm8ra1n.trigger.TriggerManager
import net.minecraft.block.Block
import net.minecraft.block.BlockRenderType
import net.minecraft.block.BlockState
import net.minecraft.block.BlockWithEntity
import net.minecraft.block.ShapeContext
import net.minecraft.block.entity.BlockEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.ItemPlacementContext
import net.minecraft.item.ItemStack
import net.minecraft.sound.SoundCategory
import net.minecraft.sound.SoundEvents
import net.minecraft.state.StateManager
import net.minecraft.state.property.EnumProperty
import net.minecraft.state.property.Properties
import net.minecraft.text.Text
import net.minecraft.util.ActionResult
import net.minecraft.util.BlockRotation
import net.minecraft.util.Hand
import net.minecraft.util.ItemActionResult
import net.minecraft.util.hit.BlockHitResult
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Direction
import net.minecraft.util.shape.VoxelShape
import net.minecraft.world.BlockView
import net.minecraft.world.World

/**
 * Wall-mounted keyhole. It is placed against the wall it is clicked on and faces away from it.
 * Using a [KeyItem] with the matching lock id fires the linked targets (ACTIVATE).
 *
 * The block is invisible: the keyhole OBJ model is drawn by a block entity renderer.
 */
class KeyholeBlock(settings: Settings) : BlockWithEntity(settings) {

	companion object {
		val CODEC: MapCodec<KeyholeBlock> = createCodec { KeyholeBlock(it) }
		val FACING: EnumProperty<Direction> = Properties.HORIZONTAL_FACING

		// A small plate against the wall, bigger than the model so it is easy to aim at.
		private val SHAPE_SOUTH: VoxelShape = createCuboidShape(4.0, 4.0, 0.0, 12.0, 12.0, 2.0)
		private val SHAPE_NORTH: VoxelShape = createCuboidShape(4.0, 4.0, 14.0, 12.0, 12.0, 16.0)
		private val SHAPE_EAST: VoxelShape = createCuboidShape(0.0, 4.0, 4.0, 2.0, 12.0, 12.0)
		private val SHAPE_WEST: VoxelShape = createCuboidShape(14.0, 4.0, 4.0, 16.0, 12.0, 12.0)
	}

	init {
		setDefaultState(stateManager.defaultState.with(FACING, Direction.NORTH))
	}

	override fun getCodec(): MapCodec<out BlockWithEntity> = CODEC

	override fun appendProperties(builder: StateManager.Builder<Block, BlockState>) {
		builder.add(FACING)
	}

	override fun createBlockEntity(pos: BlockPos, state: BlockState): BlockEntity =
		KeyholeBlockEntity(pos, state)

	override fun getRenderType(state: BlockState): BlockRenderType = BlockRenderType.INVISIBLE

	/** Only placeable against the side of a block: the keyhole faces the side that was clicked. */
	override fun getPlacementState(ctx: ItemPlacementContext): BlockState? {
		val side = ctx.side
		if (side.axis.isVertical) return null
		return defaultState.with(FACING, side)
	}

	@Suppress("OVERRIDE_DEPRECATION")
	override fun rotate(state: BlockState, rotation: BlockRotation): BlockState =
		state.with(FACING, rotation.rotate(state.get(FACING)))

	override fun getOutlineShape(
		state: BlockState,
		world: BlockView,
		pos: BlockPos,
		context: ShapeContext
	): VoxelShape = when (state.get(FACING)) {
		Direction.SOUTH -> SHAPE_SOUTH
		Direction.EAST -> SHAPE_EAST
		Direction.WEST -> SHAPE_WEST
		else -> SHAPE_NORTH
	}

	/**
	 * Only keys are handled here: anything else (the Trigger Wand, blocks, an empty hand) is
	 * passed on, so the wand can still select the keyhole and [onUse] can show a hint.
	 */
	override fun onUseWithItem(
		stack: ItemStack,
		state: BlockState,
		world: World,
		pos: BlockPos,
		player: PlayerEntity,
		hand: Hand,
		hit: BlockHitResult
	): ItemActionResult {
		// The Trigger Wand must reach its own use handler (selecting the keyhole), so onUse is skipped for it.
		if (stack.item is TriggerWandItem) return ItemActionResult.SKIP_DEFAULT_BLOCK_INTERACTION
		if (stack.item !is KeyItem) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
		if (world.isClient) return ItemActionResult.SUCCESS

		val keyhole = world.getBlockEntity(pos) as? KeyholeBlockEntity ?: return ItemActionResult.FAIL

		if (keyhole.opened) {
			message(player, "already_open")
			return ItemActionResult.SUCCESS
		}

		val keyLock = stack.getOrDefault(ModComponents.LOCK_ID, ModComponents.DEFAULT_LOCK_ID)
		if (keyLock != keyhole.lockId) {
			message(player, "wrong_key")
			return ItemActionResult.SUCCESS
		}

		if (keyhole.consumeKey && !player.isCreative) stack.decrement(1)
		keyhole.opened = true
		keyhole.markDirty()

		world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 1.0f, 1.0f)
		message(player, "unlocked")
		TriggerManager.fire(world, keyhole.targets, TriggerAction.ACTIVATE)
		return ItemActionResult.SUCCESS
	}

	/** Empty hand: tell the player what the keyhole needs. */
	override fun onUse(
		state: BlockState,
		world: World,
		pos: BlockPos,
		player: PlayerEntity,
		hit: BlockHitResult
	): ActionResult {
		if (world.isClient) return ActionResult.SUCCESS

		val keyhole = world.getBlockEntity(pos) as? KeyholeBlockEntity
		message(player, if (keyhole?.opened == true) "already_open" else "needs_key")
		return ActionResult.SUCCESS
	}

	private fun message(player: PlayerEntity, key: String) {
		player.sendMessage(Text.translatable("message.lara-craft.keyhole.$key"), true)
	}
}
