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

### 🔘 TR2 Switch (work in progress)
- A wall button that works like a lever: using it turns it on, and it stays on until it is used again. Placement, shape and redstone are those of the vanilla stone button (which is also its temporary model).
- Link targets with the Trigger Wand (select the switch, then use the wand on a target). Turning it on fires ACTIVATE, turning it off fires DEACTIVATE.
- It is also a trigger target: a trigger or another switch can turn it on or off (this does not fire its own targets, to avoid loops).

### 💎 Pickups (work in progress)
- **Pickup Marker** block: an invisible marker that shows an item floating and spinning in its cell. Survival/adventure players collect it by walking into it, anyone by using it; collecting it gives the item and fires the linked targets (ACTIVATE).
- Setup: in creative, use the item you want to give (a key with its lock id, medikits, ...) on the marker and it is put inside, count included. Use another item to replace it (this also puts a collected pickup back); with an empty hand it shows what it holds.
- Optional: to fire something when it is collected, select the marker with the Trigger Wand and then use the wand on a target (a door, ...).
- It works with any item, including the ones drawn from OBJ models.

### 🔑 Keys and Keyholes (work in progress)
- **Key 1** item and **Keyhole 1** block, both drawn from the original OBJ models. A key only opens keyholes with the same *lock id*: give a key a lock id with `/give @p lara-craft:key1[lara-craft:lock_id="gold"]` (keys without one use `default`).
- Place a keyhole by clicking the side of a wall; it faces away from it. Use a key on it to fire its linked targets (for example a TR2 Door). Link targets with the Trigger Wand (select the keyhole, then use the wand on the target).
- `/laracraft lock id|consume|reset|clear|info` configures the keyhole selected with the wand.

### 📦 Using OBJ models
JSON models cannot hold arbitrary meshes, so the mod can draw Wavefront OBJ files directly (the Tomb Editor export works as is).
1. Run `python3 tools/import_obj.py path/to/Model.obj` (`tools` is a git submodule, get it with `git submodule update --init`): it copies the `.obj`, its `.mtl` and the texture into `assets/lara-craft/models/obj/`, with lowercase names.
2. Every `.obj` in that folder is loaded on resource reload (`F3+T` in game) and is available by file name through `ObjModelManager.get("model")`.
3. Items use a JSON model with the parent `builtin/entity` and an `ObjItemRenderer`; blocks use a block entity renderer. See `KeyholeRenderer` for an example.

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
