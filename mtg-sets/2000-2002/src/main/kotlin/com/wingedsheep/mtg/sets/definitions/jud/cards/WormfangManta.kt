package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val WormfangManta = card("Wormfang Manta") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Nightmare Fish Beast"
    power = 6
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature enters, you skip your next turn.\n" +
        "When this creature leaves the battlefield, you take an extra turn after this one."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.SkipNextTurn()
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.TakeExtraTurn()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc9bf91d-6f7c-4fb5-bbc6-c012212e62e9.jpg"
    }
}
