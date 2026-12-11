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
 * Cloak and Dagger — Morningtide #141
 * {2} · Kindred Artifact — Rogue Equipment
 *
 * Equipped creature gets +2/+0 and has shroud. (It can't be the target of spells or abilities.)
 * Whenever a Rogue creature enters, you may attach this Equipment to it.
 * Equip {3}
 *
 * The trigger watches every Rogue creature, whoever controls it, and the attach may move the
 * Equipment onto another player's creature — only the equip ability is limited to creatures you control
 * (ruling). The Equipment stays under its controller's control either way.
 */
val CloakAndDagger = card("Cloak and Dagger") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Kindred Artifact — Rogue Equipment"
    oracleText = "Equipped creature gets +2/+0 and has shroud. (It can't be the target of spells or abilities.)\n" +
        "Whenever a Rogue creature enters, you may attach this Equipment to it.\n" +
        "Equip {3}"

    staticAbility {
        ability = ModifyStats(2, 0)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.SHROUD)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withSubtype("Rogue")).enters()
        effect = Effects.May(Effects.AttachEquipment(EffectTarget.TriggeringEntity))
        description = "Whenever a Rogue creature enters, you may attach this Equipment to it."
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38bb3e3c-1a7d-4bc4-b69d-6a8e9f1b3fe7.jpg?1783942775"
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
