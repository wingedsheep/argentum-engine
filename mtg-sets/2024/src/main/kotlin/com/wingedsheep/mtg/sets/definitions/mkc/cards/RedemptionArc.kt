package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val RedemptionArc = card("Redemption Arc") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has indestructible and is goaded. (It attacks each combat if able and attacks " +
        "a player other than you if able.)\n" +
        "{1}{W}: Exile enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = Goaded()
    }

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        effect = Effects.Exile(EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Dominik Mayer"
        flavorText = "Crime doesn't pay nearly as well as the Agency."
        imageUri = "https://cards.scryfall.io/normal/front/9/6/960b84b6-febf-4926-9c7b-05efa0e0e11f.jpg?1783913051"
    }
}
