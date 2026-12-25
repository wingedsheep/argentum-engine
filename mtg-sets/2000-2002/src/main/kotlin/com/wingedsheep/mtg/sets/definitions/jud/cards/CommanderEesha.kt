package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val CommanderEesha = card("Commander Eesha") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Bird Soldier"
    power = 2
    toughness = 4
    oracleText = "Flying, protection from creatures"

    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.Protection(ProtectionScope.CardType("Creature")))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/3607f6a9-b8d2-4119-9f70-95dcedc0662d.jpg"
    }
}
