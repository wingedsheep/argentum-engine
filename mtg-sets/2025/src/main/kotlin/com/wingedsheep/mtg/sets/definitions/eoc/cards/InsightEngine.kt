package com.wingedsheep.mtg.sets.definitions.eoc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val InsightEngine = card("Insight Engine") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Put a charge counter on this artifact, then draw a card for each charge counter on it."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self) then
            Effects.DrawCards(DynamicAmounts.countersOnSelf(CounterType.CHARGE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Gaboleps"
        flavorText = "With each iteration, the database grows closer to original thought."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b826de8b-ed21-4e2b-b99a-e860c1cb876b.jpg?1783906067"
        ruling("2025-07-25", "If Insight Engine leaves the battlefield before its ability resolves, it won’t have a charge counter put on it when the ability resolves. Use the number of charge counters on it as it last existed on the battlefield to determine how many cards to draw.")
    }
}
