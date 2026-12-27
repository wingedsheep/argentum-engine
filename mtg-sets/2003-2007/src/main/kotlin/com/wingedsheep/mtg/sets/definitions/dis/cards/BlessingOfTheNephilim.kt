package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BlessingOfTheNephilim = card("Blessing of the Nephilim") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+1 for each of its colors."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        val itsColors = DynamicAmounts.colorCountOf(EffectTarget.EnchantedCreature)
        ability = GrantDynamicStats(
            filter = Filters.EnchantedCreature,
            powerBonus = itsColors,
            toughnessBonus = itsColors
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "4"
        artist = "Greg Hildebrandt"
        flavorText = "\"Before the first stone was laid or the first elf-child born, the power of the nephilim was gathering. Let that power be spread by my hands.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/8/689b4ba1-5bb5-458d-8900-19a330e0093c.jpg?1783943449"
    }
}
