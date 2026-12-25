package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val PleaForPower = card("Plea for Power") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Will of the council — Starting with you, each player votes for time or knowledge. If time gets " +
        "more votes, take an extra turn after this one. If knowledge gets more votes or the vote is tied, " +
        "draw three cards."

    spell {
        effect = Effects.Pipeline {
            val (time, knowledge) = vote("time", "knowledge")
            run(Effects.If(
                Conditions.CompareAmounts(time.amount, ComparisonOperator.GT, knowledge.amount),
                Effects.TakeExtraTurn(), Effects.DrawCards(3)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "John Severin Brassell"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f7e9c34-2434-4aac-83d8-af57e4f54aee.jpg?1783939376"
        ruling("2014-05-29", "You must vote for one of the available options. You can't abstain.")
        ruling("2014-05-29", "Players can't do anything after they finish voting but before the spell or ability that included the vote finishes resolving.")
        ruling("2014-05-29", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2014-05-29", "Because the votes are cast in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2014-05-29", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
    }
}
