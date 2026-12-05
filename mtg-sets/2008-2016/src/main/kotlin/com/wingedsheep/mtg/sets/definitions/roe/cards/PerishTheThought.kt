package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

/**
 * Perish the Thought
 * {2}{B}
 * Sorcery
 * Target opponent reveals their hand. You choose a card from it. That player shuffles that card
 * into their library.
 *
 * Coercion's reveal → choose pipeline, ending in a shuffled move to that player's library. The move
 * sits behind `ifNotEmpty`: an empty-collection shuffled move still shuffles, but per the ruling an
 * empty hand means no card is chosen and no shuffle occurs.
 */
val PerishTheThought = card("Perish the Thought") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals their hand. You choose a card from it. That player shuffles " +
        "that card into their library."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, opponent.asPlayer), revealed = true)
            val chosen = chooseExactly(1, hand, prompt = "Choose a card for that player to shuffle into their library")
            ifNotEmpty(chosen) {
                move(chosen, CardDestination.ToZone(Zone.LIBRARY, opponent.asPlayer, ZonePlacement.Shuffled))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "123"
        artist = "Austin Hsu"
        flavorText = "It removed only one idea from her mind: defiance."
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e1dd413-6e5a-4e36-b1b0-eca39e132e38.jpg?1783941982"
        ruling(
            "2010-06-15",
            "If the targeted player's hand is empty, you can't choose a card for that player to shuffle " +
                "into their library. No shuffle occurs."
        )
    }
}
