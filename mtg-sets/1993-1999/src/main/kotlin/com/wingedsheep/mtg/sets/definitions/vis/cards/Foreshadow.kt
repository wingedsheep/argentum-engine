package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val Foreshadow = card("Foreshadow") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose a card name, then target opponent mills a card. If a card with the chosen name was milled " +
        "this way, you draw a card.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val chosenName = chooseCardName()
            val milled = mill(1, opponent.asPlayer)
            ifNotEmpty(milled, GameObjectFilter.Any.namedFromVariable(chosenName)) {
                run(Effects.DrawCards(1))
            }
            run(Effects.CreateDelayedTrigger(
                step = Step.UPKEEP,
                timing = DelayedTriggerTiming.NEXT_TURN,
                effect = Effects.DrawCards(1)
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "George Pratt"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d54c51de-bfac-4198-a7c4-37b4db74e525.jpg?1783947000"
        ruling("2004-10-04", "You name the card on resolution.")
    }
}
