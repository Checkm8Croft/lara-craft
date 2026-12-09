package net.checkm8ra1n.item

import net.checkm8ra1n.component.ModComponents
import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraft.item.tooltip.TooltipType
import net.minecraft.text.Text
import net.minecraft.util.Formatting

/**
 * A key. The lock it opens is stored in the `lara-craft:lock_id` component, e.g.
 * `/give @s lara-craft:key1[lara-craft:lock_id="gold"]`. Keys without the component open
 * keyholes with the default lock id.
 */
class KeyItem(settings: Settings) : Item(settings) {

	override fun appendTooltip(
		stack: ItemStack,
		context: TooltipContext,
		tooltip: MutableList<Text>,
		type: TooltipType
	) {
		val lockId = stack.getOrDefault(ModComponents.LOCK_ID, ModComponents.DEFAULT_LOCK_ID)
		tooltip.add(Text.translatable("item.lara-craft.key.lock", lockId).formatted(Formatting.GRAY))
	}
}
