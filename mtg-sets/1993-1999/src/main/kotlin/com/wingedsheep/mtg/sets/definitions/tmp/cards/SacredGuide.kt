package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SacredGuide = card("Sacred Guide") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "{1}{W}, Sacrifice this creature: Reveal cards from the top of your library until you reveal a " +
        "white card. Put that card into your hand and exile all other cards revealed this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            val (white, revealed) = gatherUntilMatch(GameObjectFilter.Any.withColor(Color.WHITE))
            reveal(revealed)
            val other = exclude(revealed, minus = white)
            toHand(white)
            exile(other)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Zina Saunders"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f10c37d-d25a-47d6-83b0-dbe0a9cfc938.jpg?1783946662"
    }
}
