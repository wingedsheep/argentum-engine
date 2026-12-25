package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VampiricDragon = card("Vampiric Dragon") {
    manaCost = "{6}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Vampire Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever a creature dealt damage by this creature this turn dies, put a +1/+1 counter on this " +
        "creature.\n" +
        "{1}{R}: This creature deals 1 damage to target creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.damagedCreatureDies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "296"
        artist = "Gary Ruddell"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f21d595-c248-4aae-9fd7-4e5787ab8781.jpg?1783945205"
    }
}
