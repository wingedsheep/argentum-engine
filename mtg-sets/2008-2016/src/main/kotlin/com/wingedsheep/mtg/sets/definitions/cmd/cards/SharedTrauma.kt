package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val SharedTrauma = card("Shared Trauma") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Join forces — Starting with you, each player may pay any amount of mana. Each player mills X " +
        "cards, where X is the total amount of mana paid this way."

    spell {
        effect = Patterns.Mechanic.joinForces { total ->
            mill(total, player = Player.Each)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "Clint Cearley"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/8441e4e9-9be4-4f08-8a83-823cef64170a.jpg?1783941218"
    }
}
