package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Musician = card("Musician") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 3
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "{T}: Put a music counter on target creature. If it doesn't have \"At the beginning of your upkeep, " +
        "destroy this creature unless you pay {1} for each music counter on it,\" it gains that ability."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        val upkeep = grantedTriggeredAbility {
            trigger = Triggers.you.beginningOf(Step.UPKEEP)
            effect = Effects.MayPay(
                cost = Effects.PayDynamicMana(DynamicAmounts.countersOnSelf(CounterType.MUSIC)),
                then = Effects.Nothing,
                otherwise = Effects.Destroy(EffectTarget.Self)
            )
            description = "At the beginning of your upkeep, destroy this creature unless you pay {1} " +
                "for each music counter on it."
        }
        effect = Effects.AddCounters(CounterType.MUSIC, 1, creature) then
            Effects.GrantTriggeredAbility(upkeep, creature, Duration.Permanent, onlyIfAbsent = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Drew Tucker"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f8d2247-a10e-413a-b497-2add3918f991.jpg?1783947512"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
        ruling("2008-10-01", "This ability has no duration. An affected creature will retain the triggered ability until the game ends, it leaves the battlefield, or some other effect causes it to lose its abilities. It doesn’t matter if Musician is still on the battlefield or not.")
        ruling("2008-10-01", "Although a creature can gain the triggered ability only once, it can be targeted by multiple Musicians to increase its number of music counters.")
        ruling("2008-10-01", "If a music counter is put on a creature by some other means (Fate Transfer, for example), but that creature has never been affected by Musician’s ability, that creature won’t have the triggered ability and its controller won’t have to pay mana. The music counters will stay on that creature but won’t do anything.")
    }
}
