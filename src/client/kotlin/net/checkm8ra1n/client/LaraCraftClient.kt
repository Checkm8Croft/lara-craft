package net.checkm8ra1n.client

import net.checkm8ra1n.ModItems
import net.checkm8ra1n.block.ModBlockEntities
import net.checkm8ra1n.trigger.TriggerMarkerDisplay
import net.fabricmc.api.ClientModInitializer
import net.minecraft.client.MinecraftClient
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories
import net.minecraft.particle.ParticleTypes

object LaraCraftClient : ClientModInitializer {
	override fun onInitializeClient() {
		CustomModelManager.init()

		// The TR2 door is drawn by a block entity renderer so the 2x2 panel can slide as one unit.
		BlockEntityRendererFactories.register(ModBlockEntities.TR2_DOOR) { Tr2DoorRenderer(it) }

		// Trigger markers are invisible: show sparks on them while a Trigger Wand is held.
		TriggerMarkerDisplay.hook = { world, pos, random ->
			val player = MinecraftClient.getInstance().player
			if (player != null &&
				(player.mainHandStack.isOf(ModItems.TRIGGER_WAND) || player.offHandStack.isOf(ModItems.TRIGGER_WAND))
			) {
				repeat(4) {
					world.addParticle(
						ParticleTypes.END_ROD,
						pos.x + random.nextDouble(),
						pos.y + random.nextDouble(),
						pos.z + random.nextDouble(),
						0.0, 0.0, 0.0
					)
				}
			}
		}
	}
}
