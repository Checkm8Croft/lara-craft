package net.checkm8ra1n.trigger

import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.random.Random
import net.minecraft.world.World

/**
 * Bridge that lets the common [TriggerBlock] draw its editor markers without
 * referencing client-only classes. The client entrypoint sets [hook].
 */
object TriggerMarkerDisplay {
	@JvmField
	var hook: ((World, BlockPos, Random) -> Unit)? = null
}
