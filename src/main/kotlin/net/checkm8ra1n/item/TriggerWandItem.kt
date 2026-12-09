package net.checkm8ra1n.item

import net.checkm8ra1n.component.ModComponents
import net.checkm8ra1n.trigger.TargetHolder
import net.checkm8ra1n.trigger.WandSelection
import net.minecraft.block.BlockState
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.Item
import net.minecraft.item.ItemUsageContext
import net.minecraft.text.Text
import net.minecraft.util.ActionResult
import net.minecraft.util.math.BlockPos
import net.minecraft.world.World

/**
 * Editor tool for the trigger system.
 *
 * - Use on a trigger marker or a keyhole: selects it.
 * - Use on any other block while one is selected: links or unlinks it as a target.
 *
 * Everything else is configured with `/laracraft trigger` and `/laracraft lock`.
 */
class TriggerWandItem(settings: Settings) : Item(settings) {

	override fun useOnBlock(context: ItemUsageContext): ActionResult {
		val world = context.world
		val player = context.player ?: return ActionResult.PASS
		if (world.isClient) return ActionResult.SUCCESS

		if (!player.isCreativeLevelTwoOp) {
			message(player, "no_permission")
			return ActionResult.FAIL
		}

		val stack = context.stack
		val clicked = context.blockPos

		if (world.getBlockEntity(clicked) is TargetHolder) {
			stack.set(ModComponents.TRIGGER_SELECTION, clicked)
			message(player, "selected", clicked.toShortString())
			return ActionResult.SUCCESS
		}

		val selection = stack.get(ModComponents.TRIGGER_SELECTION)
		val holder = selection?.let { world.getBlockEntity(it) as? TargetHolder }
		if (holder == null) {
			if (selection != null) stack.remove(ModComponents.TRIGGER_SELECTION)
			message(player, "none_selected")
			return ActionResult.SUCCESS
		}

		if (holder.targets.remove(clicked)) {
			message(player, "unlinked", clicked.toShortString())
		} else {
			holder.targets.add(clicked)
			message(player, "linked", clicked.toShortString())
		}
		WandSelection.save(holder)
		return ActionResult.SUCCESS
	}

	/** Stops the wand from breaking blocks in creative mode. */
	override fun canMine(state: BlockState, world: World, pos: BlockPos, miner: PlayerEntity): Boolean = false

	private fun message(player: PlayerEntity, key: String, vararg args: Any) {
		player.sendMessage(Text.translatable("message.lara-craft.trigger_wand.$key", *args), true)
	}
}
