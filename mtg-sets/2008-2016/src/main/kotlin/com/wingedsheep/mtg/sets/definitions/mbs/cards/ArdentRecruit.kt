package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Ardent Recruit
 * {W}
 * Creature — Human Soldier
 * 1/1
 * Metalcraft — This creature gets +2/+2 as long as you control three or more artifacts.
 */
val ArdentRecruit = card("Ardent Recruit") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "Metalcraft — This creature gets +2/+2 as long as you control three or more artifacts."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 2, toughnessBonus = 2, filter = GroupFilter.source()),
            condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Mike Bierek"
        flavorText = "\"We lost our homes and our kin. We won't let those rotters take our future as well.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69c42dac-f0b3-41aa-b3b2-f203e265131d.jpg"
    }
}
