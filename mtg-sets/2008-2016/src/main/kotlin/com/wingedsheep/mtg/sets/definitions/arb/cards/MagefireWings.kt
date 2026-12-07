package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Magefire Wings
 * {U}{R}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature gets +2/+0 and has flying.
 */
val MagefireWings = card("Magefire Wings") {
    manaCost = "{U}{R}"
    colorIdentity = "RU"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+0 and has flying."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 0)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Giving a thing wings does not take away its fear of flight—or its fear of fire, for that matter."
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be18c2d9-60c4-454b-b6c7-7c22ed2985fb.jpg"
    }
}
