package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Core Prowler
 * {4}
 * Artifact Creature — Phyrexian Horror
 * 2/2
 * Infect
 * When this creature dies, proliferate.
 */
val CoreProwler = card("Core Prowler") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Horror"
    power = 2
    toughness = 2
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "When this creature dies, proliferate. (Choose any number of permanents and/or players, then give each another counter of each kind already there.)"

    keywords(Keyword.INFECT)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Proliferate()
        description = "When this creature dies, proliferate."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "103"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05414ba7-0f59-4c73-931c-e599d149d3ba.jpg?1783941370"
    }
}
