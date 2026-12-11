package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Obsidian Battle-Axe — Morningtide #144
 * {3} · Kindred Artifact — Warrior Equipment
 *
 * Equipped creature gets +2/+1 and has haste.
 * Whenever a Warrior creature enters, you may attach this Equipment to it.
 * Equip {3}
 *
 * The trigger watches every Warrior creature, whoever controls it, and the attach may move the
 * Axe onto another player's creature — only the equip ability is limited to creatures you control
 * (ruling). The Axe stays under its controller's control either way.
 */
val ObsidianBattleAxe = card("Obsidian Battle-Axe") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Kindred Artifact — Warrior Equipment"
    oracleText = "Equipped creature gets +2/+1 and has haste.\n" +
        "Whenever a Warrior creature enters, you may attach this Equipment to it.\n" +
        "Equip {3}"

    staticAbility {
        ability = ModifyStats(2, 1)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withSubtype("Warrior")).enters()
        effect = Effects.May(Effects.AttachEquipment(EffectTarget.TriggeringEntity))
        description = "Whenever a Warrior creature enters, you may attach this Equipment to it."
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "144"
        artist = "Jeff Easley"
        flavorText = "It's the flint that sparks a warrior's rage."
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c7978371-9ea8-4264-9a2f-38226ea25018.jpg?1783942775"
        ruling(
            "2008-04-01",
            "Each of these Equipment has a triggered ability that says \"Whenever a [creature type] creature " +
                "enters, you may attach [this Equipment] to it.\" This triggers whenever any creature of the " +
                "specified creature type enters, no matter who controls it. You may attach your Equipment to " +
                "another player's creature this way, even though you can't do so with the equip ability."
        )
        ruling(
            "2008-04-01",
            "If you attach an Equipment you control to another player's creature, you retain control of the " +
                "Equipment, but you don't control the creature. Only you can activate the Equipment's equip " +
                "ability, and if the Equipment's ability triggers again, you choose whether to move the Equipment. " +
                "Only the creature's controller can activate any activated abilities the Equipment grants to the " +
                "creature, and \"you\" in any abilities granted to the creature refers to that player."
        )
    }
}
