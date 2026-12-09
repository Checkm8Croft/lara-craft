package net.checkm8ra1n

import net.checkm8ra1n.block.ModBlockEntities
import net.checkm8ra1n.block.ModBlocks
import net.checkm8ra1n.component.ModComponents
import net.checkm8ra1n.lock.LockCommand
import net.checkm8ra1n.sound.ModSounds
import net.checkm8ra1n.trigger.TriggerCommand
import net.fabricmc.api.ModInitializer
import net.minecraft.util.Identifier
import org.slf4j.LoggerFactory

object LaraCraft : ModInitializer {
	const val MOD_ID = "lara-craft"

	private val logger = LoggerFactory.getLogger(MOD_ID)

	/** Builds an [Identifier] in the mod namespace. */
	fun id(path: String): Identifier = Identifier.of(MOD_ID, path)

	override fun onInitialize() {
		logger.info("Initializing Lara Craft")

		// Registration order matters: components and blocks must exist
		// before the items and block entities that reference them.
		ModComponents.init()
		ModSounds.init()
		ModBlocks.init()
		ModBlockEntities.init()
		ModItems

		TriggerCommand.register()
		LockCommand.register()
	}
}
