package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val BullElephant = card("Bull Elephant") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, sacrifice it unless you return two Forests you control to their " +
        "owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.ReturnToHand(GameObjectFilter.Land.withSubtype(Subtype.FOREST), count = 2),
            suffer = SacrificeSelfEffect
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Steve White"
        flavorText = "Four gray trees and a long, coiling snake. What am I?\n—Zhalfirin riddle"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa7f5f41-ed30-412b-b51e-37d26e9e6455.jpg?1783946985"
    }
}
