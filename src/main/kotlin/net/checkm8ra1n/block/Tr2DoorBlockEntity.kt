package net.checkm8ra1n.block

import net.minecraft.block.entity.BlockEntity
import net.minecraft.block.BlockState
import net.minecraft.util.math.BlockPos

/**
 * Lives on the origin block (lower, negative end) of a [Tr2DoorBlock] only. It carries no
 * saved data: it exists so the client can draw the door as one animated 2x2 panel.
 */
class Tr2DoorBlockEntity(pos: BlockPos, state: BlockState) :
	BlockEntity(ModBlockEntities.TR2_DOOR, pos, state) {

	/** Client-only animation progress: 0 = closed, 1 = fully open. Negative until first rendered. */
	@JvmField
	var progress: Float = -1.0f

	/** Client-only: world time (ticks, with partial tick) of the last animation update. */
	@JvmField
	var lastTime: Float = 0.0f
}
