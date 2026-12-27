package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SadisticObsession = card("Sadistic Obsession") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"{B}, {T}: Put a -1/-1 counter on target creature.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap)
                val creature = target(TargetFilter.Creature)
                effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, creature)
            },
            filter = GroupFilter.attachedCreature()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "Matt Stewart"
        flavorText = "Not everyone should take joy in their work."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64080d0d-163b-450d-8919-79a0465f3645.jpg?1783933123"
    }
}
