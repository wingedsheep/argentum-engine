package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val BlessedWine = card("Blessed Wine") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "You gain 1 life.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        effect = Effects.GainLife(1) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "7"
        artist = "Kaja Foglio"
        flavorText = "\"May the bounty of Kjeld enrich your days.\"\n—Halvor Arenson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b9a92f9-9bbc-4887-9fbc-0f7212fd5e66.jpg?1783947531"
    }
}
