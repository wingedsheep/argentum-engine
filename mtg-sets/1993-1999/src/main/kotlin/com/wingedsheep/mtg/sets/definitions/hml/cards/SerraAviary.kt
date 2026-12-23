package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SerraAviary = card("Serra Aviary") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "World Enchantment"
    oracleText = "Creatures with flying get +1/+1."

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Nicola Leonard"
        flavorText = "\"Serra, like Feroz, is long since dead. But remember, Daria: her spirit shall survive so long as the Homelands do.\"\n—Taysir"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/688a8de2-0167-4b35-a38d-3574034a892c.jpg?1783947301"
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
    }
}
