package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val StenchOfDecay = card("Stench of Decay") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Nonartifact creatures get -1/-1 until end of turn."

    spell {
        effect = Patterns.Group.modifyStatsForAll(-1, -1, GroupFilter(GameObjectFilter.Creature.nonartifact()))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61a"
        artist = "Heather Hudson"
        flavorText = "\"Disa is dead, and I am left. I shall allow no others to succumb to this pestilence.\"\n—Kolbjörn, High Honored Druid"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9a45644-549a-4eaa-8367-b170027bd5a2.jpg?1783947183"
    }
}
