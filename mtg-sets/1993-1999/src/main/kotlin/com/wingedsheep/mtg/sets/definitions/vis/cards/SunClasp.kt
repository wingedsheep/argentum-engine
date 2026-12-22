package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SunClasp = card("Sun Clasp") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+3.\n" +
        "{W}: Return enchanted creature to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 3)
    }

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.ReturnToHand(EffectTarget.EnchantedCreature)
        description = "{W}: Return enchanted creature to its owner's hand."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "21"
        artist = "John Coulthart"
        flavorText = "\"And darkness shall be cast from me\nFor my soul resides in the Sun.\"\n—Femeref dirge"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3f1fb74-bc08-4c3b-9fbe-da6973aaeaa2.jpg?1783947003"
    }
}
