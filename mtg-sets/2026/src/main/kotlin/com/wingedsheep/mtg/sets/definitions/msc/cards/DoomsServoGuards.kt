package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DoomsServoGuards = card("Doom's Servo-Guards") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Robot Villain"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, you gain 2 life and mill two cards. (Put the top two cards of your " +
        "library into your graveyard.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(2) then Patterns.Library.mill(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "535"
        artist = "Lixin Yin"
        flavorText = "\"My robot army stands guard night and day! For no one knows what is best for you—except your mighty sovereign!\"\n—Doctor Doom"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0f35123-a6c2-4887-aa1f-8812c599dc33.jpg?1783903106"
    }
}
