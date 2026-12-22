package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats

/**
 * Castle Raptors
 * {4}{W}
 * Creature — Bird Soldier
 * 3/3
 * Flying
 * As long as this creature is untapped, it gets +0/+2.
 */
val CastleRaptors = card("Castle Raptors") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird Soldier"
    oracleText = "Flying\nAs long as this creature is untapped, it gets +0/+2."
    power = 3
    toughness = 3

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(0, 2, Filters.Self),
            condition = Conditions.SourceIsUntapped,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "5"
        artist = "Christopher Moeller"
        flavorText = "\"Each place we see is as ruined and lifeless as the last. So here we stay, because this ruin is *ours*.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4a3ed1e-f07e-486d-8a44-b2fbfaffa547.jpg?1783943257"
    }
}
