package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

/**
 * Vulshok Refugee
 * {1}{R}{R}
 * Creature — Human Warrior
 * 3/2
 * Protection from red
 */
val VulshokRefugee = card("Vulshok Refugee") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    power = 3
    toughness = 2
    oracleText = "Protection from red"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.RED)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "101"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b1615ec-21b3-4575-8b02-fd2bccb930ba.jpg?1783941304"
    }
}
