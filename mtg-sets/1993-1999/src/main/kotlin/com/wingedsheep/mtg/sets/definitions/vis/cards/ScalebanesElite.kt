package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val ScalebanesElite = card("Scalebane's Elite") {
    manaCost = "{3}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Human Soldier"
    power = 4
    toughness = 4
    oracleText = "Protection from black"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.BLACK)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "135"
        artist = "Steve Luke"
        flavorText = "\"With Rashida's blades, my guiding vision and the luck of the blessed, today we will free Mangara!\"\n—Asmira, Holy Avenger"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3bff610-783a-46b7-bd15-061da41027bb.jpg?1783946977"
    }
}
