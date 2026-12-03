package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Razorfield Rhino
 * {6}
 * Artifact Creature — Rhino
 * 4/4
 * Metalcraft — This creature gets +2/+2 as long as you control three or more artifacts.
 *
 * The Rhino is itself an artifact, so it counts toward its own metalcraft: two more artifacts
 * turn it on.
 */
val RazorfieldRhino = card("Razorfield Rhino") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Rhino"
    power = 4
    toughness = 4
    oracleText = "Metalcraft — This creature gets +2/+2 as long as you control three or more artifacts."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 2, toughnessBonus = 2, filter = GroupFilter.source()),
            condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Kekai Kotaki"
        flavorText = "Adapted to tread on razorgrass, the rhino proved adept at treading on Phyrexians as well."
        imageUri = "https://cards.scryfall.io/normal/front/2/0/2019a1b4-7f88-4c8a-9ef4-bdfbd2f9e9cc.jpg"
    }
}
