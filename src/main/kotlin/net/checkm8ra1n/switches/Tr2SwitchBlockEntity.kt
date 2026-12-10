package net.checkm8ra1n.switches

import net.checkm8ra1n.block.ModBlockEntities
import net.checkm8ra1n.trigger.TargetHolder
import net.minecraft.block.BlockState
import net.minecraft.block.entity.BlockEntity
import net.minecraft.nbt.NbtCompound
import net.minecraft.registry.RegistryWrapper
import net.minecraft.util.math.BlockPos

/** Holds the targets a [Tr2SwitchBlock] fires when it is switched on or off. */
class Tr2SwitchBlockEntity(pos: BlockPos, state: BlockState) :
	BlockEntity(ModBlockEntities.TR2_SWITCH, pos, state), TargetHolder {

	override val targets: MutableList<BlockPos> = mutableListOf()

	override fun writeNbt(nbt: NbtCompound, registryLookup: RegistryWrapper.WrapperLookup) {
		super.writeNbt(nbt, registryLookup)
		nbt.putLongArray("Targets", targets.map { it.asLong() }.toLongArray())
	}

	override fun readNbt(nbt: NbtCompound, registryLookup: RegistryWrapper.WrapperLookup) {
		super.readNbt(nbt, registryLookup)
		targets.clear()
		nbt.getLongArray("Targets").mapTo(targets) { BlockPos.fromLong(it) }
	}
}
