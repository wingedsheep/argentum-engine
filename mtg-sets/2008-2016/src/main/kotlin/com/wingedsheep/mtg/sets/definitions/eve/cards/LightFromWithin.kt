package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Light from Within
 * {2}{W}{W}
 * Enchantment
 *
 * Chroma — Each creature you control gets +1/+1 for each white mana symbol in its mana cost.
 *
 * One continuous static whose bonus is evaluated per affected creature: [EffectTarget.AffectedEntity]
 * resolves to each creature in turn during projection, and `coloredManaSymbolsOf(..., WHITE)` reads
 * that creature's own printed mana cost (hybrid pips such as {W/B} count as white).
 */
val LightFromWithin = card("Light from Within") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Chroma — Each creature you control gets +1/+1 for each white mana symbol in its mana cost."

    staticAbility {
        val whitePips = DynamicAmounts.coloredManaSymbolsOf(EffectTarget.AffectedEntity, Color.WHITE)
        ability = GrantDynamicStats(
            filter = GroupFilter(GameObjectFilter.Creature.youControl()),
            powerBonus = whitePips,
            toughnessBonus = whitePips,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Aleksi Briclot"
        flavorText = "\"Muscle does not make one strong. It only masks the soul's light. True strength lies in purity of purpose.\"\n—Donal Alloway, cenn of Kinscaer"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6afda091-ed14-4bc5-8896-bdb7c95a499e.jpg?1783942694"

        ruling("2008-08-01", "Chroma abilities check only mana costs, which are found in a card's upper right corner. They don't count mana symbols that appear in a card's text box.")
        ruling("2008-08-01", "Chroma abilities count hybrid mana symbols of the appropriate color. For example, a card with mana cost {3}{U/R}{U/R} has two red mana symbols in its mana cost.")
        ruling("2008-08-01", "Light from Within affects each creature individually. For example, if you control a creature with mana cost {1}{W}{W} and a creature with mana cost {W/B}{W/B}{W/B}{W/B}{W/B}, the first creature gets +2/+2 and the second creature gets +5/+5.")
    }
}
