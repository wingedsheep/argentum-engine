package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhyrexianEtchings = card("Phyrexian Etchings") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {B} (At the beginning of your upkeep, put an age counter on this permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "At the beginning of your end step, draw a card for each age counter on this enchantment.\n" +
        "When this enchantment is put into a graveyard from the battlefield, you lose 2 life for each age counter on it."

    cumulativeUpkeep(ManaCost.parse("{B}"))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.DrawCards(DynamicAmounts.countersOnSelf(CounterType.AGE))
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.LoseLife(
            DynamicAmounts.lastKnownSourceCounters(CounterType.AGE) * 2,
            EffectTarget.Controller
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/978dbf63-0842-4abd-9950-a33aa080971c.jpg?1783943346"
    }
}
