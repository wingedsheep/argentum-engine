package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val AbbeyGargoyles = card("Abbey Gargoyles") {
    manaCost = "{2}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Gargoyle"
    power = 3
    toughness = 4
    oracleText = "Flying, protection from red"

    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.RED)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "1"
        artist = "Christopher Rush"
        flavorText = "\"Though Serra has not been seen for twenty years, her Gargoyles still watch over our city and punish the guilty.\"\n—Gulsen, Abbey Matron"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71a5d8de-25f1-4070-a7a6-dc3f2339ce30.jpg?1783947304"
    }
}
