package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val IridescentAngel = card("Iridescent Angel") {
    manaCost = "{5}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Flying, protection from each color"

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.protectionFrom(*Color.entries.toTypedArray()))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "288"
        artist = "Matt Cavotta"
        flavorText = "She enraptures all, encompasses all, endures all."
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3bce4f8-3a3f-4ec2-9b37-10bb12713afc.jpg?1783945206"
        ruling("2004-10-04", "This card has Protection from Black, from Blue, from Red, from White, and from Green. This is the definition of “All Colors”. This means it is possible to use an effect that removes one color of protection, such as just black, on this card.")
    }
}
