package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val BelovedChaplain = card("Beloved Chaplain") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "Protection from creatures"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.CardType("Creature")))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "11"
        artist = "Darrell Riche"
        flavorText = "Nomad and Nantuko, eagle and elephant; all the birds and beasts are charmed by his quiet dignity."
        imageUri = "https://cards.scryfall.io/normal/front/d/e/decec62b-7ac4-4097-9215-5db18db2dec6.jpg?1783945282"
    }
}
