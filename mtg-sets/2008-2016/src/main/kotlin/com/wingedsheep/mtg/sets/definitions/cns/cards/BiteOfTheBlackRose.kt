package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BiteOfTheBlackRose = card("Bite of the Black Rose") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Will of the council — Starting with you, each player votes for sickness or psychosis. If sickness gets more votes, creatures your opponents control get -2/-2 until end of turn. If psychosis gets more votes or the vote is tied, each opponent discards two cards."

    spell {
        effect = Effects.Pipeline {
            val (sickness, psychosis) = vote("sickness", "psychosis")
            run(Effects.If(
                Conditions.CompareAmounts(sickness.amount, ComparisonOperator.GT, psychosis.amount),
                Patterns.Group.modifyStatsForAll(-2, -2, GroupFilter.AllCreaturesOpponentsControl),
                Effects.EachOpponentDiscards(2)
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/254d1363-1204-41d2-9799-34484a3eb211.jpg?1783939376"
        ruling("2014-05-29", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2014-05-29", "You must vote for one of the available options. You can't abstain.")
        ruling("2014-05-29", "The effect will be the same for all your opponents, no matter how they voted.")
        ruling("2014-05-29", "Because the votes are cast in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2014-05-29", "Players can't do anything after they finish voting but before the spell or ability that included the vote finishes resolving.")
        ruling("2014-05-29", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
    }
}
