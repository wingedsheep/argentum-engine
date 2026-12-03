package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Frantic Salvage
 * {3}{W}
 * Instant
 * Put any number of target artifact cards from your graveyard on top of your library.
 * Draw a card.
 *
 * Footbottom Feast's shape with artifact cards: one `unlimited = true` target slot (zero targets is a
 * legal cast, and the spell still resolves for the draw), gathered with [CardSource.ChosenTargets] and
 * moved to the top of your library in an order you choose, then the draw.
 */
val FranticSalvage = card("Frantic Salvage") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Put any number of target artifact cards from your graveyard on top of your library.\n" +
        "Draw a card."

    spell {
        targets(TargetFilter.ArtifactInYourGraveyard, unlimited = true)
        effect = Effects.Pipeline {
            val salvaged = gather(CardSource.ChosenTargets)
            toLibraryTop(salvaged)
            run(Effects.DrawCards(1))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Scott Chou"
        flavorText = "\"We will mourn when there is time. For now, we survive.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/f/aff909bc-0bda-4e8a-b7a3-ebc963552246.jpg?1783941394"
        ruling("2011-06-01", "You choose the order of the cards you put on top of your library.")
        ruling(
            "2011-06-01",
            "You can cast this with zero targets. If you do, you'll get to draw a card. However, if you " +
                "cast this with at least one target and all of those targets become illegal (because " +
                "another effect has removed them from the graveyard, perhaps), the spell won't resolve " +
                "and you won't get to draw a card.",
        )
    }
}
