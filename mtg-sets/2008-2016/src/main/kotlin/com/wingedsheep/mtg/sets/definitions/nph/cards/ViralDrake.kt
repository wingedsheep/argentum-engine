package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Viral Drake
 * {3}{U}
 * Creature — Phyrexian Drake
 * 1/4
 * Flying
 * Infect
 * {3}{U}: Proliferate.
 */
val ViralDrake = card("Viral Drake") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Phyrexian Drake"
    power = 1
    toughness = 4
    oracleText = "Flying\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "{3}{U}: Proliferate. (Choose any number of permanents and/or players, then give each another counter of each kind already there.)"

    keywords(Keyword.FLYING, Keyword.INFECT)

    activatedAbility {
        cost = Costs.Mana("{3}{U}")
        effect = Effects.Proliferate()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d89b312b-cc90-4f08-ae2e-043a79e51156.jpg?1783941316"
    }
}
