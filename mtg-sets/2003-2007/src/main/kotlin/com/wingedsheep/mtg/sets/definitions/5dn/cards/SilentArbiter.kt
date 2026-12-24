package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AttackerCountLimit
import com.wingedsheep.sdk.scripting.BlockerCountLimit

val SilentArbiter = card("Silent Arbiter") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 1
    toughness = 5
    oracleText = "No more than one creature can attack each combat.\n" +
        "No more than one creature can block each combat."

    staticAbility {
        ability = AttackerCountLimit(maxAttackers = 1)
    }

    staticAbility {
        ability = BlockerCountLimit(maxBlockers = 1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "150"
        artist = "Mark Zug"
        flavorText = "Scholars say that arbiters exist on every world, created by an unknown hand to enforce justice."
        imageUri = "https://cards.scryfall.io/normal/front/6/5/65229ebf-da43-476b-9e9d-8cc0102a24c3.jpg?1783944374"
    }
}
