package net.checkm8ra1n.switches

import com.mojang.serialization.MapCodec
import net.checkm8ra1n.item.TriggerWandItem
import net.checkm8ra1n.trigger.TriggerAction
import net.checkm8ra1n.trigger.TriggerManager
import net.checkm8ra1n.trigger.TriggerTarget
import net.minecraft.block.Block
import net.minecraft.block.BlockEntityProvider
import net.minecraft.block.BlockState
import net.minecraft.block.HorizontalFacingBlock
import net.minecraft.block.ShapeContext
import net.minecraft.block.WallMountedBlock
import net.minecraft.block.entity.BlockEntity
import net.minecraft.block.enums.BlockFace
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.ItemStack
import net.minecraft.sound.SoundCategory
import net.minecraft.sound.SoundEvents
import net.minecraft.state.StateManager
import net.minecraft.state.property.BooleanProperty
import net.minecraft.state.property.Properties
import net.minecraft.util.ActionResult
import net.minecraft.util.Hand
import net.minecraft.util.ItemActionResult
import net.minecraft.util.hit.BlockHitResult
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Direction
import net.minecraft.util.shape.VoxelShape
import net.minecraft.world.BlockView
import net.minecraft.world.World

/**
 * The Tomb Raider 2 wall switch: a button that works like a lever. Using it turns it on and it
 * stays on until it is used again (a lever with the model and placement of a stone button).
 *
 * It fires its linked targets (link them with the Trigger Wand): ACTIVATE when it is turned on
 * and DEACTIVATE when it is turned off. It also emits redstone while on, and it is a
 * [TriggerTarget] itself, so a trigger can turn it on or off. Switching it that way does not fire
 * its own targets, which avoids loops between linked switches.
 *
 * Placement, shapes and redstone follow the vanilla button.
 */
class Tr2SwitchBlock(settings: Settings) : WallMountedBlock(settings), BlockEntityProvider, TriggerTarget {

	companion object {
		val CODEC: MapCodec<Tr2SwitchBlock> = createCodec { Tr2SwitchBlock(it) }
		val POWERED: BooleanProperty = Properties.POWERED

		/** Direction the block is attached towards, as seen from the block (same rule as the vanilla button). */
		private fun attachedDirection(state: BlockState): Direction = when (state.get(WallMountedBlock.FACE)) {
			BlockFace.CEILING -> Direction.DOWN
			BlockFace.FLOOR -> Direction.UP
			else -> state.get(HorizontalFacingBlock.FACING)
		}
	}

	init {
		setDefaultState(
			stateManager.defaultState
				.with(HorizontalFacingBlock.FACING, Direction.NORTH)
				.with(WallMountedBlock.FACE, BlockFace.WALL)
				.with(POWERED, false)
		)
	}

	override fun getCodec(): MapCodec<out WallMountedBlock> = CODEC

	override fun appendProperties(builder: StateManager.Builder<Block, BlockState>) {
		builder.add(HorizontalFacingBlock.FACING, WallMountedBlock.FACE, POWERED)
	}

	override fun createBlockEntity(pos: BlockPos, state: BlockState): BlockEntity? = Tr2SwitchBlockEntity(pos, state)

	// ---- Shape (same boxes as the vanilla button: 2 px deep, 1 px when pressed) ----------------

	override fun getOutlineShape(
		state: BlockState,
		world: BlockView,
		pos: BlockPos,
		context: ShapeContext
	): VoxelShape {
		val depth = if (state.get(POWERED)) 1.0 else 2.0
		val facing = state.get(HorizontalFacingBlock.FACING)
		val alongX = facing.axis == Direction.Axis.X

		return when (state.get(WallMountedBlock.FACE)) {
			BlockFace.FLOOR ->
				if (alongX) createCuboidShape(6.0, 0.0, 5.0, 10.0, depth, 11.0)
				else createCuboidShape(5.0, 0.0, 6.0, 11.0, depth, 10.0)
			BlockFace.CEILING ->
				if (alongX) createCuboidShape(6.0, 16.0 - depth, 5.0, 10.0, 16.0, 11.0)
				else createCuboidShape(5.0, 16.0 - depth, 6.0, 11.0, 16.0, 10.0)
			else -> when (facing) {
				Direction.NORTH -> createCuboidShape(5.0, 6.0, 16.0 - depth, 11.0, 10.0, 16.0)
				Direction.SOUTH -> createCuboidShape(5.0, 6.0, 0.0, 11.0, 10.0, depth)
				Direction.EAST -> createCuboidShape(0.0, 6.0, 5.0, depth, 10.0, 11.0)
				else -> createCuboidShape(16.0 - depth, 6.0, 5.0, 16.0, 10.0, 11.0)
			}
		}
	}

	// ---- Use -----------------------------------------------------------------------------------

	/** Lets the Trigger Wand select the switch instead of toggling it. */
	override fun onUseWithItem(
		stack: ItemStack,
		state: BlockState,
		world: World,
		pos: BlockPos,
		player: PlayerEntity,
		hand: Hand,
		hit: BlockHitResult
	): ItemActionResult =
		if (stack.item is TriggerWandItem) ItemActionResult.SKIP_DEFAULT_BLOCK_INTERACTION
		else ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION

	override fun onUse(
		state: BlockState,
		world: World,
		pos: BlockPos,
		player: PlayerEntity,
		hit: BlockHitResult
	): ActionResult {
		if (world.isClient) return ActionResult.SUCCESS

		val powered = !state.get(POWERED)
		setPowered(state, world, pos, powered)

		val switch = world.getBlockEntity(pos) as? Tr2SwitchBlockEntity
		if (switch != null) {
			TriggerManager.fire(
				world,
				switch.targets,
				if (powered) TriggerAction.ACTIVATE else TriggerAction.DEACTIVATE
			)
		}
		return ActionResult.SUCCESS
	}

	override fun onTrigger(world: World, pos: BlockPos, action: TriggerAction) {
		val state = world.getBlockState(pos)
		if (!state.isOf(this)) return

		val powered = when (action) {
			TriggerAction.ACTIVATE -> true
			TriggerAction.DEACTIVATE -> false
			TriggerAction.TOGGLE -> !state.get(POWERED)
		}
		setPowered(state, world, pos, powered)
	}

	private fun setPowered(state: BlockState, world: World, pos: BlockPos, powered: Boolean) {
		if (state.get(POWERED) == powered) return

		world.setBlockState(pos, state.with(POWERED, powered), NOTIFY_ALL)
		updateNeighbors(state, world, pos)

		val sound = if (powered) SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON else SoundEvents.BLOCK_STONE_BUTTON_CLICK_OFF
		world.playSound(null, pos, sound, SoundCategory.BLOCKS, 0.3f, if (powered) 0.6f else 0.5f)
	}

	private fun updateNeighbors(state: BlockState, world: World, pos: BlockPos) {
		world.updateNeighborsAlways(pos, this)
		world.updateNeighborsAlways(pos.offset(attachedDirection(state).opposite), this)
	}

	override fun onStateReplaced(state: BlockState, world: World, pos: BlockPos, newState: BlockState, moved: Boolean) {
		if (!moved && !state.isOf(newState.block) && state.get(POWERED)) {
			updateNeighbors(state, world, pos)
		}
		super.onStateReplaced(state, world, pos, newState, moved)
	}

	// ---- Redstone (same as the vanilla button) -------------------------------------------------

	override fun emitsRedstonePower(state: BlockState): Boolean = true

	override fun getWeakRedstonePower(state: BlockState, world: BlockView, pos: BlockPos, direction: Direction): Int =
		if (state.get(POWERED)) 15 else 0

	override fun getStrongRedstonePower(state: BlockState, world: BlockView, pos: BlockPos, direction: Direction): Int =
		if (state.get(POWERED) && attachedDirection(state) == direction) 15 else 0
}
