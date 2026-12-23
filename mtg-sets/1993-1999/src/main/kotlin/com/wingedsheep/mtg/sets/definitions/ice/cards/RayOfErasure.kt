package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val RayOfErasure = card("Ray of Erasure") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target player mills a card.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(1, player) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Mike Raabe"
        flavorText = "\"What is real can be unreal.\"\n—Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a09fc0b-7b9c-4283-8336-f2607f5ffaf5.jpg?1783947510"
    }
}
