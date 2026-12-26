package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val Blastoderm = card("Blastoderm") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 5
    toughness = 5
    oracleText = "Shroud (This creature can't be the target of spells or abilities.)\n" +
        "Fading 3 (This creature enters with three fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)"

    keywords(Keyword.SHROUD)

    keywordAbility(KeywordAbility.fading(3))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "102"
        artist = "Eric Peterson"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9db5d6c2-b11f-442a-b172-c0c99c9bec07.jpg?1783945818"
    }
}
