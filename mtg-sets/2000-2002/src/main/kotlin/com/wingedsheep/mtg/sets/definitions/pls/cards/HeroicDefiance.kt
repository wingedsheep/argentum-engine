package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val HeroicDefiance = card("Heroic Defiance") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +3/+3 unless it shares a color with the most common color among all " +
        "permanents or a color tied for most common."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val sharedLeaders = Color.entries.map { color ->
        Conditions.All(
            Conditions.EnchantedPermanentMatches(GameObjectFilter.Any.withColor(color, fixedColor = true)),
            Conditions.ColorIsMostCommon(color, fixedColor = true)
        )
    }

    staticAbility {
        condition = Conditions.Not(Conditions.Any(*sharedLeaders.toTypedArray()))
        ability = ModifyStats(3, 3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Terese Nielsen"
        flavorText = "\"Wear courage as your armor. Wield honor as your blade.\"\n—Gerrard"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0dc1aa36-5d3b-4d25-9d54-937cdabf72a4.jpg?1783945630"
    }
}
