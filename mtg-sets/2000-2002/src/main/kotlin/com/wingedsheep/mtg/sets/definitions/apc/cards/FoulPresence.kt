package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FoulPresence = card("Foul Presence") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets -1/-1 and has \"{T}: Target creature gets -1/-1 until end of turn.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(-1, -1)
    }

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Tap
            val t = target(TargetFilter.Creature)
            effect = Effects.ModifyStats(-1, -1, t)
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Ray Lago"
        flavorText = "The Phyrexians have one word that means both \"evolution\" and \"pain.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c5a6fa8-d422-4e56-9e7b-2ff2fc8aecfe.jpg?1783945350"
    }
}
