# 🧭 Lara Craft

A Minecraft 1.21.1 Fabric mod inspired by classic Tomb Raider gameplay.

This mod brings a small set of iconic survival and combat elements into Minecraft, focused on recreating the feeling of old Tomb Raider games inside a blocky world.

---

## 🧰 Features

### ❤️ Medikit System
- Small Medikit
- Large Medikit  
  Used to restore health during exploration and combat.

### 🔫 Weapons
- Pistols (fast and reliable)
- Magnum Pistols (high damage, slower fire rate)
- Shotgun (close-range burst damage)
- Uzis (rapid-fire submachine guns)

### 🧨 Exploration & Lighting
- **Flares (Bengala)**: Iconic Tomb Raider 2 flare. 
  - 2D sprite in inventory & hotbar.
  - Full 3D model in hand (with dynamic light, sparks, smoke and original audio).
  - Burns for 40 seconds, works underwater just like TR2!

### 💣 Ammo System
- Each weapon uses its own ammo type
- Ammo is required to fire weapons (Magnums, Shotgun, Uzis)

### 🪤 Trigger System (work in progress)
- **Trigger Marker** block: invisible, non-solid marker placed in the cell a player walks into (the air cell above the floor tile).
- Types: `trigger` (enter), `pad` (enter while on the ground), `anti` (fires the inverse action), `heavy` (reserved for pushable blocks).
- Options: action (`activate` / `deactivate` / `toggle`), one-shot, timer (auto-revert), function and sound to run on fire.
- The marker also emits a redstone signal while a player stands in it, so vanilla doors and redstone work out of the box.
- Configured with the **Trigger Wand** (use on a marker to select it, use on another block to link/unlink it as a target) and `/laracraft trigger ...` (needs permission level 2).
- **TR2 Door** block: a 2x2 sliding door with the TR2 "Door Venice" panel and its original opening sound, driven as a trigger target. One item places the whole door across your walking direction, extending to your right. When triggered, the whole door swings open 90 degrees like in TR2 (animated, in sync with the sound), hinged at the end toward your right and swinging away from you, so the 2x2 area on that side must stay free. Link only one of its four blocks to a trigger. Targets can be anywhere in the same dimension, as long as their chunk is loaded when the trigger fires.

---

## 🎮 Goal

Lara Craft is not a full conversion mod, but a lightweight tribute to classic Tomb Raider gameplay inside Minecraft, mixing exploration survival with simple weapon mechanics.

---

## ⚙️ Requirements

- Minecraft 1.21.1
- Fabric Loader
- Fabric API
- Fabric Language Kotlin

---

## 🛠 Usage

Use `/give` to obtain items:

```mcfunction
/give @p lara-craft:pistols
/give @p lara-craft:magnums
/give @p lara-craft:magnum_ammo
/give @p lara-craft:shotgun
/give @p lara-craft:shotgun_ammo
/give @p lara-craft:uzis
/give @p lara-craft:uzi_ammo
/give @p lara-craft:flare
/give @p lara-craft:small_medikit
/give @p lara-craft:large_medikit
/give @p lara-craft:trigger_block
/give @p lara-craft:trigger_wand
/give @p lara-craft:tr2_door
```
