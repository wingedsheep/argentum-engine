package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val Flare = card("Flare") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Flare deals 1 damage to any target.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val recipient = target(Targets.Any)
        effect = Effects.DealDamage(1, recipient) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "185"
        artist = "Drew Tucker"
        flavorText = "\"I strive for elegance and speed in my work.\"\n—Jaya Ballard, Task Mage"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5350236-7bd2-462d-9768-50087626c764.jpg?1783947490"
    }
}
