package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped

val AeonEngine = card("Aeon Engine") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped.\n" +
        "{T}, Exile this artifact: Reverse the game's turn order. (For example, if play had proceeded " +
        "clockwise around the table, it now goes counterclockwise.)"

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.ExileSelf)
        effect = Effects.ReverseTurnOrder
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Ralph Horsley"
        flavorText = "\"Paradox? Eh, we'll worry about that yesterday.\"\n—Edorin, the Timesmith"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea4dfdd7-f35a-45d6-9fc7-2c096f92dd5f.jpg?1783932794"
        ruling("2019-08-23", "This effect reverses the turn order for players established at the beginning of the game. While the order is reversed, anything that cares about this order (such as determining in what order choices are made) will use the new order.")
        ruling("2019-08-23", "If the turn order is reversed during a two-player game, or during a multiplayer game that only has two players left, it has no noticeable effect on the game.")
        ruling("2019-08-23", "If the turn order is reversed during an extra turn, the next non-extra turn will be taken by the next player in turn order from the last player who took a non-extra turn. The order of any pending extra turns isn’t affected.")
        ruling("2019-08-23", "If the game’s turn order is reversed again, it will return to the default order used at the beginning of the game.")
    }
}
