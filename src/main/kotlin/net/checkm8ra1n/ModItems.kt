package net.checkm8ra1n

import net.checkm8ra1n.block.ModBlocks
import net.checkm8ra1n.component.ModComponents
import net.checkm8ra1n.item.*
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup
import net.minecraft.item.Item
import net.minecraft.item.ItemGroup
import net.minecraft.item.ItemStack
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryKeys
import net.minecraft.text.Text
import net.minecraft.util.Identifier

object ModItems {

    // 🔫 MEDKIT
    val SMALL_MEDIKIT = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "small_medikit"),
        SmallMedikitItem(Item.Settings().maxCount(16))
    )

    val LARGE_MEDIKIT = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "large_medikit"),
        LargeMedikitItem(Item.Settings().maxCount(8))
    )

    // 🔫 PISTOLS
    val PISTOLS = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "pistols"),
        PistolsItem(Item.Settings().maxCount(1))
    )

    // 💣 MAGNUM AMMO
    val MAGNUM_AMMO = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "magnum_ammo"),
        MagnumAmmo(Item.Settings())
    )

    // 🔫 MAGNUMS
    val MAGNUMS = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "magnums"),
        MagnumsItem(
            Item.Settings().maxCount(1),
            MAGNUM_AMMO
        )
    )

    // 💣 SHOTGUN AMMO
    val SHOTGUN_AMMO = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "shotgun_ammo"),
        ShotgunAmmo(Item.Settings())
    )

    // 🔫 SHOTGUN
    val SHOTGUN = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "shotgun"),
        ShotgunItem(
            Item.Settings().maxCount(1),
            SHOTGUN_AMMO
        )
    )

    // 💣 UZI AMMO
    val UZI_AMMO = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "uzi_ammo"),
        UziAmmo(Item.Settings())
    )

    // 🔫 UZIS
    val UZIS = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "uzis"),
        UzisItem(
            Item.Settings().maxCount(1),
            UZI_AMMO
        )
    )

    // 🧨 FLARE (Unlit)
    val FLARE = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "flare"),
        FlareItem(Item.Settings().maxCount(64))
    )

    // 🔥 LIT FLARE (Active)
    val LIT_FLARE = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "lit_flare"),
        LitFlareItem(Item.Settings().maxCount(1).maxDamage(LitFlareItem.MAX_BURN_TICKS))
    )

    // 🪄 TRIGGER WAND (editor tool for the trigger system)
    val TRIGGER_WAND = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "trigger_wand"),
        TriggerWandItem(Item.Settings().maxCount(1))
    )

    // 🔑 KEY (drawn from an OBJ model; the lock it opens is in the lock_id component)
    val KEY1 = Registry.register(
        Registries.ITEM,
        Identifier.of("lara-craft", "key1"),
        KeyItem(Item.Settings().maxCount(1).component(ModComponents.LOCK_ID, ModComponents.DEFAULT_LOCK_ID))
    )

    // 🧭 CREATIVE INVENTORY TAB
    val LARA_CRAFT_GROUP_KEY: RegistryKey<ItemGroup> = RegistryKey.of(
        RegistryKeys.ITEM_GROUP,
        Identifier.of("lara-craft", "general")
    )

    val LARA_CRAFT_GROUP: ItemGroup = Registry.register(
        Registries.ITEM_GROUP,
        LARA_CRAFT_GROUP_KEY,
        FabricItemGroup.builder()
            .icon { ItemStack(PISTOLS) }
            .displayName(Text.translatable("itemGroup.lara-craft"))
            .entries { _, entries ->
                entries.add(SMALL_MEDIKIT)
                entries.add(LARGE_MEDIKIT)
                entries.add(PISTOLS)
                entries.add(MAGNUMS)
                entries.add(MAGNUM_AMMO)
                entries.add(SHOTGUN)
                entries.add(SHOTGUN_AMMO)
                entries.add(UZIS)
                entries.add(UZI_AMMO)
                entries.add(FLARE)
                entries.add(LIT_FLARE)
                entries.add(ModBlocks.TRIGGER_BLOCK)
                entries.add(ModBlocks.TR2_DOOR)
                entries.add(ModBlocks.TR2_SWITCH)
                entries.add(ModBlocks.PICKUP)
                entries.add(TRIGGER_WAND)
                entries.add(KEY1)
                entries.add(ModBlocks.KEYHOLE1)
            }
            .build()
    )
}
