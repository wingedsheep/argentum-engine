package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Surge Node
 * {1}
 * Artifact
 * This artifact enters with six charge counters on it.
 * {1}, {T}, Remove a charge counter from this artifact: Put a charge counter on target artifact.
 */
val SurgeNode = card("Surge Node") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters with six charge counters on it.\n" +
        "{1}, {T}, Remove a charge counter from this artifact: Put a charge counter on target artifact."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.CHARGE,
            count = 6,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.Tap,
            Costs.RemoveCounterFromSelf(CounterType.CHARGE)
        )
        val artifact = target(TargetFilter.Artifact)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, artifact)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "160"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/12414fc0-bb24-4244-baf4-adad0125376e.jpg?1783941290"
    }
}
