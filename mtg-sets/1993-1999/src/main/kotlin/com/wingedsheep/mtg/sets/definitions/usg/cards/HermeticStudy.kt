package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val HermeticStudy = card("Hermetic Study") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"{T}: This creature deals 1 damage to any target.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Tap
            val t = target(Targets.Any)
            effect = Effects.DealDamage(1, t)
        })
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Ron Spencer"
        flavorText = "\"Books can be replaced; a prize student cannot. Be patient.\"\n—Urza, to Barrin"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/8321888a-a450-4c15-9461-255cfaa05367.jpg?1783946360"
    }
}
