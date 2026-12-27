package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SettlementBlacksmith = card("Settlement Blacksmith") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Artificer"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, if you control an Equipment, draw a card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControl(GameObjectFilter.Permanent.withSubtype(Subtype.EQUIPMENT))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "280"
        artist = "Daniel Correia"
        flavorText = "\"Weapons, armor, shields, or tools—whatever the Raven Clan needs, my forge will provide.\"\n—Gunnar of Ravensthorpe"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/301310b3-c031-4fd3-a47e-9645b6177329.jpg?1783910897"
    }
}
