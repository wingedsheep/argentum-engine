package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CombatDeed
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ShapeOfTheWiitigo = card("Shape of the Wiitigo") {
    manaCost = "{3}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, put six +1/+1 counters on enchanted creature.\n" +
        "At the beginning of your upkeep, put a +1/+1 counter on enchanted creature if it attacked or " +
        "blocked since your last upkeep. Otherwise, remove a +1/+1 counter from it."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 6, EffectTarget.EnchantedCreature)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.If(
            condition = Conditions.EnchantedPermanentMatches(
                GameObjectFilter.Any.didSinceYourLastUpkeep(CombatDeed.ATTACKED, CombatDeed.BLOCKED)
            ),
            then = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.EnchantedCreature),
            otherwise = Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.EnchantedCreature)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "120"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/5436d55d-d2d0-4f22-b399-93f1d48e080f.jpg?1783943326"
        ruling("2006-07-15", "If Shape of the Wiitigo leaves the battlefield but the creature doesn't, the +1/+1 counters stay on the creature.")
    }
}
