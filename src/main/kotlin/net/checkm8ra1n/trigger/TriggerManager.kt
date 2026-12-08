package net.checkm8ra1n.trigger

import net.minecraft.util.math.BlockPos
import net.minecraft.world.World

/**
 * Server-side entry point of the trigger system: dispatches an [TriggerAction]
 * to every [TriggerTarget] found at the given positions.
 *
 * Positions in unloaded chunks are skipped. Chained triggers (a target that fires
 * another trigger) are not guarded against loops yet.
 */
object TriggerManager {

	fun fire(world: World, targets: Collection<BlockPos>, action: TriggerAction) {
		if (world.isClient) return

		for (pos in targets) {
			if (!world.isChunkLoaded(pos.x shr 4, pos.z shr 4)) continue

			(world.getBlockState(pos).block as? TriggerTarget)?.onTrigger(world, pos, action)
			(world.getBlockEntity(pos) as? TriggerTarget)?.onTrigger(world, pos, action)
		}
	}
}
