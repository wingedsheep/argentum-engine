package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SkyshroudCondor = card("Skyshroud Condor") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird"
    power = 2
    toughness = 2
    oracleText = "Cast this spell only if you've cast another spell this turn.\n" +
        "Flying"

    spell {
        castOnlyIf(Conditions.YouCastSpellsThisTurn(1))
    }

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "88"
        artist = "Doug Chaffee"
        flavorText = "Condor's flight augurs sleepless night.\n—Skyshroud proverb"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7d05ef5-c046-4929-b59d-988f0313a645.jpg?1783946650"
    }
}
