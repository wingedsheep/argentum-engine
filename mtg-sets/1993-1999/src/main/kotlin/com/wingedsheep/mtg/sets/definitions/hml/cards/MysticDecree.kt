package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.RemoveKeywordStatic
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MysticDecree = card("Mystic Decree") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "World Enchantment"
    oracleText = "All creatures lose flying and islandwalk."

    staticAbility {
        ability = RemoveKeywordStatic(Keyword.FLYING, GroupFilter.AllCreatures)
    }

    staticAbility {
        ability = RemoveKeywordStatic(Keyword.ISLANDWALK, GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Liz Danforth"
        flavorText = "\"Curse Reveka, and curse her coddled conjurers. Their sorcerers' school shall yet be ours.\"\n—Irini Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b069e6a-2c0e-4fc9-8e19-08bf1245a6c0.jpg?1783947295"
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
    }
}
