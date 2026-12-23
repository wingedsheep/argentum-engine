package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Candles of Leng — Time Spiral #250 (canonical printing)
 * {2} · Artifact
 *
 * "Otherwise" is a real draw, not a move to hand: draw triggers and replacements see it, and with
 * an empty library nothing is revealed and the draw is still attempted.
 */
val CandlesOfLeng = card("Candles of Leng") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}, {T}: Reveal the top card of your library. If it has the same name as a card in your " +
        "graveyard, put it into your graveyard. Otherwise, draw a card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            reveal(top, fromZone = Zone.LIBRARY)
            ifNotEmpty(top, filter = GameObjectFilter.Any.sharingNameWithCardInYour(Zone.GRAVEYARD)) {
                toGraveyard(top)
            } orElse {
                run(Effects.DrawCards(1))
            }
        }
        description = "{4}, {T}: Reveal the top card of your library. If it has the same name as a card in your " +
            "graveyard, put it into your graveyard. Otherwise, draw a card."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "250"
        artist = "Daniel Gelon"
        flavorText = "\"A tome stored in its light is as crisp as the day it was written.\"\n—Ettovard, Tolarian archivist"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee874779-e654-48f0-8f2d-cc98ef150d75.jpg?1783943200"
        ruling("2006-09-25", "Unless something weird happens, the card that's drawn will be the card that was revealed.")
    }
}
