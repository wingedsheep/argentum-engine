package com.wingedsheep.mtg.sets.definitions.pz2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AnglerTurtle = card("Angler Turtle") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Turtle"
    power = 5
    toughness = 7
    oracleText = "Hexproof\n" +
        "Creatures your opponents control attack each combat if able."

    keywords(Keyword.HEXPROOF)

    staticAbility {
        ability = MustAttack(GroupFilter.AllCreaturesOpponentsControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70769"
        artist = "Alex Konstad"
        flavorText = "It is ancient, immense, and irresistible."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f23899be-5551-4690-ac29-8f382484c227.jpg?1783933917"
    }
}
