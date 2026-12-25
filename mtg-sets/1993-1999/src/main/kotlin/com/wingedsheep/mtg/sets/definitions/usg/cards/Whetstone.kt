package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val Whetstone = card("Whetstone") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}: Each player mills two cards."

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.ForEachPlayer(Player.Each, Patterns.Library.mill(2))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "316"
        artist = "Greg Simanson"
        flavorText = "To hone swords and dull minds.\n—Whetstone inscription"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/627805a0-535f-4cba-8176-a4de290b9c15.jpg?1783946301"
        ruling("2004-10-04", "Can be used if a player has less than 2 cards in their library. It will remove 0 or 1 cards if that is all that is available.")
        ruling("2004-10-04", "It is not a draw effect so it will not cause a player with less than 2 cards in their library to lose.")
        ruling("2004-10-04", "Since you are putting more than one card in the graveyard at one time, each affected player can choose the order the 2 cards go in.")
    }
}
