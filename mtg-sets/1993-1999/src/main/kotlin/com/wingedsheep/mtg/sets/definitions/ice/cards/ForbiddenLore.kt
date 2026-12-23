package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ForbiddenLore = card("Forbidden Lore") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land has \"{T}: Target creature gets +2/+1 until end of turn.\""

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val creature = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(2, 1, creature)
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "236"
        artist = "Christopher Rush"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fc225cf-4fe2-4a5b-828e-ffcb99e404e8.jpg?1783947478"
        ruling("2008-10-01", "Forbidden Lore grants an activated ability to the enchanted land. Only that land’s controller can activate the ability.")
    }
}
