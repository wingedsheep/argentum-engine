package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShowerOfCoals = card("Shower of Coals") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Shower of Coals deals 2 damage to each of up to three targets.\n" +
        "Threshold — Shower of Coals deals 4 damage to each of those permanents and/or players instead if " +
        "there are seven or more cards in your graveyard."

    spell {
        target = AnyTarget(count = 3, minCount = 0, optional = true)
        val amount = DynamicAmounts.conditional(Conditions.CardsInGraveyardAtLeast(7), 4, 2)
        effect = Effects.ForEachTarget(Effects.DealDamage(amount, EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "221"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1e623a8-145e-4649-b2cc-d3bb8a93f0f3.jpg?1783945223"
    }
}
