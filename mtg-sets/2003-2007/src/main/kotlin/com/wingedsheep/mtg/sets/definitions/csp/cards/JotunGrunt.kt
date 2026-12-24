package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.div
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val JotunGrunt = card("Jötun Grunt") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Giant Soldier"
    power = 4
    toughness = 4
    oracleText = "Cumulative upkeep—Put two cards from a single graveyard on the bottom of their owner's library. " +
        "(At the beginning of your upkeep, put an age counter on this permanent, then sacrifice it unless " +
        "you pay its upkeep cost for each age counter on it.)"

    val age = DynamicAmounts.countersOnSelf(CounterType.AGE)
    // Each graveyard contributes pairs independently. An odd last card cannot pay half a pair.
    val unpaired = DynamicAmounts.countPlayersWith(Player.Each, Conditions.AmountIsOdd(DynamicAmounts.count(Player.You, Zone.GRAVEYARD)))
    val pairs = (DynamicAmounts.count(Player.Each, Zone.GRAVEYARD) - unpaired) / 2
    cumulativeUpkeep(
        costText = "Put two cards from a single graveyard on the bottom of their owner's library",
        canPay = Conditions.CompareAmounts(pairs, ComparisonOperator.GTE, age),
        cost = Effects.Repeat(age, Effects.Pipeline {
            val owner = selectTarget(
                TargetPlayer(restriction = Conditions.CompareAmounts(DynamicAmounts.count(Player.Candidate, Zone.GRAVEYARD), ComparisonOperator.GTE, 2)),
                nonTargeting = true,
                prompt = "Choose a graveyard with at least two cards"
            )
            val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, owner.asPlayers))
            val pair = chooseExactly(2, from = graveyard)
            toLibraryBottom(pair, player = owner.asPlayers)
        })
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/5526c510-bd33-4fac-8941-f19bd0997557.jpg?1783943370"
        ruling("2006-07-15", "When paying Jötun Grunt’s cumulative upkeep, you may choose a different graveyard for each age counter. For example, if it has three age counters on it, you may put four cards from your graveyard on the bottom of your library and two cards from your opponent’s graveyard on the bottom of their library. However, you can’t put five cards from your graveyard on the bottom of your library and one card from your opponent’s graveyard on the bottom of their library.")
    }
}
