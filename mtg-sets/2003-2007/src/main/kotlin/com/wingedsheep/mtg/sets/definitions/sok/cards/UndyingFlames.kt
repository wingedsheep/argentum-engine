package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val UndyingFlames = card("Undying Flames") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Exile cards from the top of your library until you exile a nonland card. Undying Flames deals damage to any target equal to that card's mana value.\n" +
        "Epic (For the rest of the game, you can't cast spells. At the beginning of each of your upkeeps, copy this spell except for its epic ability. You may choose a new target for the copy.)"

    keywords(Keyword.EPIC)

    spell {
        val recipient = target(Targets.Any)
        effect = Effects.Pipeline {
            val (nonland, cards) = gatherUntilMatch(GameObjectFilter.Nonland)
            exile(cards)
            run(Effects.DealDamage(DynamicAmounts.manaValueOf(nonland), recipient))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Tsutomu Kawade"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/606206c7-1a8a-46f4-b368-cf18e02f3df8.jpg?1783944142"
        ruling("2005-06-01", "If you have no cards in your library, Undying Flames does nothing.")
    }
}
