package net.checkm8ra1n.trigger

import net.minecraft.util.math.BlockPos
import net.minecraft.world.World

/**
 * Implemented by a [net.minecraft.block.Block] or a [net.minecraft.block.entity.BlockEntity]
 * that can be driven by a trigger (doors, traps, lights, ...).
 *
 * Only called on the logical server, see [TriggerManager.fire].
 */
interface TriggerTarget {
	fun onTrigger(world: World, pos: BlockPos, action: TriggerAction)
}
