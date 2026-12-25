package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

val FlashofInsight = card("Flash of Insight") {
    manaCost = "{X}{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Look at the top X cards of your library. Put one of them into your hand and the rest on the bottom of your library in any order.\n" +
        "Flashback—{1}{U}, Exile X blue cards from your graveyard. (You may cast this card from your graveyard for its flashback cost, then exile it. You can't exile Flash of Insight to pay for its own flashback cost.)"

    spell {
        effect = Patterns.Library.lookAtTopAndKeep(
            count = DynamicAmounts.xValue(),
            keepCount = DynamicAmounts.fixed(1),
            keepDestination = CardDestination.ToZone(Zone.HAND),
            restDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
            restOrder = CardOrder.ControllerChooses,
        )
    }

    keywordAbility(
        KeywordAbility.flashback(
            "{1}{U}",
            Costs.additional.ExileVariableCards(minCount = 0, filter = GameObjectFilter.Any.withColor(Color.BLUE)),
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffaab905-0b97-42c2-a1a3-1e72275caa82.jpg"
    }
}
