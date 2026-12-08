package net.checkm8ra1n.trigger

import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.checkm8ra1n.component.ModComponents
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.command.argument.IdentifierArgumentType
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.server.command.CommandManager
import net.minecraft.server.command.ServerCommandSource
import net.minecraft.text.Text

/**
 * `/laracraft trigger ...`: configures the trigger currently selected with the Trigger Wand
 * (held in the main hand or the off hand).
 */
object TriggerCommand {

	fun register() {
		CommandRegistrationCallback.EVENT.register { dispatcher, _, _ ->
			dispatcher.register(
				CommandManager.literal("laracraft")
					.requires { it.hasPermissionLevel(2) }
					.then(buildTriggerNode())
			)
		}
	}

	private fun buildTriggerNode(): LiteralArgumentBuilder<ServerCommandSource> {
		val root = CommandManager.literal("trigger")

		root.then(CommandManager.literal("info").executes { ctx ->
			edit(ctx) { it.describe() }
		})

		val type = CommandManager.literal("type")
		TriggerType.entries.forEach { t ->
			type.then(CommandManager.literal(t.name.lowercase()).executes { ctx ->
				edit(ctx) {
					it.type = t
					Text.literal("Trigger type set to ${t.name.lowercase()}")
				}
			})
		}
		root.then(type)

		val action = CommandManager.literal("action")
		TriggerAction.entries.forEach { a ->
			action.then(CommandManager.literal(a.name.lowercase()).executes { ctx ->
				edit(ctx) {
					it.action = a
					Text.literal("Trigger action set to ${a.name.lowercase()}")
				}
			})
		}
		root.then(action)

		root.then(
			CommandManager.literal("oneshot").then(
				CommandManager.argument("value", BoolArgumentType.bool()).executes { ctx ->
					val value = BoolArgumentType.getBool(ctx, "value")
					edit(ctx) {
						it.oneShot = value
						Text.literal("One-shot set to $value")
					}
				}
			)
		)

		root.then(
			CommandManager.literal("timer").then(
				CommandManager.argument("ticks", IntegerArgumentType.integer(0, 24000)).executes { ctx ->
					val ticks = IntegerArgumentType.getInteger(ctx, "ticks")
					edit(ctx) {
						it.timerTicks = ticks
						Text.literal("Timer set to $ticks ticks")
					}
				}
			)
		)

		root.then(
			CommandManager.literal("function")
				.then(CommandManager.literal("clear").executes { ctx ->
					edit(ctx) {
						it.functionId = ""
						Text.literal("Function cleared")
					}
				})
				.then(CommandManager.argument("id", IdentifierArgumentType.identifier()).executes { ctx ->
					val id = IdentifierArgumentType.getIdentifier(ctx, "id")
					edit(ctx) {
						it.functionId = id.toString()
						Text.literal("Function set to $id")
					}
				})
		)

		root.then(
			CommandManager.literal("sound")
				.then(CommandManager.literal("clear").executes { ctx ->
					edit(ctx) {
						it.soundId = ""
						Text.literal("Sound cleared")
					}
				})
				.then(CommandManager.argument("id", IdentifierArgumentType.identifier()).executes { ctx ->
					val id = IdentifierArgumentType.getIdentifier(ctx, "id")
					edit(ctx) {
						it.soundId = id.toString()
						Text.literal("Sound set to $id")
					}
				})
		)

		root.then(CommandManager.literal("clear").executes { ctx ->
			edit(ctx) {
				val count = it.targets.size
				it.targets.clear()
				Text.literal("Removed $count linked targets")
			}
		})

		return root
	}

	/** Runs [change] on the selected trigger and reports the returned text. */
	private fun edit(ctx: CommandContext<ServerCommandSource>, change: (TriggerBlockEntity) -> Text): Int {
		val trigger = findSelected(ctx.source.playerOrThrow)
		if (trigger == null) {
			ctx.source.sendError(Text.literal("No trigger selected: hold a Trigger Wand and use it on a trigger marker"))
			return 0
		}
		val feedback = change(trigger)
		trigger.markDirty()
		ctx.source.sendFeedback({ feedback }, false)
		return 1
	}

	private fun findSelected(player: PlayerEntity): TriggerBlockEntity? {
		for (stack in listOf(player.mainHandStack, player.offHandStack)) {
			val pos = stack.get(ModComponents.TRIGGER_SELECTION) ?: continue
			val trigger = player.world.getBlockEntity(pos) as? TriggerBlockEntity
			if (trigger != null) return trigger
		}
		return null
	}

	private fun TriggerBlockEntity.describe(): Text = Text.literal(
		"Trigger at ${pos.toShortString()}: type=${type.name.lowercase()}, action=${action.name.lowercase()}, " +
			"oneshot=$oneShot, timer=${timerTicks}t, targets=${targets.size}, " +
			"function=${functionId.ifBlank { "-" }}, sound=${soundId.ifBlank { "-" }}"
	)
}
