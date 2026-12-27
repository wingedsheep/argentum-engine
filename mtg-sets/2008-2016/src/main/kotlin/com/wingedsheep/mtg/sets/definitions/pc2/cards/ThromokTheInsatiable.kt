package com.wingedsheep.mtg.sets.definitions.pc2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.KeywordAbility

val ThromokTheInsatiable = card("Thromok the Insatiable") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "GR"
    typeLine = "Legendary Creature — Hellion"
    power = 0
    toughness = 0
    oracleText = "Devour X, where X is the number of creatures devoured this way (As this creature enters, you may sacrifice any number of creatures. It enters with X +1/+1 counters on it for each of those creatures.)"

    keywords(Keyword.DEVOUR)
    keywordAbility(KeywordAbility.Devour(multiplier = null))
    replacementEffect(EntersWithDevour(multiplier = null))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "106"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59d8d22b-d5e7-412e-86e6-b7cd7c71dbb5.jpg?1783940592"
        ruling("2012-06-01", "For example, if Thromok devours one creature, it will enter with one +1/+1 counter on it. If it devours two creatures, it will enter with two +1/+1 counters for each of them, for a total of four +1/+1 counters. Devouring three creatures will produce nine +1/+1 counters, and so on.")
    }
}
