package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val TravelThroughCaradhras = card("Travel Through Caradhras") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Council's dilemma — Starting with you, each player votes for Redhorn Pass or Mines of Moria. For " +
        "each Redhorn Pass vote, search your library for a basic land card and put it onto the battlefield " +
        "tapped. If you search your library this way, shuffle. For each Mines of Moria vote, return a card " +
        "from your graveyard to your hand.\n" +
        "Exile Travel Through Caradhras."

    spell {
        selfExile()
        effect = Effects.Pipeline {
            val (pass, mines) = vote("Redhorn Pass", "Mines of Moria")
            ifThen(Conditions.CompareAmounts(pass.amount, ComparisonOperator.GT, 0)) {
                run(Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.BasicLand, count = pass.amount,
                    destination = SearchDestination.BATTLEFIELD, entersTapped = true
                ))
            }
            val graveyard = gather(Zone.GRAVEYARD)
            val cards = chooseExactly(mines.amount, from = graveyard, prompt = "Return cards to your hand")
            toHand(cards)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Constantin Marin"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/955058b2-9758-4797-8ffc-c5fbee619309.jpg?1783916025"
        ruling("2023-06-16", "Each player must vote for one of the available options. They can't abstain.")
        ruling("2023-06-16", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
        ruling("2023-06-16", "In the case of non-secret voting, votes are cast in turn order, and each player will know the votes of players who voted beforehand.")
        ruling("2023-06-16", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2023-06-16", "Abilities that trigger \"whenever players finish voting\" trigger once all players have voted or once all secret votes are revealed, but they won't go on the stack until the current spell or ability finishes resolving.")
    }
}
