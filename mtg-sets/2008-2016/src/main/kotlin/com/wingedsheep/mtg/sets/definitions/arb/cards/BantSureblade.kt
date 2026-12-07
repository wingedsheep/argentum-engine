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
 * Bant Sureblade
 * {G/U}{W}
 * Creature — Human Soldier
 * 2/1
 * As long as you control another multicolored permanent, this creature gets +1/+1 and has first strike.
 */
val BantSureblade = card("Bant Sureblade") {
    manaCost = "{G/U}{W}"
    colorIdentity = "GUW"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 1
    oracleText = "As long as you control another multicolored permanent, this creature gets +1/+1 and has first strike."

    val anotherMulticolored = Conditions.YouControl(
        GameObjectFilter.Permanent and GameObjectFilter.Multicolored,
        excludeSelf = true
    )
    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.source())
        condition = anotherMulticolored
    }
    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter.source())
        condition = anotherMulticolored
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "143"
        artist = "Michael Komarck"
        flavorText = "Soldiers who fought through Grixis learned to hit first, recite the prayer of Asha later."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/162feb2b-e641-4338-bcf1-1f7e7a11bb9d.jpg?1783942409"
    }
}
