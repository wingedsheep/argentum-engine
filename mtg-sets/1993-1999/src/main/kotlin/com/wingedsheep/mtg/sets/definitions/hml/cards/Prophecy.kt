package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val Prophecy = card("Prophecy") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Reveal the top card of target opponent's library. If it's a land, you gain 1 life. Then that " +
        "player shuffles.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, opponent.asPlayer))
            reveal(top)
            ifNotEmpty(top, filter = GameObjectFilter.Land) {
                run(Effects.GainLife(1))
            }
            run(Effects.ShuffleLibrary(opponent))
        } then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "11"
        artist = "Christopher Rush"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f514eb63-3a4e-4410-ba3d-487cf81f7063.jpg?1783947302"
        ruling("2004-10-04", "The shuffling and drawing of a card next upkeep happens even if the card is not a land.")
    }
}
