package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SailIntoTheWest = card("Sail into the West") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Instant"
    oracleText = "Will of the council — Starting with you, each player votes for return or embark. If return gets " +
        "more votes, each player returns up to two cards from their graveyard to their hand, then you " +
        "exile Sail into the West. If embark gets more votes or the vote is tied, each player may discard " +
        "their hand and draw seven cards."

    spell {
        effect = Effects.Pipeline {
            val (returnVotes, embark) = vote("return", "embark")
            ifThen(Conditions.CompareAmounts(returnVotes.amount, ComparisonOperator.GT, embark.amount)) {
                forEachPlayer(Player.Each) {
                    val cards = gather(Zone.GRAVEYARD)
                    val chosen = chooseUpTo(2, from = cards, prompt = "Return up to two cards to your hand")
                    toHand(chosen)
                }
                run(Effects.MarkSpellExileWithCounters(EffectTarget.Self, count = 0))
            }
            ifThen(Conditions.CompareAmounts(returnVotes.amount, ComparisonOperator.LTE, embark.amount)) {
                run(Effects.ForEachPlayer(Player.Each, Effects.May(Patterns.Hand.discardHand() then Effects.DrawCards(7))))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Leonardo Borazio"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b293d4cb-0920-46ef-bf4e-fc6a796df290.jpg?1783916015"
        ruling("2023-06-16", "If return gets more votes, first the active player chooses which cards they'll return from their graveyard to their hand, then each other player in turn order does the same, knowing choices made before their choice. Then all those cards are returned from graveyards to hands simultaneously.")
        ruling("2023-06-16", "If embark gets more votes or the vote is tied, players decide and announce in turn order, starting with the active player, whether or not they want to discard their hand. Then, all players who chose to do so discard their hands and draw seven cards. Players later in the turn order will know if players before them are discarding, but they don't get to see what those players will discard to help them decide whether to discard themselves.")
        ruling("2023-06-16", "Each player must vote for one of the available options. They can't abstain.")
        ruling("2023-06-16", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
        ruling("2023-06-16", "Abilities that trigger \"whenever players finish voting\" trigger once all players have voted or once all secret votes are revealed, but they won't go on the stack until the current spell or ability finishes resolving.")
        ruling("2023-06-16", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2023-06-16", "In the case of non-secret voting, votes are cast in turn order, and each player will know the votes of players who voted beforehand.")
    }
}
