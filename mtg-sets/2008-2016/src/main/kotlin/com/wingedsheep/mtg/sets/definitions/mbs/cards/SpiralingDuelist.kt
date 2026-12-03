package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Spiraling Duelist
 * {2}{R}{R}
 * Creature — Human Berserker
 * 3/1
 * Metalcraft — This creature has double strike as long as you control three or more artifacts.
 */
val SpiralingDuelist = card("Spiraling Duelist") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Berserker"
    power = 3
    toughness = 1
    oracleText = "Metalcraft — This creature has double strike as long as you control three or more artifacts."

    staticAbility {
        condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "76"
        artist = "Karl Kopinski"
        flavorText = "\"I never move the same way twice. Those rotters can't grasp chaos.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81ac77ab-e51a-4c5c-ab6b-3fb610a5fa27.jpg?1783941376"
    }
}
