package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val ChekovAndMccoy = card("Chekov and McCoy") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Human Pilot Doctor"
    power = 3
    toughness = 3
    oracleText = "Whenever you put one or more +1/+1 counters on Chekov and McCoy, you may draw that many cards. Do " +
        "this only once each turn."

    triggeredAbility {
        trigger = Triggers.self.getsCounters(CounterType.PLUS_ONE_PLUS_ONE, by = Player.You)
        optional = true
        effectOncePerTurn = true
        effect = Effects.DrawCards(DynamicAmounts.triggerCountersPlaced())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "183"
        artist = "JB Casacop"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb40c889-15e0-4a01-bec1-2148b17ad382.jpg?1793187639"
    }
}
