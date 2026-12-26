package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArcboundFiend = card("Arcbound Fiend") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Horror"
    power = 0
    toughness = 0
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "At the beginning of your upkeep, you may move a +1/+1 counter from target creature onto this " +
        "creature.\n" +
        "Modular 3 (This creature enters with three +1/+1 counters on it. When it dies, you may put its " +
        "+1/+1 counters on target artifact creature.)"

    keywords(Keyword.FEAR)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val donor = target(TargetFilter.Creature)
        optional = true
        effect = Effects.MoveCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            amount = DynamicAmounts.fixed(1),
            source = donor,
            destination = EffectTarget.Self
        )
    }

    modular(3)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "96"
        artist = "Ittoku"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/408f42ae-fb83-4c8a-8638-38c719dec197.jpg?1783944429"
        ruling("2006-09-25", "If this creature gets enough -1/-1 counters put on it to cause its toughness to be 0 or less (or the damage marked on it to be lethal), modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
        ruling("2004-12-01", "The creature that’s targeted by Arcbound Fiend’s middle ability doesn’t have to have any +1/+1 counters on it. If it doesn’t have a counter on it when the ability resolves, nothing happens.")
    }
}
