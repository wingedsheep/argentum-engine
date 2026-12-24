package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EzuriClawOfProgress = card("Ezuri, Claw of Progress") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Phyrexian Elf Warrior"
    power = 3
    toughness = 3
    oracleText = "Whenever a creature you control with power 2 or less enters, you get an experience counter.\n" +
        "At the beginning of combat on your turn, put X +1/+1 counters on another target creature you " +
        "control, where X is the number of experience counters you have."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().powerAtMost(2)).enters()
        effect = Effects.AddCounters(CounterType.EXPERIENCE, 1, EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.OtherCreatureYouControl)
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE), t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "44"
        artist = "James Ryman"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef1b62ff-dbb3-4500-9d64-a3047ce193ec.jpg?1783938107"
        ruling("2015-11-04", "All experience counters are identical, no matter how you got them. For example, the last ability will count experience counters that you got from the first ability, from another ability, from proliferating, and so on.")
        ruling("2015-11-04", "Each game pack includes a card labeled \"Experience\" with the suggestion \"Place your experience counters here.\" This card isn't required for play. It's simply a convenient spot to put your experience counters, which can be represented with dice, glass beads, or other small items.")
        ruling("2015-11-04", "Experience counters are the second kind of counters a player can have, joining poison.")
    }
}
