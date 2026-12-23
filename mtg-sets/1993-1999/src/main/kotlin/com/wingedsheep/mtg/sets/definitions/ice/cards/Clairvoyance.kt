package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val Clairvoyance = card("Clairvoyance") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Look at target player's hand.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val player = target(Targets.Player)
        effect = Effects.LookAtHand(player) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Ken Meyer, Jr."
        flavorText = "\"As we followed the ice wall, we had the distinct feeling of being watched. Many of the party wanted to turn back.\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46740353-e2ba-4d80-a97d-1368bc67bf30.jpg?1783947517"
    }
}
