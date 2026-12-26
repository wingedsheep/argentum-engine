package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ScentOfIvy = card("Scent of Ivy") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Reveal any number of green cards in your hand. Target creature gets +X/+X until end of turn, " +
        "where X is the number of cards revealed this way."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Any.withColor(Color.GREEN))
            val revealed = chooseAnyNumber(
                from = cards, prompt = "Reveal any number of green cards from your hand"
            )
            reveal(revealed)
            run(Effects.ModifyStats(revealed.count, revealed.count, t))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "120"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a56b4894-b959-4d00-b631-95d26eb85a4e.jpg?1783946059"
        ruling("2004-10-04", "You reveal cards, and thereby set the value of X, on resolution.")
    }
}
