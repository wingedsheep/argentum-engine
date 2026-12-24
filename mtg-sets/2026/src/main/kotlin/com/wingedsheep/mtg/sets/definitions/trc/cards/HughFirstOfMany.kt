package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells

val HughFirstOfMany = card("Hugh, First of Many") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Artifact Creature — Borg"
    power = 3
    toughness = 4
    oracleText = "Artifact spells you cast have replicate {2}{U}. (Whenever you cast an artifact spell, copy it for " +
        "each time you paid its replicate cost. Each copy becomes a token.)"

    staticAbility {
        ability = GrantKeywordToOwnSpells(
            keyword = Keyword.REPLICATE,
            spellFilter = GameObjectFilter.Artifact,
            keywordCost = ManaCost.parse("{2}{U}")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "94"
        artist = "Carlos Dattoli"
        flavorText = "\"We are Hugh.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/4/7430065e-eebe-42fa-a2c9-639e4bc1b48d.jpg?1793021005"
        ruling("2026-10-07", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with replicate won't affect the copies.")
    }
}
