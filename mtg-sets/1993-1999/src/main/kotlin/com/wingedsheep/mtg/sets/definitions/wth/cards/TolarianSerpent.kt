package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TolarianSerpent = card("Tolarian Serpent") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Serpent"
    power = 7
    toughness = 7
    oracleText = "At the beginning of your upkeep, mill seven cards."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Patterns.Library.mill(7)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Stuart Griffin"
        flavorText = "\"When the fishtails' threats of magic didn't move me, they set their pet on us.\"\n—Tahngarth of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/9236a857-c4ca-4de2-a4a2-e0914d16b54b.jpg?1783946738"
        ruling("2004-10-04", "If less than seven cards in the library, move all that are there.")
    }
}
