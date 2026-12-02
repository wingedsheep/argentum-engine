package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Jor Kadeen, the Prevailer — New Phyrexia #128
 * {3}{R}{W} · Legendary Creature — Human Warrior · 5 / 4
 *
 * First strike
 * Metalcraft — Creatures you control get +3/+0 as long as you control three or more artifacts.
 *
 * The bonus includes Jor Kadeen himself.
 */
val JorKadeenThePrevailer = card("Jor Kadeen, the Prevailer") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Legendary Creature — Human Warrior"
    power = 5
    toughness = 4
    oracleText = "First strike\n" +
        "Metalcraft — Creatures you control get +3/+0 as long as you control three or more artifacts."

    keywords(Keyword.FIRST_STRIKE)

    staticAbility {
        condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)
        ability = ModifyStats(powerBonus = 3, toughnessBonus = 0, filter = GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Austin Hsu"
        flavorText = "\"As long as my hand holds a blade, there's hope for a pure Mirrodin once again.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfd8d7de-a2e1-4f83-85f9-7057eebf0c37.jpg?1783941297"
    }
}
