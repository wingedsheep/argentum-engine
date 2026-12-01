package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters

/**
 * Etched Monstrosity
 * {5}
 * Artifact Creature — Phyrexian Golem
 * 10/10
 * This creature enters with five -1/-1 counters on it.
 * {W}{U}{B}{R}{G}, Remove five -1/-1 counters from this creature: Target player draws three cards.
 */
val EtchedMonstrosity = card("Etched Monstrosity") {
    manaCost = "{5}"
    colorIdentity = "BGRUW"
    typeLine = "Artifact Creature — Phyrexian Golem"
    power = 10
    toughness = 10
    oracleText = "This creature enters with five -1/-1 counters on it.\n" +
        "{W}{U}{B}{R}{G}, Remove five -1/-1 counters from this creature: Target player draws three cards."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 5,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{W}{U}{B}{R}{G}"),
            Costs.RemoveCounterFromSelf(CounterType.MINUS_ONE_MINUS_ONE, count = 5)
        )
        val t = target(Targets.Player)
        effect = Effects.DrawCards(3, t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "135"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff9c4451-dd17-4859-a31d-62ed2430c63c.jpg?1783941296"
    }
}
