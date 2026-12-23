package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Tornado = card("Tornado") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {G} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "{2}{G}, Pay 3 life for each velocity counter on this enchantment: Destroy target permanent and " +
        "put a velocity counter on this enchantment. Activate only once each turn."

    cumulativeUpkeep(ManaCost.parse("{G}"))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}"), Costs.PayLife(DynamicAmounts.countersOnSelf(CounterType.VELOCITY) * 3))
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.Destroy(permanent) then Effects.AddCounters(CounterType.VELOCITY, 1, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
        description = "{2}{G}, Pay 3 life for each velocity counter on this enchantment: Destroy target permanent " +
            "and put a velocity counter on this enchantment. Activate only once each turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Susan Van Camp"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2fd58e4-eb9a-4a12-8914-0a9a8300626c.jpg?1783947168"
    }
}
