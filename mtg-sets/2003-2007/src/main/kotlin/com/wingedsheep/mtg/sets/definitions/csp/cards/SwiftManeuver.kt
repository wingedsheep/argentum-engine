package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val SwiftManeuver = card("Swift Maneuver") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent the next 2 damage that would be dealt to any target this turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val any = target(Targets.Any)
        effect = Effects.PreventNextDamage(2, any) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "21"
        artist = "Michael Sutfin"
        flavorText = "Darien's call to Yavimaya would have fallen red to the snow had it not been for the agility of the aesthir."
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f97ef40-9d07-47fa-ad4b-45f26f7351c9.jpg?1783943366"
    }
}
