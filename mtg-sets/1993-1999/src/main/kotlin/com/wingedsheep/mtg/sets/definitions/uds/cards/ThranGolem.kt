package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats

/**
 * Thran Golem — Urza's Destiny #141 (canonical printing)
 * {5} · Artifact Creature — Golem · 3/3
 *
 * As long as this creature is enchanted, it gets +2/+2 and has flying, first strike, and trample.
 *
 * Every half is a self-scoped static behind the Gate Hound / Pillar of War gate,
 * `Conditions.SourceMatches(GameObjectFilter.Any.enchanted())` — at least one Aura attached,
 * whoever controls it.
 */
val ThranGolem = card("Thran Golem") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 3
    oracleText = "As long as this creature is enchanted, it gets +2/+2 and has flying, first strike, and trample."

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.enchanted())
        ability = ModifyStats(powerBonus = 2, toughnessBonus = 2, filter = Filters.Self)
    }

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.enchanted())
        ability = GrantKeyword(Keyword.FLYING, Filters.Self)
    }

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.enchanted())
        ability = GrantKeyword(Keyword.FIRST_STRIKE, Filters.Self)
    }

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.enchanted())
        ability = GrantKeyword(Keyword.TRAMPLE, Filters.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "Ron Spears"
        flavorText = "Karn felt more secure about his value to Urza when he realized he didn't need regular trimming."
        imageUri = "https://cards.scryfall.io/normal/front/5/7/5778c52b-248b-4131-b5c0-12ea1986786e.jpg?1783946053"
    }
}
