package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SickbayOrderly = card("Sickbay Orderly") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Caitian Doctor"
    power = 3
    toughness = 2
    oracleText = "Lifelink (Damage dealt by this creature also causes you to gain that much life.)"

    keywords(Keyword.LIFELINK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "138"
        artist = "Thanh Tuấn"
        flavorText = "\"I never thought size or strength was particularly important in a medical officer, but I can now say with certainty that they have their uses.\"\n—Dr. Beverly Crusher"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d78afa7d-1952-46e9-bdaf-870b27c77844.jpg?1785980993"
    }
}
