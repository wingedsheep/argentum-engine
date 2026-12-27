package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val PathOfAngersFlame = card("Path of Anger's Flame") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Arcane"
    oracleText = "Creatures you control get +2/+0 until end of turn."

    spell {
        effect = Patterns.Group.modifyStatsForAll(2, 0, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "109"
        artist = "Pat Lee"
        flavorText = "\"Walking the path of the kami only leaves you with singed feet.\"\n—Soratami saying"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/046fd4b1-d3a4-4859-a0d4-0e8341e6c6c7.jpg?1783944145"
    }
}
