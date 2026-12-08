package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Cumber Stone
 * {3}{U}
 * Artifact
 * Creatures your opponents control get -1/-0.
 */
val CumberStone = card("Cumber Stone") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "Creatures your opponents control get -1/-0."

    staticAbility {
        ability = ModifyStats(
            powerBonus = -1,
            toughnessBonus = 0,
            filter = GroupFilter(GameObjectFilter.Creature.opponentControls()),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "24"
        artist = "Warren Mahy"
        flavorText = "\"The stone is more potent than ever. The flesh that creeps into our land will become even more slovenly and weak.\"\n—Niclavs, archmage of Esper"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/7963ff52-1897-4f62-a91d-b0eaf155fce9.jpg?1783942489"
    }
}
