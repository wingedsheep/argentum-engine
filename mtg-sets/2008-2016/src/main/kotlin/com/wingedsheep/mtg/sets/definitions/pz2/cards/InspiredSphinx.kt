package com.wingedsheep.mtg.sets.definitions.pz2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val InspiredSphinx = card("Inspired Sphinx") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sphinx"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "When this creature enters, draw cards equal to the number of opponents you have.\n" +
        "{3}{U}: Create a 1/1 colorless Thopter artifact creature token with flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(DynamicAmounts.playerCount(Player.EachOpponent))
    }

    activatedAbility {
        cost = Costs.Mana("{3}{U}")
        effect = Effects.CreateToken(
            power = 1, toughness = 1, creatureTypes = setOf("Thopter"),
            artifactToken = true, keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/b/f/bfd6132f-c96b-4ce0-ac4d-c46356afc767.jpg?1789735223",
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "70779"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03056f18-96a4-49d6-bc94-147f11ad6ae7.jpg?1783933916"
    }
}
