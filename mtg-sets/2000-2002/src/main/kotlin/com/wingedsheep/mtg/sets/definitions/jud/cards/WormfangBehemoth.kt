package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val WormfangBehemoth = card("Wormfang Behemoth") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Nightmare Fish Beast"
    power = 5
    toughness = 5
    oracleText = "When this creature enters, exile all cards from your hand.\n" +
        "When this creature leaves the battlefield, return the exiled cards to their owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            exile(gather(Zone.HAND), linkToSource = true)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileToHand()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c7f29aa-c069-4adb-b313-6a56849905d4.jpg"
    }
}
