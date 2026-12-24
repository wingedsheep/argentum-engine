package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val HoodedHorror = card("Hooded Horror") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 4
    toughness = 4
    oracleText = "This creature can't be blocked as long as defending player controls the most creatures or is tied " +
        "for the most."

    staticAbility {
        condition = Conditions.PlayerControlsMostPermanents(Player.DefendingPlayer, GameObjectFilter.Creature)
        ability = CantBeBlocked()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "80"
        artist = "Allen Williams"
        flavorText = "Insidious fear can be the undoing of the greatest of armies."
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15414338-506b-458f-a067-1a2053373594.jpg?1783939675"
        ruling("2013-10-17", "Once Hooded Horror is blocked, it doesn’t matter if the defending player controls the most creatures. The block won’t be undone.")
        ruling("2013-10-17", "The number of creatures each player controls is evaluated only as blocking creatures are declared. If, at that time, the defending player doesn’t control the most creatures or isn’t tied for the most, Hooded Horror can be blocked.")
    }
}
