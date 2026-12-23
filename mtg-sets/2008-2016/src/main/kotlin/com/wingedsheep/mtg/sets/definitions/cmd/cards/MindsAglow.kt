package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val MindsAglow = card("Minds Aglow") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Join forces — Starting with you, each player may pay any amount of mana. Each player draws X " +
        "cards, where X is the total amount of mana paid this way."

    spell {
        effect = Patterns.Mechanic.joinForces { total ->
            forEachPlayer(Player.ActivePlayerFirst) {
                run(Effects.DrawCards(total))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b58800f9-e81a-4564-9668-56f9cd7367f1.jpg?1783941237"
        ruling("2011-09-22", "The card-drawing part of the effect is not optional. A player can’t choose to draw fewer than X cards.")
    }
}
