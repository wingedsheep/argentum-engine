package com.wingedsheep.mtg.sets.definitions.ltr.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Elven Farsight
 * {G}
 * Sorcery
 * Scry 3, then you may reveal the top card of your library. If it's a creature card, draw a card.
 */
val ElvenFarsight = card("Elven Farsight") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Scry 3, then you may reveal the top card of your library. If it's a creature card, draw a card."

    spell {
        // A real draw, not a move to hand: it triggers draw abilities and can be replaced.
        effect = Patterns.Library.scry(3) then Effects.May(
            Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(1))
                reveal(top)
                ifNotEmpty(top, filter = GameObjectFilter.Creature) {
                    run(Effects.DrawCards(1))
                }
            },
            prompt = "Reveal the top card of your library? If it's a creature card, draw a card.",
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "161"
        artist = "Irina Nordsol"
        flavorText = "\"Few can foresee whither their road will lead them, till they come to its end.\"\n—Legolas"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73d135b2-d2b8-499c-84d9-824370c19ccc.jpg?1686969313"
    }
}
