package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Rhox Pikemaster
 * {2}{W}{W}
 * Creature — Rhino Soldier
 * 3/3
 * First strike (This creature deals combat damage before creatures without first strike.)
 * Other Soldier creatures you control have first strike.
 */
val RhoxPikemaster = card("Rhox Pikemaster") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Rhino Soldier"
    power = 3
    toughness = 3
    oracleText = "First strike (This creature deals combat damage before creatures without first strike.)\n" +
        "Other Soldier creatures you control have first strike."

    keywords(Keyword.FIRST_STRIKE)

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SOLDIER).youControl(), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Steve Prescott"
        flavorText = "When the rhoxes charge, everyone else knows which way to run."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3684a28-e819-4909-912e-dec4a9cf1b11.jpg"
    }
}
