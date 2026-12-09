package net.checkm8ra1n.lock

import net.checkm8ra1n.block.ModBlockEntities
import net.checkm8ra1n.component.ModComponents
import net.checkm8ra1n.trigger.TargetHolder
import net.minecraft.block.BlockState
import net.minecraft.block.entity.BlockEntity
import net.minecraft.nbt.NbtCompound
import net.minecraft.registry.RegistryWrapper
import net.minecraft.util.math.BlockPos

/**
 * State of a keyhole: which lock id it needs, whether the key is used up, whether it has
 * already been opened, and the [targets] it fires when it is.
 */
class KeyholeBlockEntity(pos: BlockPos, state: BlockState) :
	BlockEntity(ModBlockEntities.KEYHOLE, pos, state), TargetHolder {

	/** Only keys with this lock id open the keyhole. */
	var lockId: String = ModComponents.DEFAULT_LOCK_ID

	/** When true the key is used up (creative players keep theirs). */
	var consumeKey: Boolean = true

	/** Set once a key has been used; the keyhole then ignores further keys until reset. */
	var opened: Boolean = false

	override val targets: MutableList<BlockPos> = mutableListOf()

	override fun writeNbt(nbt: NbtCompound, registryLookup: RegistryWrapper.WrapperLookup) {
		super.writeNbt(nbt, registryLookup)
		nbt.putString("LockId", lockId)
		nbt.putBoolean("ConsumeKey", consumeKey)
		nbt.putBoolean("Opened", opened)
		nbt.putLongArray("Targets", targets.map { it.asLong() }.toLongArray())
	}

	override fun readNbt(nbt: NbtCompound, registryLookup: RegistryWrapper.WrapperLookup) {
		super.readNbt(nbt, registryLookup)
		lockId = nbt.getString("LockId").ifEmpty { ModComponents.DEFAULT_LOCK_ID }
		consumeKey = if (nbt.contains("ConsumeKey")) nbt.getBoolean("ConsumeKey") else true
		opened = nbt.getBoolean("Opened")
		targets.clear()
		nbt.getLongArray("Targets").mapTo(targets) { BlockPos.fromLong(it) }
	}
}
