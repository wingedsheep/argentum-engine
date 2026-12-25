package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

val ZeriamGoldenWind = card("Zeriam, Golden Wind") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Griffin"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever a Griffin you control deals combat damage to a player, create a 2/2 white Griffin " +
        "creature token with flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Griffin").youControl()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Griffin"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/8/c/8cd2c057-4cfd-4c45-a089-dbbe14b3ea53.jpg?1783921139"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "John Tedrick"
        flavorText = "\"For their courage, the griffins were granted domain over all the desert skies.\"\n—Afari, *Tales*"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7efbb9a-e0b3-412c-9ee7-a90123033999.jpg?1783921477"
    }
}
