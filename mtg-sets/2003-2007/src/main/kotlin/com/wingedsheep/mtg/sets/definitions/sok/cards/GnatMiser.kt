package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyMaximumHandSize
import com.wingedsheep.sdk.scripting.references.Player

val GnatMiser = card("Gnat Miser") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat Shaman"
    power = 1
    toughness = 1
    oracleText = "Each opponent's maximum hand size is reduced by one."

    staticAbility {
        ability = ModifyMaximumHandSize(player = Player.EachOpponent, amount = DynamicAmounts.fixed(-1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "Thomas M. Baxa"
        flavorText = "Nezumi insect-shamans enjoyed solitary lives, which was fortunate since no other nezumi could stand to live within half a mile of their foul stench."
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1c51ee1-d6f6-42d7-9be6-fe3f982984ba.jpg?1783944154"
        ruling("2009-10-01", "If multiple effects modify a player's hand size, apply them in timestamp order. For example, if you put Cursed Rack (an artifact that sets a chosen player's maximum hand size to four) onto the battlefield choosing your opponent and then put Gnat Miser onto the battlefield, your opponent will have a maximum hand size of three. However, if those permanents entered in the opposite order, your opponent's maximum hand size would be four.")
    }
}
