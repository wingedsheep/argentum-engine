package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Priest of Urabrask
 * {2}{R}
 * Creature — Phyrexian Human Cleric
 * 2/1
 * When this creature enters, add {R}{R}{R}.
 */
val PriestOfUrabrask = card("Priest of Urabrask") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phyrexian Human Cleric"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, add {R}{R}{R}."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddMana(Color.RED, 3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "90"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0a9f49c-f15c-4b2d-b6a5-8efc3c430d87.jpg?1783941307"
    }
}
