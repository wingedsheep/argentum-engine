package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SekKuarDeathkeeper = card("Sek'Kuar, Deathkeeper") {
    manaCost = "{2}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Orc Shaman"
    power = 4
    toughness = 3
    oracleText = "Whenever another nontoken creature you control dies, create a 3/1 black and red Graveborn " +
        "creature token with haste."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().nontoken()).dies()
        effect = Effects.CreateToken(
            count = 1, power = 3, toughness = 1,
            colors = setOf(Color.BLACK, Color.RED),
            creatureTypes = setOf("Graveborn"), keywords = setOf(Keyword.HASTE),
            imageUri = "https://cards.scryfall.io/normal/front/0/7/07ab0fbc-293e-4917-9792-fdc9b512713d.jpg?1783915244"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Jeff Miracola"
        flavorText = "Karplusan legend told of an orc so cruel that he burned his own followers in rage—yet so revered that they rose from their pyres to serve him."
        imageUri = "https://cards.scryfall.io/normal/front/9/2/9257bb20-de32-460c-96cf-375acb6a0b1d.jpg?1783943322"
    }
}
