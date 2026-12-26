package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.references.Player

val Suppress = card("Suppress") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player exiles all cards from their hand face down. At the beginning of the end step of " +
        "that player's next turn, that player returns those cards to their hand."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, t.asPlayer)
            val hidden = moveTracked(hand, CardDestination.ToZone(Zone.EXILE, t.asPlayer), faceDown = FaceDownMode.HIDDEN)
            run(Effects.CreateDelayedTrigger(
                step = Step.END,
                timing = DelayedTriggerTiming.NEXT_TURN,
                fireOnPlayer = t,
                carry = listOf(hidden),
                effect = Effects.Pipeline { toHand(hidden, Player.TriggeringPlayer) }
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Terese Nielsen & Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/642eefde-8727-44ff-9e04-373abfcd0679.jpg?1783945346"
    }
}
