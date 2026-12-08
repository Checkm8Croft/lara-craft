package net.checkm8ra1n.trigger

/** What a trigger asks its targets to do. */
enum class TriggerAction {
	ACTIVATE,
	DEACTIVATE,
	TOGGLE;

	/** The action that undoes this one (TOGGLE undoes itself). */
	fun inverse(): TriggerAction = when (this) {
		ACTIVATE -> DEACTIVATE
		DEACTIVATE -> ACTIVATE
		TOGGLE -> TOGGLE
	}
}
