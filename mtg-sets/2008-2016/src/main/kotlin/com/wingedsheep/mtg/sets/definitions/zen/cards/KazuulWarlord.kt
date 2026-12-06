package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kazuul Warlord
 * {4}{R}
 * Creature — Minotaur Warrior Ally
 * 3/3
 *
 * Whenever this creature or another Ally you control enters, you may put a +1/+1 counter on each Ally creature you control.
 *
 * Rally (ability word): an ANY-bound enters trigger over Allies you control, so this creature's own
 * arrival fires it too. The counters go on Ally *creatures* only, counted on resolution.
 */
val KazuulWarlord = card("Kazuul Warlord") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Warrior Ally"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature or another Ally you control enters, you may put a +1/+1 counter on each Ally creature you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withSubtype("Ally").youControl()),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "134"
        artist = "Kev Walker"
        flavorText = "On expeditions, minotaurs are worth their weight in gold. Fortunately for their paymasters, most minotaurs don't know how much they weigh."
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da42df13-eded-48e2-ad1a-ff74d718ce3c.jpg?1783942144"
    }
}
