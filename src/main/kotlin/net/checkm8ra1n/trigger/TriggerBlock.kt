package net.checkm8ra1n.trigger

import com.mojang.serialization.MapCodec
import net.checkm8ra1n.block.ModBlockEntities
import net.minecraft.block.Block
import net.minecraft.block.BlockRenderType
import net.minecraft.block.BlockState
import net.minecraft.block.BlockWithEntity
import net.minecraft.block.entity.BlockEntity
import net.minecraft.block.entity.BlockEntityTicker
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.state.StateManager
import net.minecraft.state.property.BooleanProperty
import net.minecraft.state.property.Properties
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Direction
import net.minecraft.util.math.random.Random
import net.minecraft.world.BlockView
import net.minecraft.world.World

/**
 * Invisible, non-solid marker block that hosts a [TriggerBlockEntity].
 * Place it in the air cell above the floor tile that should act as a trigger.
 */
class TriggerBlock(settings: Settings) : BlockWithEntity(settings) {

	companion object {
		val CODEC: MapCodec<TriggerBlock> = createCodec { TriggerBlock(it) }
		val POWERED: BooleanProperty = Properties.POWERED
	}

	init {
		setDefaultState(stateManager.defaultState.with(POWERED, false))
	}

	override fun getCodec(): MapCodec<out BlockWithEntity> = CODEC

	override fun createBlockEntity(pos: BlockPos, state: BlockState): BlockEntity =
		TriggerBlockEntity(pos, state)

	override fun <T : BlockEntity> getTicker(
		world: World,
		state: BlockState,
		type: BlockEntityType<T>
	): BlockEntityTicker<T>? {
		if (world.isClient) return null
		return validateTicker(type, ModBlockEntities.TRIGGER_BLOCK) { w, p, s, entity ->
			entity.serverTick(w, p, s)
		}
	}

	override fun getRenderType(state: BlockState): BlockRenderType = BlockRenderType.INVISIBLE

	override fun appendProperties(builder: StateManager.Builder<Block, BlockState>) {
		builder.add(POWERED)
	}

	override fun emitsRedstonePower(state: BlockState): Boolean = true

	override fun getWeakRedstonePower(
		state: BlockState,
		world: BlockView,
		pos: BlockPos,
		direction: Direction
	): Int = if (state.get(POWERED)) 15 else 0

	override fun randomDisplayTick(state: BlockState, world: World, pos: BlockPos, random: Random) {
		if (world.isClient) TriggerMarkerDisplay.hook?.invoke(world, pos, random)
	}
}
