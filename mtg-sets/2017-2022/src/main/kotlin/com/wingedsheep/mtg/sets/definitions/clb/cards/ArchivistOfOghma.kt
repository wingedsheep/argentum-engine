package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ArchivistOfOghma = card("Archivist of Oghma") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Halfling Cleric"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "Whenever an opponent searches their library, you gain 1 life and draw a card."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.anOpponent.searchesLibrary()
        effect = Effects.GainLife(1) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Stella Spente"
        flavorText = "\"Knowledge is the greatest tool of the mortal mind, outweighing anything made by mortal hands. Before anything else can exist, the idea must exist.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6589e02-8c84-4069-88d1-ebcc8520cae1.jpg?1783922823"
        ruling("2022-06-10", "Archivist of Oghma's triggered ability won't trigger if you search an opponent's library or an opponent searches another player's library.")
        ruling("2022-06-10", "Archivist of Oghma's triggered ability won't be put onto the stack until after the spell or ability causing the opponent to search their library finishes resolving. Notably, if that spell or ability causes any other abilities to trigger (for example, if the opponent searched for a card and put it onto the battlefield), those abilities and Archivist of Oghma's triggered ability will go on the stack at the same time. The active player puts all their abilities on the stack in any order, then each other player in turn order does the same. The last ability put onto the stack this way resolves first, and so on.")
    }
}
