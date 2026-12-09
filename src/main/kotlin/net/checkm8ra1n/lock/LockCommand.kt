package net.checkm8ra1n.lock

import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.checkm8ra1n.trigger.WandSelection
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.server.command.CommandManager
import net.minecraft.server.command.ServerCommandSource
import net.minecraft.text.Text

/**
 * `/laracraft lock ...`: configures the keyhole currently selected with the Trigger Wand
 * (held in the main hand or the off hand).
 */
object LockCommand {

	fun register() {
		CommandRegistrationCallback.EVENT.register { dispatcher, _, _ ->
			dispatcher.register(
				CommandManager.literal("laracraft")
					.requires { it.hasPermissionLevel(2) }
					.then(buildLockNode())
			)
		}
	}

	private fun buildLockNode(): LiteralArgumentBuilder<ServerCommandSource> {
		val root = CommandManager.literal("lock")

		root.then(CommandManager.literal("info").executes { ctx ->
			edit(ctx) {
				Text.literal(
					"Keyhole at ${it.pos.toShortString()}: lock id=${it.lockId}, consume key=${it.consumeKey}, " +
						"opened=${it.opened}, targets=${it.targets.size}"
				)
			}
		})

		root.then(
			CommandManager.literal("id").then(
				CommandManager.argument("lock_id", StringArgumentType.word()).executes { ctx ->
					val id = StringArgumentType.getString(ctx, "lock_id")
					edit(ctx) {
						it.lockId = id
						Text.literal("Lock id set to $id")
					}
				}
			)
		)

		root.then(
			CommandManager.literal("consume").then(
				CommandManager.argument("value", BoolArgumentType.bool()).executes { ctx ->
					val value = BoolArgumentType.getBool(ctx, "value")
					edit(ctx) {
						it.consumeKey = value
						Text.literal("Key is consumed: $value")
					}
				}
			)
		)

		root.then(CommandManager.literal("reset").executes { ctx ->
			edit(ctx) {
				it.opened = false
				Text.literal("Keyhole reset, it can be opened again")
			}
		})

		root.then(CommandManager.literal("clear").executes { ctx ->
			edit(ctx) {
				val count = it.targets.size
				it.targets.clear()
				Text.literal("Removed $count linked targets")
			}
		})

		return root
	}

	/** Runs [change] on the selected keyhole and reports the returned text. */
	private fun edit(ctx: CommandContext<ServerCommandSource>, change: (KeyholeBlockEntity) -> Text): Int {
		val keyhole = WandSelection.find(ctx.source.playerOrThrow) as? KeyholeBlockEntity
		if (keyhole == null) {
			ctx.source.sendError(Text.literal("No keyhole selected: hold a Trigger Wand and use it on a keyhole"))
			return 0
		}
		val feedback = change(keyhole)
		keyhole.markDirty()
		ctx.source.sendFeedback({ feedback }, false)
		return 1
	}
}
