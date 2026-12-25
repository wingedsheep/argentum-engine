package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val AngelicSleuth = card("Angelic Sleuth") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel Advisor"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever another permanent you control leaves the battlefield, if it had counters on it, " +
        "investigate. (Create a Clue token. It's an artifact with \"{2}, Sacrifice this token: Draw a card.\")"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.youControl()).leaves()
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.lastKnownCounterCount(), ComparisonOperator.GTE, 1)
        effect = Effects.Investigate()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Marc Simonetti"
        flavorText = "Some crime scenes' secrets can only be discerned from an angel's-eye view."
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0d044fe-9a6b-4994-9fad-2cc52696f90d.jpg?1786423236"
    }
}
