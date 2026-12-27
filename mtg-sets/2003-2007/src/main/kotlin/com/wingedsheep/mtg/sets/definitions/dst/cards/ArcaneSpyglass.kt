package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArcaneSpyglass = card("Arcane Spyglass") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice a land: Draw a card and put a charge counter on this artifact.\n" +
        "Remove three charge counters from this artifact: Draw a card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Land))
        effect = Effects.DrawCards(1) then
            Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.CHARGE, 3)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Trevor Hairsine"
        flavorText = "It breaches not physical distances but temporal ones."
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d10d85c9-859a-4ff5-9a41-bf20622a3ff5.jpg?1783944431"
    }
}
