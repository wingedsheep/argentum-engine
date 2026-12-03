package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Sphere of the Suns
 * {2}
 * Artifact
 *
 * This artifact enters tapped and with three charge counters on it.
 * {T}, Remove a charge counter from this artifact: Add one mana of any color.
 *
 * The Vivid-land shape on an artifact: [EntersTapped] and a self-scoped [EntersWithCounters]
 * apply to the same zone change, and the mana ability spends a charge counter as part of its
 * cost, so it goes dead once the third counter is gone.
 */
val SphereOfTheSuns = card("Sphere of the Suns") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped and with three charge counters on it.\n" +
        "{T}, Remove a charge counter from this artifact: Add one mana of any color."

    replacementEffect(EntersTapped())
    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.CHARGE,
            count = 3,
            selfOnly = true,
        )
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.CHARGE, 1))
        effect = Effects.AddManaOfChoice()
        manaAbility = true
        timing = TimingRule.ManaAbility
        description = "{T}, Remove a charge counter from this artifact: Add one mana of any color."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Jana Schirmer & Johannes Voss"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a2c0735-1816-489b-9793-89d1060d78f7.jpg?1783941363"
    }
}
