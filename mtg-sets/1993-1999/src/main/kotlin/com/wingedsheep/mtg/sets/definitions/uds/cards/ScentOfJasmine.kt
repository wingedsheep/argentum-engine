package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val ScentOfJasmine = card("Scent of Jasmine") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Reveal any number of white cards in your hand. You gain 2 life for each card revealed this way."

    spell {
        effect = Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Any.withColor(Color.WHITE))
            val revealed = chooseAnyNumber(
                from = cards, prompt = "Reveal any number of white cards from your hand"
            )
            reveal(revealed)
            run(Effects.GainLife(revealed.count * 2))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Douglas Shuler"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0dae0cf-9696-498c-8d28-dc8c239faec7.jpg?1783946083"
        ruling("2004-10-04", "You reveal cards, and thereby the amount of life gained, on resolution.")
    }
}
