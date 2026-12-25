package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val PatronOfTheArts = card("Patron of the Arts") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon Noble"
    power = 3
    toughness = 1
    oracleText = "When this creature enters or dies, create a Treasure token. (It's an artifact with \"{T}, " +
        "Sacrifice this token: Add one mana of any color.\")"

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.dies())
        effect = Effects.CreateTreasure()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "191"
        artist = "Julia Metzger"
        flavorText = "\"It's okay. My mother owns the museum.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10b2b8ca-7433-4bfe-abab-e19128e46a1d.jpg?1783922732"
    }
}
