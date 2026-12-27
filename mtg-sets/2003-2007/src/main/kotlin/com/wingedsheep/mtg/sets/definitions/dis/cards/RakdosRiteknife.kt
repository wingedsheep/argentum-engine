package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RakdosRiteknife = card("Rakdos Riteknife") {
    manaCost = "{2}"
    colorIdentity = "BR"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+0 for each blood counter on this Equipment and has \"{T}, Sacrifice " +
        "a creature: Put a blood counter on Rakdos Riteknife.\"\n" +
        "{B}{R}, Sacrifice this Equipment: Target player sacrifices a permanent of their choice for each blood " +
        "counter on this Equipment.\n" +
        "Equip {2}"

    val bloodCounters = DynamicAmounts.countersOnSelf(CounterType.BLOOD)

    staticAbility {
        ability = GrantDynamicStats(Filters.EquippedCreature, bloodCounters, DynamicAmounts.fixed(0))
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature))
                effect = Effects.AddCounters(CounterType.BLOOD, 1, EffectTarget.GrantingSource)
                description = "{T}, Sacrifice a creature: Put a blood counter on Rakdos Riteknife."
            }
        )
    }

    // The Equipment is gone by resolution: the count is its last-known blood counters.
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}{R}"), Costs.SacrificeSelf)
        val player = target(Targets.Player)
        effect = Effects.Sacrifice(GameObjectFilter.Permanent, bloodCounters, player)
        description = "{B}{R}, Sacrifice this Equipment: Target player sacrifices a permanent of their choice " +
            "for each blood counter on this Equipment."
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "164"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fb6e10a-3df1-4c6f-bf4c-d4a2a0467c60.jpg?1783943382"
    }
}
