package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val UnboundedPotential = card("Unbounded Potential") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Put a +1/+1 counter on each of up to two target creatures.\n" +
        "• Proliferate. (Choose any number of permanents and/or players, then give each another counter of " +
        "each kind already there.)\n" +
        "Entwine {3}{W} (Choose both if you pay the entwine cost.)"

    entwine("{3}{W}")

    spell {
        entwineModal {
            mode("Put a +1/+1 counter on each of up to two target creatures") {
                target = TargetObject(filter = TargetFilter.Creature, count = 2, minCount = 0)
                effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.ContextTarget(0)))
            }
            mode("Proliferate") {
                effect = Effects.Proliferate()
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "Iain McCaig"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/9955a344-dcd8-404d-9757-f62ed158ba22.jpg?1783926882"
        ruling("2021-06-18", "You don't have to choose every permanent or player that has a counter, only the ones you want to add another counter to. Since “any number” includes zero, you don't have to choose any permanents at all, and you don't have to choose any players at all.")
        ruling("2021-06-18", "While proliferating, if you choose a permanent or player with multiple kinds of counters, the permanent or player gets another counter of each kind, not just one kind. This change from the original proliferate rules was introduced in a previous set.")
        ruling("2021-06-18", "Players can respond to a spell or ability whose effect includes proliferating. Once that spell or ability starts to resolve, however, and its controller chooses which permanents and players will get new counters, it's too late for anyone to respond.")
        ruling("2021-06-18", "If you cast this spell by paying its entwine cost, you will be able to proliferate the counters that you placed with the first mode.")
        ruling("2021-06-18", "If a permanent has +1/+1 counters and -1/-1 counters on it, they're removed in pairs as a state-based action so that the permanent has only one of those kinds of counters (or none of either kind of counters) on it.")
        ruling("2021-06-18", "To proliferate, you can choose any permanent that has a counter, including ones controlled by opponents, and you can choose any player who has a counter, including opponents. You can't choose cards in any zone other than the battlefield, even if they have counters on them.")
    }
}
