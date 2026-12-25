package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.KeywordAbility

val HatcherySliver = card("Hatchery Sliver") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "Replicate {1}{G} (When you cast this spell, copy it for each time you paid its replicate cost.)\n" +
        "Each Sliver spell you cast has replicate. The replicate cost is equal to its mana cost. (A copy " +
        "of a permanent spell becomes a token.)"

    keywordAbility(KeywordAbility.replicate("{1}{G}"))

    staticAbility {
        ability = GrantKeywordToOwnSpells(Keyword.REPLICATE, GameObjectFilter.Any.withSubtype("Sliver"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "741"
        artist = "Svetlin Velinov"
        flavorText = "A single survivor can repopulate a devastated hive within a week."
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15d2737c-d8ef-4b03-9316-be3f61288d3c.jpg?1783915479"
    }
}
