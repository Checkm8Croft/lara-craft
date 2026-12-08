package net.checkm8ra1n.trigger

/** How a trigger decides to fire, loosely modelled on the Tomb Raider trigger types. */
enum class TriggerType {
	/** Fires when a player enters the cell. */
	TRIGGER,

	/** Like [TRIGGER], but only while the player is on the ground (no jumping through it). */
	PAD,

	/** Fires the inverse of the configured action when a player enters the cell. */
	ANTI,

	/** Fires when a heavy object rests on the cell. Needs pushable blocks, so it never fires yet. */
	HEAVY
}
