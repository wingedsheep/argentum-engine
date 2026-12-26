package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val AccumulatedKnowledge = card("Accumulated Knowledge") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Draw a card, then draw cards equal to the number of cards named Accumulated Knowledge in all " +
        "graveyards."

    spell {
        effect = Effects.DrawCards(1) then Effects.DrawCards(
            DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.named("Accumulated Knowledge"))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "Randy Gallegos"
        flavorText = "\"I have seen and heard much here. There are secrets within secrets. Let me show you.\"\n—Takara, to Eladamri"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab061406-38f4-40e7-a9ea-e3cbcaabc127.jpg?1783945838"
        ruling("2018-03-16", "Because Accumulated Knowledge is still on the stack as you perform its instructions, it isn't in your graveyard and won't add to the number of cards drawn.")
    }
}
