package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Esper Stormblade
 * {W/B}{U}
 * Artifact Creature — Vedalken Wizard
 * 2/1
 * As long as you control another multicolored permanent, this creature gets +1/+1 and has flying.
 */
val EsperStormblade = card("Esper Stormblade") {
    manaCost = "{W/B}{U}"
    colorIdentity = "WUB"
    typeLine = "Artifact Creature — Vedalken Wizard"
    power = 2
    toughness = 1
    oracleText = "As long as you control another multicolored permanent, this creature gets +1/+1 and has flying."

    val anotherMulticolored = Conditions.YouControl(
        GameObjectFilter.Permanent and GameObjectFilter.Multicolored,
        excludeSelf = true
    )
    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.source())
        condition = anotherMulticolored
    }
    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.source())
        condition = anotherMulticolored
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "132"
        artist = "Matt Stewart"
        flavorText = "Stormcallers came to appreciate the novelty of Jund's volcanic updrafts."
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e60ac6f0-fdec-4e2c-86c6-02d36c7bbaf5.jpg?1783942412"
    }
}
