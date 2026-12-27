package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyMaximumHandSize
import com.wingedsheep.sdk.scripting.references.Player

val LocustMiser = card("Locust Miser") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat Shaman"
    power = 2
    toughness = 2
    oracleText = "Each opponent's maximum hand size is reduced by two."

    staticAbility {
        ability = ModifyMaximumHandSize(player = Player.EachOpponent, amount = DynamicAmounts.fixed(-2))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "80"
        artist = "Alan Pollack"
        flavorText = "\"They're numerous, attack in swarms, and are always hungry. No wonder we rats hold such a kinship with them.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55bf4dda-0ce8-4e35-88d9-18a22400e6cb.jpg?1783944154"
        ruling("2009-10-01", "If multiple effects modify a player's hand size, apply them in timestamp order. For example, if you put Cursed Rack (an artifact that sets a chosen player's maximum hand size to four) onto the battlefield choosing your opponent and then put Locust Miser onto the battlefield, your opponent will have a maximum hand size of two. However, if those permanents entered in the opposite order, your opponent's maximum hand size would be four.")
    }
}
