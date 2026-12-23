package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val MindRavel = card("Mind Ravel") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player discards a card.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val player = target(Targets.Player)
        effect = Patterns.Hand.discardCards(1, player) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "147"
        artist = "Mark Tedin"
        flavorText = "An end to reason, an end to order. Forget all that has been."
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61cf3ac5-985d-4b48-b230-d5ae4ab1ace8.jpg?1783947498"
        ruling("2004-10-04", "You still draw a card if opponent had no cards in hand.")
    }
}
