package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MasterSGuidance = card("Master's Guidance") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever you attack with two or more legendary creatures, put a +1/+1 counter on each of up to two " +
        "target attacking creatures.\n" +
        "At the beginning of your end step, if you control a creature with power 4 or greater, draw a card."

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.legendary(), minAttackers = 2)
        targets(TargetFilter.AttackingCreature, count = 2, optional = true)
        effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.ContextTarget(0)))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouControl(GameObjectFilter.Creature.powerAtLeast(4))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "Yueko"
        flavorText = "\"You are clearly outnumbered,\" barked the soldier. \"You are clearly outmatched,\" Iroh replied."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98319aec-f95b-4343-beb9-7804551369f3.jpg?1783904811"
        ruling("2025-10-02", "Master's Guidance's first ability can put a +1/+1 counter on each of any two attacking creatures, not just on the legendary attacking creatures that caused it to trigger.")
        ruling("2025-10-02", "Creatures that enter the battlefield attacking will not trigger Master's Guidance's first triggered ability. You have to declare two or more legendary creatures as attackers during your declare attackers step to trigger the ability.")
    }
}
