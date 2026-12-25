package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val WallOfShards = card("Wall of Shards") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Snow Creature — Wall"
    power = 1
    toughness = 8
    oracleText = "Defender, flying\nCumulative upkeep—An opponent gains 1 life. (At the beginning of your upkeep, " +
        "put an age counter on this permanent, then sacrifice it unless you pay its upkeep cost for each age " +
        "counter on it.)"

    keywords(Keyword.DEFENDER, Keyword.FLYING)

    // One opponent who can gain life is enough: the same one may be chosen for every counter.
    // With no age counters (Solemnity) there's nothing to pay.
    cumulativeUpkeep(
        costText = "An opponent gains 1 life",
        canPay = Conditions.Any(
            Conditions.Not(Conditions.SourceHasCounter(CounterType.AGE)),
            Conditions.PlayerCanGainLife(Player.AnOpponent)
        ),
        cost = Effects.Repeat(DynamicAmounts.countersOnSelf(CounterType.AGE), Effects.Pipeline {
            val opponent = selectTarget(
                TargetOpponent(restriction = Conditions.PlayerCanGainLife(Player.Candidate)),
                nonTargeting = true,
                prompt = "Choose an opponent to gain 1 life"
            )
            run(Effects.GainLife(1, opponent.asTarget))
        })
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/884ee8d8-4c0d-4e44-8321-bccd18195693.jpg?1783943364"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
        ruling("2006-07-15", "When paying Wall of Shards’ cumulative upkeep, you may choose a different opponent for each age counter, or you can choose the same opponent multiple times.")
    }
}
