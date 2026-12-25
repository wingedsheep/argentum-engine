package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ShelteringAncient = card("Sheltering Ancient") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    power = 5
    toughness = 5
    oracleText = "Trample\nCumulative upkeep—Put a +1/+1 counter on a creature an opponent controls. (At the " +
        "beginning of your upkeep, put an age counter on this permanent, then sacrifice it unless you pay its " +
        "upkeep cost for each age counter on it.)"

    keywords(Keyword.TRAMPLE)

    val recipient = GameObjectFilter.Creature.opponentControls().canReceiveCounter(CounterType.PLUS_ONE_PLUS_ONE)
    // One such creature is enough: it may be chosen for every counter. With no age counters
    // (Solemnity) there's nothing to pay.
    cumulativeUpkeep(
        costText = "Put a +1/+1 counter on a creature an opponent controls",
        canPay = Conditions.Any(
            Conditions.Not(Conditions.SourceHasCounter(CounterType.AGE)),
            Conditions.OpponentControls(recipient)
        ),
        cost = Effects.Repeat(DynamicAmounts.countersOnSelf(CounterType.AGE), Effects.Pipeline {
            val chosen = chooseExactly(
                1,
                from = gather(recipient),
                prompt = "Choose a creature an opponent controls to put a +1/+1 counter on",
                useTargetingUI = true
            )
            run(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, chosen.asTarget, asCost = true))
        })
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d16535ae-6e03-4992-9459-d31626a3222e.jpg?1783943326"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
        ruling("2006-07-15", "If no opponent controls a creature, you can’t pay the upkeep and must sacrifice Sheltering Ancient.")
        ruling("2006-07-15", "You may choose a different creature to put each counter on, but you can also choose the same creature multiple times. The creatures don’t have to be controlled by the same opponent.")
        ruling("2006-07-15", "Creatures that can’t be the target of abilities can have +1/+1 counters put on them by Sheltering Ancient’s cumulative upkeep ability because it doesn’t target them. The same is true for creatures with protection from green or protection from any other quality Sheltering Ancient has.")
    }
}
