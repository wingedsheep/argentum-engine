package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val IllusionaryWall = card("Illusionary Wall") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion Wall"
    power = 7
    toughness = 4
    oracleText = "Defender, flying, first strike\n" +
        "Cumulative upkeep {U} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)"

    keywords(Keyword.DEFENDER, Keyword.FLYING, Keyword.FIRST_STRIKE)
    cumulativeUpkeep(ManaCost.parse("{U}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Mark Poole"
        flavorText = "\"Let them see what is not there and feel what does not touch them. When they no longer trust their senses, that is the time to strike.\"\n—Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/6430e8e2-fee3-4744-820e-d6e16cb992bd.jpg?1783947514"
    }
}
