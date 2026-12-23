package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ForceVoid = card("Force Void") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller pays {1}.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{1}") then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Mark Tedin"
        flavorText = "\"My mind and spirit are one—a barrier not readily passed.\"\n—Gustha Ebbasdotter, Kjeldoran Royal Mage"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/226555ba-22af-45f1-a3f4-d265f8685dd5.jpg?1783947515"
    }
}
