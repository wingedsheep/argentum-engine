package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Kitesail Apprentice — Worldwake #10
 * {W} · Creature — Kor Soldier · 1/1
 *
 * As long as this creature is equipped, it gets +1/+1 and has flying.
 *
 * Same shape as Skyhunter Cub: two self-scoped statics (layer 6 keyword grant, layer 7c stat bump)
 * behind one "is equipped" gate, re-read on every projection.
 */
val KitesailApprentice = card("Kitesail Apprentice") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Soldier"
    power = 1
    toughness = 1
    oracleText = "As long as this creature is equipped, it gets +1/+1 and has flying."

    staticAbility {
        ability = GrantKeyword(keyword = Keyword.FLYING.name, filter = GroupFilter.source())
        condition = Conditions.SourceMatches(GameObjectFilter.Any.equipped())
    }

    staticAbility {
        ability = ModifyStats(powerBonus = 1, toughnessBonus = 1, filter = GroupFilter.source())
        condition = Conditions.SourceMatches(GameObjectFilter.Any.equipped())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Austin Hsu"
        flavorText = "Carving lines through the sky, kite sailors map trails for the pilgrims below to follow."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88e2315e-41d9-4e46-bee4-c8f92e91e2a9.jpg?1783942067"
    }
}
