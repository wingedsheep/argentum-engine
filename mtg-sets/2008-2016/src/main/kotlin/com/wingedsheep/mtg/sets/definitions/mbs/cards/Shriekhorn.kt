package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters

/**
 * Shriekhorn
 * {1}
 * Artifact
 * This artifact enters with three charge counters on it.
 * {T}, Remove a charge counter from this artifact: Target player mills two cards.
 */
val Shriekhorn = card("Shriekhorn") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters with three charge counters on it.\n" +
        "{T}, Remove a charge counter from this artifact: Target player mills two cards."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.CHARGE,
            count = 3,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.Composite(
            Costs.Tap,
            Costs.RemoveCounterFromSelf(CounterType.CHARGE, 1)
        )
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(2, player)
        description = "{T}, Remove a charge counter from this artifact: Target player mills two cards."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "Erica Yang"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb41269f-007d-43ba-a682-d3929cc69696.jpg"
    }
}
