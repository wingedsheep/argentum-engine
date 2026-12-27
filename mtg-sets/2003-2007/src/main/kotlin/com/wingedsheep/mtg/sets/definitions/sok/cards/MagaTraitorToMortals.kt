package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters

val MagaTraitorToMortals = card("Maga, Traitor to Mortals") {
    manaCost = "{X}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Wizard"
    power = 0
    toughness = 0
    oracleText = "Maga enters with X +1/+1 counters on it.\n" +
        "When Maga enters, target player loses life equal to the number of +1/+1 counters on it."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.xValue()))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Player)
        effect = Effects.LoseLife(DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/2563fd68-afdd-466f-8137-0769565674bf.jpg?1783944152"
    }
}
