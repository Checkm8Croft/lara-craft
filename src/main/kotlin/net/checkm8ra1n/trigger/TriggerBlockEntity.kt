package net.checkm8ra1n.trigger

import net.checkm8ra1n.block.ModBlockEntities
import net.minecraft.block.Block
import net.minecraft.block.BlockState
import net.minecraft.block.entity.BlockEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.nbt.NbtCompound
import net.minecraft.registry.Registries
import net.minecraft.registry.RegistryWrapper
import net.minecraft.server.command.CommandOutput
import net.minecraft.server.command.ServerCommandSource
import net.minecraft.server.world.ServerWorld
import net.minecraft.sound.SoundCategory
import net.minecraft.text.Text
import net.minecraft.util.Identifier
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Box
import net.minecraft.util.math.Vec2f
import net.minecraft.util.math.Vec3d
import net.minecraft.world.World

/**
 * State and logic of a trigger marker. The marker occupies the cell a player has to
 * walk into (the air cell above the floor), like a floor sector in Tomb Raider.
 *
 * Besides driving its [targets], the trigger emits a redstone signal while a player
 * stands in the cell (or while the [timerTicks] countdown is running).
 */
class TriggerBlockEntity(pos: BlockPos, state: BlockState) :
	BlockEntity(ModBlockEntities.TRIGGER_BLOCK, pos, state), TargetHolder {

	companion object {
		/** The occupancy check runs every this many ticks. */
		const val CHECK_INTERVAL = 2
	}

	var type: TriggerType = TriggerType.TRIGGER
	var action: TriggerAction = TriggerAction.ACTIVATE

	/** When true the trigger only fires the first time it is entered. */
	var oneShot: Boolean = false

	/** When above 0, the inverse action is fired this many ticks after the trigger fired. */
	var timerTicks: Int = 0

	/** Optional function (e.g. `lara-craft:secret`) run when the trigger fires; blank for none. */
	var functionId: String = ""

	/** Optional sound event id played when the trigger fires; blank for none. */
	var soundId: String = ""

	override val targets: MutableList<BlockPos> = mutableListOf()

	private var occupied = false
	private var fired = false
	private var timerLeft = 0

	/** The action fired when the trigger is entered. */
	private fun entryAction(): TriggerAction =
		if (type == TriggerType.ANTI) action.inverse() else action

	fun serverTick(world: World, pos: BlockPos, state: BlockState) {
		if (world.time % CHECK_INTERVAL != 0L) return

		val present = isOccupied(world, pos)
		val entered = present && !occupied
		if (present != occupied) {
			occupied = present
			markDirty()
		}

		if (entered) {
			onEnter(world, pos)
		} else if (timerLeft > 0) {
			timerLeft -= CHECK_INTERVAL
			if (timerLeft <= 0) {
				timerLeft = 0
				TriggerManager.fire(world, targets, entryAction().inverse())
				markDirty()
			}
		}

		val powered = occupied || timerLeft > 0
		if (state.get(TriggerBlock.POWERED) != powered) {
			world.setBlockState(pos, state.with(TriggerBlock.POWERED, powered), Block.NOTIFY_ALL)
		}
	}

	private fun isOccupied(world: World, pos: BlockPos): Boolean {
		// HEAVY needs pushable blocks, which do not exist yet.
		if (type == TriggerType.HEAVY) return false

		return world.getEntitiesByClass(PlayerEntity::class.java, Box(pos)) {
			!it.isSpectator && (type != TriggerType.PAD || it.isOnGround)
		}.isNotEmpty()
	}

	private fun onEnter(world: World, pos: BlockPos) {
		if (oneShot && fired) return
		fired = true

		if (timerTicks > 0) timerLeft = timerTicks

		TriggerManager.fire(world, targets, entryAction())
		runFunction(world, pos)
		playSound(world, pos)
		markDirty()
	}

	private fun runFunction(world: World, pos: BlockPos) {
		if (functionId.isBlank()) return
		val serverWorld = world as? ServerWorld ?: return
		val server = serverWorld.server
		val name = "Lara Craft Trigger"
		val source = ServerCommandSource(
			CommandOutput.DUMMY,
			Vec3d.ofCenter(pos),
			Vec2f.ZERO,
			serverWorld,
			2,
			name,
			Text.literal(name),
			server,
			null
		).withSilent()
		server.commandManager.executeWithPrefix(source, "function $functionId")
	}

	private fun playSound(world: World, pos: BlockPos) {
		if (soundId.isBlank()) return
		val id = Identifier.tryParse(soundId) ?: return
		Registries.SOUND_EVENT.getOrEmpty(id).ifPresent {
			world.playSound(null, pos, it, SoundCategory.BLOCKS, 1.0f, 1.0f)
		}
	}

	override fun writeNbt(nbt: NbtCompound, registryLookup: RegistryWrapper.WrapperLookup) {
		super.writeNbt(nbt, registryLookup)
		nbt.putString("Type", type.name)
		nbt.putString("Action", action.name)
		nbt.putBoolean("OneShot", oneShot)
		nbt.putInt("Timer", timerTicks)
		nbt.putString("Function", functionId)
		nbt.putString("Sound", soundId)
		nbt.putLongArray("Targets", targets.map { it.asLong() }.toLongArray())
		nbt.putBoolean("Occupied", occupied)
		nbt.putBoolean("Fired", fired)
		nbt.putInt("TimerLeft", timerLeft)
	}

	override fun readNbt(nbt: NbtCompound, registryLookup: RegistryWrapper.WrapperLookup) {
		super.readNbt(nbt, registryLookup)
		type = TriggerType.entries.firstOrNull { it.name == nbt.getString("Type") } ?: TriggerType.TRIGGER
		action = TriggerAction.entries.firstOrNull { it.name == nbt.getString("Action") } ?: TriggerAction.ACTIVATE
		oneShot = nbt.getBoolean("OneShot")
		timerTicks = nbt.getInt("Timer")
		functionId = nbt.getString("Function")
		soundId = nbt.getString("Sound")
		targets.clear()
		nbt.getLongArray("Targets").mapTo(targets) { BlockPos.fromLong(it) }
		occupied = nbt.getBoolean("Occupied")
		fired = nbt.getBoolean("Fired")
		timerLeft = nbt.getInt("TimerLeft")
	}
}
