package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val CemeteryGate = card("Cemetery Gate") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 5
    oracleText = "Defender (This creature can't attack.)\n" +
        "Protection from black"

    keywords(Keyword.DEFENDER)
    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.BLACK)))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44a"
        artist = "Melissa A. Benson"
        flavorText = "\"It keeps some out, yes. It also keeps others in!\"\n—Grandmother Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c6f0614-06dc-4bd2-b8b9-d951ae27db21.jpg?1783947292"
    }
}
