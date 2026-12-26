package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ScentOfNightshade = card("Scent of Nightshade") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Reveal any number of black cards in your hand. Target creature gets -X/-X until end of turn, " +
        "where X is the number of cards revealed this way."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Any.withColor(Color.BLACK))
            val revealed = chooseAnyNumber(
                from = cards, prompt = "Reveal any number of black cards from your hand"
            )
            reveal(revealed)
            run(Effects.ModifyStats(-revealed.count, -revealed.count, t))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/582468a6-0ea9-411e-a694-13977d47c877.jpg?1783946071"
        ruling("2004-10-04", "You reveal cards, and thereby the value of X, on resolution.")
    }
}
