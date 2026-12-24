package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TrapTheTrespassers = card("Trap the Trespassers") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Secret council — Each player secretly votes for a creature you don't control, then those votes " +
        "are revealed. For each creature with one or more votes, put that many stun counters on it, then " +
        "tap it. (If a permanent with a stun counter would become untapped, remove one from it instead.)"

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature.youDontControl())
            val ballots = secretVote(creatures)
            run(Effects.AddCountersToCollection(ballots, CounterType.STUN))
            run(Effects.TapCollection(ballots))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Tatiana Kirgetova"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a077a046-300b-41d2-b891-c57ebe983ba2.jpg?1783916030"
        ruling("2023-06-16", "Players may vote for creatures that are already tapped.")
        ruling("2023-06-16", "Before secret votes are revealed, players may announce how they intend to vote, but they can't reveal what they actually wrote down until all votes are simultaneously revealed. Players can lie about how they intend to vote before the votes are revealed.")
        ruling("2023-06-16", "To secretly vote, each player writes down their chosen option without showing it to anyone else. Each player then keeps their vote secret until all players simultaneously reveal their votes.")
        ruling("2023-06-16", "Abilities that trigger \"whenever players finish voting\" trigger once all players have voted or once all secret votes are revealed, but they won't go on the stack until the current spell or ability finishes resolving.")
        ruling("2023-06-16", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2023-06-16", "Each player must vote for one of the available options. They can't abstain.")
        ruling("2023-06-16", "None of the creatures are targeted. Players may vote for a creature with hexproof, protection from blue, or similar.")
        ruling("2023-06-16", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
    }
}
