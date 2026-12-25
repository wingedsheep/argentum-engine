package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val PrizedStatue = card("Prized Statue") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When this artifact enters or is put into a graveyard from the battlefield, create a Treasure " +
        "token. (It's an artifact with \"{T}, Sacrifice this token: Add one mana of any color.\")"

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.dies())
        effect = Effects.CreateTreasure()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "334"
        artist = "Ben Wootten"
        flavorText = "To the cultists, the sacred idol was priceless. To the adventurers, it was worth about two sturdy mules and a barrel of ale."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58a49829-c354-4823-8cc1-a159fc46c0d7.jpg?1783922667"
    }
}
