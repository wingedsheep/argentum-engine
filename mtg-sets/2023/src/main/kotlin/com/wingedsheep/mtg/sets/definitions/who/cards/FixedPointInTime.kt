package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FixedPointInTime = card("Fixed Point in Time") {
    colorIdentity = ""
    typeLine = "Phenomenon"
    oracleText = "When you encounter Fixed Point in Time, until your next turn, if a player would planeswalk as a result of rolling the planar die, chaos ensues instead. (Then planeswalk away from this phenomenon.)"

    triggeredAbility {
        trigger = VariantTriggers.encounter()
        effect = VariantEffects.replacePlaneswalkWithChaosUntilNextTurn()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "582"
        artist = "Syd Mills"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a05478f9-3a9a-4887-a8e7-63550eaa6030.jpg?1783914469"
    }
}
