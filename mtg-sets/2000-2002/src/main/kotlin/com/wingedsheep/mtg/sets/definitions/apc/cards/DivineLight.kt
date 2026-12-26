package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val DivineLight = card("Divine Light") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Prevent all damage that would be dealt this turn to creatures you control."

    spell {
        effect = Effects.PreventDamage(toGroup = GameObjectFilter.Creature.youControl())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Christopher Moeller"
        flavorText = "\"Phyrexia is an unforgiving place, and I am an angry lord in an unforgiving mood.\"\n—Lord Windgrace"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f596ce1-b754-4e34-98e3-e1ddda2fd9b0.jpg?1783945359"
    }
}
