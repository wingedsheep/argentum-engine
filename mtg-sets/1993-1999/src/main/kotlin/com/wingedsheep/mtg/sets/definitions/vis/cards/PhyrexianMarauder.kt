package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackOrBlockUnlessPay
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters

val PhyrexianMarauder = card("Phyrexian Marauder") {
    manaCost = "{X}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Construct"
    power = 0
    toughness = 0
    oracleText = "This creature enters with X +1/+1 counters on it.\n" +
        "This creature can't block.\n" +
        "This creature can't attack unless you pay {1} for each +1/+1 counter on it."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.xValue()))

    staticAbility {
        ability = CantBlock()
    }

    staticAbility {
        ability = CantAttackOrBlockUnlessPay(
            amount = DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE),
            appliesToBlocking = false
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "151"
        artist = "David Seeley"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29a75dc8-1c24-4063-8944-d7e71b4a5755.jpg?1783946973"
    }
}
