package net.checkm8ra1n.trigger

import net.checkm8ra1n.component.ModComponents
import net.minecraft.block.entity.BlockEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.util.math.BlockPos

/**
 * A block entity that fires other blocks: a trigger marker or a keyhole. The Trigger Wand
 * selects any holder and links or unlinks its [targets].
 */
interface TargetHolder {
	val targets: MutableList<BlockPos>
}

/** Finds the [TargetHolder] selected by the Trigger Wand held by a player. */
object WandSelection {

	fun find(player: PlayerEntity): TargetHolder? {
		for (stack in listOf(player.mainHandStack, player.offHandStack)) {
			val pos = stack.get(ModComponents.TRIGGER_SELECTION) ?: continue
			val holder = player.world.getBlockEntity(pos) as? TargetHolder
			if (holder != null) return holder
		}
		return null
	}

	/** Marks the block entity of [holder] as changed so the new targets are saved. */
	fun save(holder: TargetHolder) {
		(holder as? BlockEntity)?.markDirty()
	}
}
