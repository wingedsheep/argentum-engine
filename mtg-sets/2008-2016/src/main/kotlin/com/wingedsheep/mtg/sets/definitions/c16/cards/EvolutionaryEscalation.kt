package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EvolutionaryEscalation = card("Evolutionary Escalation") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, put three +1/+1 counters on target creature you control and " +
        "three +1/+1 counters on target creature an opponent controls."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val yours = target(TargetFilter.CreatureYouControl)
        val theirs = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, yours) then
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, theirs)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Kev Walker"
        flavorText = "Survival is a constant competition from which both sides can benefit."
        imageUri = "https://cards.scryfall.io/normal/front/3/9/399d4b05-d671-4462-9d5d-4cfe3457727e.jpg?1783937087"
        ruling("2016-11-08", "You choose two targets for Evolutionary Escalation’s ability as it’s put onto the stack. No player may cast spells or activate abilities during your turn before this happens.")
        ruling("2016-11-08", "If one target becomes illegal before Evolutionary Escalation’s ability resolves, you’ll put three +1/+1 counters on the target that’s still legal.")
        ruling("2016-11-08", "If there aren’t two legal targets for Evolutionary Escalation’s ability as it’s put onto the stack, it’s taken off the stack and no creature gets +1/+1 counters.")
    }
}
