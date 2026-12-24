package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PursuitOfKnowledge = card("Pursuit of Knowledge") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "If you would draw a card, you may put a study counter on this enchantment instead.\n" +
        "Remove three study counters from this enchantment, Sacrifice this enchantment: Draw seven cards."

    replacementEffect(ReplaceDrawWith(
        replacementEffect = Effects.AddCounters(CounterType.STUDY, 1, EffectTarget.Self),
        optional = true
    ))

    activatedAbility {
        cost = Costs.Composite(Costs.RemoveCounterFromSelf(CounterType.STUDY, 3), Costs.SacrificeSelf)
        effect = Effects.DrawCards(7)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eaa577b1-2604-4065-a973-166521682a86.jpg?1783946575"
    }
}
