package net.checkm8ra1n.block

import com.mojang.serialization.MapCodec
import net.checkm8ra1n.sound.ModSounds
import net.checkm8ra1n.trigger.TriggerAction
import net.checkm8ra1n.trigger.TriggerTarget
import net.minecraft.block.Block
import net.minecraft.block.BlockRenderType
import net.minecraft.block.BlockState
import net.minecraft.block.Blocks
import net.minecraft.block.ShapeContext
import net.minecraft.block.entity.BlockEntity
import net.minecraft.block.BlockEntityProvider
import net.minecraft.block.enums.DoubleBlockHalf
import net.minecraft.entity.LivingEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.ItemPlacementContext
import net.minecraft.item.ItemStack
import net.minecraft.sound.SoundCategory
import net.minecraft.state.StateManager
import net.minecraft.state.property.BooleanProperty
import net.minecraft.state.property.EnumProperty
import net.minecraft.state.property.Properties
import net.minecraft.util.BlockRotation
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Direction
import net.minecraft.util.shape.VoxelShape
import net.minecraft.util.shape.VoxelShapes
import net.minecraft.world.BlockView
import net.minecraft.world.World
import net.minecraft.world.WorldAccess

/**
 * Sliding door with the Tomb Raider 2 "Door Venice" panel, driven by triggers.
 *
 * The door is 2 blocks wide and 2 blocks tall: four blocks that are placed and broken
 * together (one item places the whole door, extending to the player's right). The blocks
 * themselves are invisible: the whole panel is drawn by a block entity renderer on the origin
 * block, so it can turn as a single unit. Like in Tomb Raider 2 the door swings 90 degrees
 * around a vertical hinge at one end of the doorway, away from the player who placed it, so
 * the 2x2 area on that side of the doorway has to stay free.
 *
 * Properties: [AXIS] is the axis the panel runs along, [HALF] is the lower/upper row,
 * [POSITIVE_END] tells whether the block is at the positive (east/south) end of the door,
 * [HINGE_POSITIVE] whether the hinge is at the positive end and [SWING_POSITIVE] whether the
 * door swings toward the positive direction (east/south) of the axis perpendicular to the panel.
 *
 * Any of the four blocks can be linked to a trigger, but link only one per door:
 * with TOGGLE, a second link would undo the first.
 */
class Tr2DoorBlock(settings: Settings) : Block(settings), BlockEntityProvider, TriggerTarget {

	/** One of the four blocks of a door. */
	private data class Part(val pos: BlockPos, val upper: Boolean, val positiveEnd: Boolean)

	companion object {
		val CODEC: MapCodec<Tr2DoorBlock> = createCodec { Tr2DoorBlock(it) }

		val AXIS: EnumProperty<Direction.Axis> = Properties.HORIZONTAL_AXIS
		val HALF: EnumProperty<DoubleBlockHalf> = Properties.DOUBLE_BLOCK_HALF
		val POSITIVE_END: BooleanProperty = BooleanProperty.of("positive_end")
		val HINGE_POSITIVE: BooleanProperty = BooleanProperty.of("hinge_positive")
		val SWING_POSITIVE: BooleanProperty = BooleanProperty.of("swing_positive")
		val OPEN: BooleanProperty = Properties.OPEN

		/**
		 * Builds a full-height box given in the frame where the panel runs along X, mirrored
		 * into the Z frame (90 degrees around the block centre) when needed.
		 */
		private fun box(x1: Double, z1: Double, x2: Double, z2: Double, alongX: Boolean): VoxelShape =
			if (alongX) createCuboidShape(x1, 0.0, z1, x2, 16.0, z2)
			else createCuboidShape(16.0 - z2, 0.0, x1, 16.0 - z1, 16.0, x2)

		// The panel is 3 px thick and centred in the cell (z 6.5..9.5).
		private val CLOSED_X: VoxelShape = box(0.0, 6.5, 16.0, 9.5, true)
		private val CLOSED_Z: VoxelShape = box(0.0, 6.5, 16.0, 9.5, false)

		// Open: only a small post at the outer edge stays targetable, so the door can still be broken.
		private val POST_NEGATIVE_X: VoxelShape = box(0.0, 6.5, 2.0, 9.5, true)
		private val POST_POSITIVE_X: VoxelShape = box(14.0, 6.5, 16.0, 9.5, true)
		private val POST_NEGATIVE_Z: VoxelShape = box(0.0, 6.5, 2.0, 9.5, false)
		private val POST_POSITIVE_Z: VoxelShape = box(14.0, 6.5, 16.0, 9.5, false)

		private fun positiveDirection(axis: Direction.Axis): Direction =
			if (axis == Direction.Axis.X) Direction.EAST else Direction.SOUTH

		private fun otherAxis(axis: Direction.Axis): Direction.Axis =
			if (axis == Direction.Axis.X) Direction.Axis.Z else Direction.Axis.X
	}

	init {
		setDefaultState(
			stateManager.defaultState
				.with(AXIS, Direction.Axis.X)
				.with(HALF, DoubleBlockHalf.LOWER)
				.with(POSITIVE_END, false)
				.with(HINGE_POSITIVE, true)
				.with(SWING_POSITIVE, true)
				.with(OPEN, false)
		)
	}

	override fun getCodec(): MapCodec<out Block> = CODEC

	override fun appendProperties(builder: StateManager.Builder<Block, BlockState>) {
		builder.add(AXIS, HALF, POSITIVE_END, HINGE_POSITIVE, SWING_POSITIVE, OPEN)
	}

	/** The blocks are invisible, the door is drawn by the block entity renderer. */
	override fun getRenderType(state: BlockState): BlockRenderType = BlockRenderType.INVISIBLE

	/** Only the origin block carries a block entity (used for rendering). */
	override fun createBlockEntity(pos: BlockPos, state: BlockState): BlockEntity? =
		if (state.get(HALF) == DoubleBlockHalf.LOWER && !state.get(POSITIVE_END)) Tr2DoorBlockEntity(pos, state) else null

	// ---- Door geometry -------------------------------------------------------------------------

	/** The lower block at the negative end, from which the other three are derived. */
	private fun originOf(pos: BlockPos, state: BlockState): BlockPos {
		val lower = if (state.get(HALF) == DoubleBlockHalf.UPPER) pos.down() else pos
		return if (state.get(POSITIVE_END)) lower.offset(positiveDirection(state.get(AXIS)).opposite) else lower
	}

	private fun partsOf(origin: BlockPos, axis: Direction.Axis): List<Part> {
		val side = origin.offset(positiveDirection(axis))
		return listOf(
			Part(origin, upper = false, positiveEnd = false),
			Part(side, upper = false, positiveEnd = true),
			Part(origin.up(), upper = true, positiveEnd = false),
			Part(side.up(), upper = true, positiveEnd = true)
		)
	}

	private fun stateFor(part: Part, axis: Direction.Axis, hingePositive: Boolean, swingPositive: Boolean): BlockState =
		defaultState
			.with(AXIS, axis)
			.with(HALF, if (part.upper) DoubleBlockHalf.UPPER else DoubleBlockHalf.LOWER)
			.with(POSITIVE_END, part.positiveEnd)
			.with(HINGE_POSITIVE, hingePositive)
			.with(SWING_POSITIVE, swingPositive)
			.with(OPEN, false)

	// ---- Placement and removal -----------------------------------------------------------------

	override fun getPlacementState(ctx: ItemPlacementContext): BlockState? {
		val facing = ctx.horizontalPlayerFacing
		val axis = otherAxis(facing.axis)
		val extend = facing.rotateYClockwise()
		val extendsPositive = extend.direction == Direction.AxisDirection.POSITIVE

		val clicked = ctx.blockPos
		val origin = if (extendsPositive) clicked else clicked.offset(extend)
		val world = ctx.world

		if (world.isOutOfHeightLimit(origin.y + 1)) return null
		for (part in partsOf(origin, axis)) {
			if (part.pos != clicked && !world.getBlockState(part.pos).isReplaceable) return null
		}
		// The hinge is at the far end of the door (toward the player's right) and the door
		// swings away from the player, in the direction they are facing.
		val swingsPositive = facing.direction == Direction.AxisDirection.POSITIVE
		return stateFor(Part(clicked, upper = false, positiveEnd = !extendsPositive), axis, extendsPositive, swingsPositive)
	}

	override fun onPlaced(
		world: World,
		pos: BlockPos,
		state: BlockState,
		placer: LivingEntity?,
		itemStack: ItemStack
	) {
		super.onPlaced(world, pos, state, placer, itemStack)
		if (world.isClient) return

		val axis = state.get(AXIS)
		val hingePositive = state.get(HINGE_POSITIVE)
		val swingPositive = state.get(SWING_POSITIVE)
		for (part in partsOf(originOf(pos, state), axis)) {
			if (part.pos != pos) {
				world.setBlockState(part.pos, stateFor(part, axis, hingePositive, swingPositive), NOTIFY_LISTENERS or FORCE_STATE)
			}
		}
	}

	override fun onBreak(world: World, pos: BlockPos, state: BlockState, player: PlayerEntity): BlockState {
		if (!world.isClient) {
			// The door has no loot table: a single item is dropped here, whichever block is broken.
			if (!player.isCreative) dropStack(world, pos, ItemStack(this))

			for (part in partsOf(originOf(pos, state), state.get(AXIS))) {
				if (part.pos != pos && world.getBlockState(part.pos).isOf(this)) {
					world.setBlockState(part.pos, Blocks.AIR.defaultState, NOTIFY_LISTENERS or FORCE_STATE)
				}
			}
		}
		return super.onBreak(world, pos, state, player)
	}

	/** If one block is destroyed by other means (explosions, commands), the rest of the door goes with it. */
	override fun getStateForNeighborUpdate(
		state: BlockState,
		direction: Direction,
		neighborState: BlockState,
		world: WorldAccess,
		pos: BlockPos,
		neighborPos: BlockPos
	): BlockState {
		if (neighborState.isOf(this)) return state

		val isPartner = partsOf(originOf(pos, state), state.get(AXIS)).any { it.pos == neighborPos }
		return if (isPartner) Blocks.AIR.defaultState else state
	}

	@Suppress("OVERRIDE_DEPRECATION")
	override fun rotate(state: BlockState, rotation: BlockRotation): BlockState {
		val axis = state.get(AXIS)
		// Where do the positive directions along and across the panel end up after the rotation?
		val along = rotation.rotate(positiveDirection(axis))
		val across = rotation.rotate(positiveDirection(otherAxis(axis)))
		val flipAlong = along.direction == Direction.AxisDirection.NEGATIVE
		val flipAcross = across.direction == Direction.AxisDirection.NEGATIVE

		return state
			.with(AXIS, along.axis)
			.with(POSITIVE_END, state.get(POSITIVE_END) xor flipAlong)
			.with(HINGE_POSITIVE, state.get(HINGE_POSITIVE) xor flipAlong)
			.with(SWING_POSITIVE, state.get(SWING_POSITIVE) xor flipAcross)
	}

	// ---- Shapes --------------------------------------------------------------------------------

	override fun getOutlineShape(
		state: BlockState,
		world: BlockView,
		pos: BlockPos,
		context: ShapeContext
	): VoxelShape {
		val alongX = state.get(AXIS) == Direction.Axis.X
		if (!state.get(OPEN)) return if (alongX) CLOSED_X else CLOSED_Z

		val positive = state.get(POSITIVE_END)
		return when {
			alongX && positive -> POST_POSITIVE_X
			alongX -> POST_NEGATIVE_X
			positive -> POST_POSITIVE_Z
			else -> POST_NEGATIVE_Z
		}
	}

	override fun getCollisionShape(
		state: BlockState,
		world: BlockView,
		pos: BlockPos,
		context: ShapeContext
	): VoxelShape = when {
		state.get(OPEN) -> VoxelShapes.empty()
		state.get(AXIS) == Direction.Axis.X -> CLOSED_X
		else -> CLOSED_Z
	}

	// ---- Trigger target ------------------------------------------------------------------------

	override fun onTrigger(world: World, pos: BlockPos, action: TriggerAction) {
		val origin = world.getBlockState(pos)
		if (!origin.isOf(this)) return

		val open = when (action) {
			TriggerAction.ACTIVATE -> true
			TriggerAction.DEACTIVATE -> false
			TriggerAction.TOGGLE -> !origin.get(OPEN)
		}

		var changed = false
		for (part in partsOf(originOf(pos, origin), origin.get(AXIS))) {
			if (!world.isChunkLoaded(part.pos.x shr 4, part.pos.z shr 4)) continue
			val state = world.getBlockState(part.pos)
			if (state.isOf(this) && state.get(OPEN) != open) {
				world.setBlockState(part.pos, state.with(OPEN, open), NOTIFY_ALL)
				changed = true
			}
		}

		if (changed) {
			world.playSound(null, pos, ModSounds.DOOR2, SoundCategory.BLOCKS, 1.0f, 1.0f)
		}
	}
}
