package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val DeathSpeakers = card("Death Speakers") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "Protection from black"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.BLACK)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Douglas Shuler"
        flavorText = "\"Such innocent little birds. They sing a sweet song, sitting on their fragile branch.\"\n—Grandmother Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e17c19a4-0186-45a0-89b9-d7b0fb0ddd8a.jpg?1783947302"
    }
}
