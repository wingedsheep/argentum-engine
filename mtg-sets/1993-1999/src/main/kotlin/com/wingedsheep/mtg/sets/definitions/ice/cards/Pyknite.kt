package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val Pyknite = card("Pyknite") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ouphe"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, draw a card at the beginning of the next turn's upkeep."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "258"
        artist = "Edward P. Beard, Jr."
        flavorText = "\"Never cross a Pyknite, if you value your scalp.\"\n—Lovisa Coldeyes, Balduvian Chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6ffc64e4-ae3c-49f9-8ed6-518dd497bfe6.jpg?1783947474"
    }
}
