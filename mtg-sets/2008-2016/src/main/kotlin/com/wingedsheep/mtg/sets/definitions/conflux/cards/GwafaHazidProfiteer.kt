package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gwafa Hazid, Profiteer
 * {1}{W}{U}
 * Legendary Creature — Human Rogue
 * 2/2
 * {W}{U}, {T}: Put a bribery counter on target creature you don't control. Its controller draws a card.
 * Creatures with bribery counters on them can't attack or block.
 *
 * The bribe is [Effects.AddCounters] then [Effects.DrawCards] for [EffectTarget.TargetController]
 * (Introduction to Annihilation's "its controller draws a card"). The lockdown is a pair of
 * [CantAttack] / [CantBlock] statics over every creature `withCounter(BRIBERY)` — any player's,
 * including your own if one is later stolen back — and it ends when Gwafa leaves, while the
 * counters stay behind.
 */
val GwafaHazidProfiteer = card("Gwafa Hazid, Profiteer") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Rogue"
    power = 2
    toughness = 2
    oracleText = "{W}{U}, {T}: Put a bribery counter on target creature you don't control. Its controller draws a card.\n" +
        "Creatures with bribery counters on them can't attack or block."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}{U}"), Costs.Tap)
        val t = target(TargetFilter.Creature.youDontControl())
        effect = Effects.AddCounters(CounterType.BRIBERY, 1, t) then
            Effects.DrawCards(1, EffectTarget.TargetController)
    }

    staticAbility {
        ability = CantAttack(filter = GroupFilter(GameObjectFilter.Creature.withCounter(CounterType.BRIBERY)))
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter(GameObjectFilter.Creature.withCounter(CounterType.BRIBERY)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Todd Lockwood"
        flavorText = "\"Everyone has a price.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c4d72b0-34be-497b-8bef-4bd045830917.jpg?1783942468"
    }
}
