package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Shimmering Wings — Tempest #87
 * {U}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature has flying.
 * {U}: Return this Aura to its owner's hand.
 */
val ShimmeringWings = card("Shimmering Wings") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has flying.\n" +
        "{U}: Return this Aura to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING)
    }

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.Move(EffectTarget.Self, Zone.HAND)
        description = "{U}: Return this Aura to its owner's hand."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Steve Luke"
        flavorText = "The brighter the wings, the deeper the impact crater."
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6a8dc46-04c7-479a-90c1-b55e6c67e0e3.jpg?1783946651"
    }
}
