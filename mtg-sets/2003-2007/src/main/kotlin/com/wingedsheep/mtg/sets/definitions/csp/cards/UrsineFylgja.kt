package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UrsineFylgja = card("Ursine Fylgja") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit Bear"
    power = 3
    toughness = 3
    oracleText = "This creature enters with four healing counters on it.\n" +
        "Remove a healing counter from this creature: Prevent the next 1 damage that would be dealt to " +
        "this creature this turn.\n" +
        "{2}{W}: Put a healing counter on this creature."

    replacementEffect(EntersWithCounters(counterType = CounterType.HEALING, count = 4, selfOnly = true))

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.HEALING)
        effect = Effects.PreventNextDamage(1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{W}")
        effect = Effects.AddCounters(CounterType.HEALING, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Yokota Katsumi"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1ad7c141-2e20-4891-93a8-1cf309d3b979.jpg?1783943365"
    }
}
