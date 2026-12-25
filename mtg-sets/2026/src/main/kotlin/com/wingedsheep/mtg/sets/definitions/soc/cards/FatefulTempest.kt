package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FatefulTempest = card("Fateful Tempest") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Council's dilemma — Starting with you, each player votes for past or present. You mill a card for " +
        "each past vote, then Fateful Tempest deals damage to each opponent equal to the total mana value " +
        "of cards milled this way. Exile the top card of your library for each present vote. Until the end " +
        "of your next turn, you may play the exiled cards."

    spell {
        effect = Effects.Pipeline {
            val (past, present) = vote("past", "present")
            val milled = mill(past.amount)
            run(Effects.DealDamage(DynamicAmounts.manaValueSumOf(milled), EffectTarget.PlayerRef(Player.EachOpponent)))
            impulse(present.amount, MayPlayExpiry.UntilEndOfNextTurn)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Jabari Weathers"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96ab4d23-14d7-429f-b62e-868c13997fb8.jpg?1783903858"
        ruling("2026-03-20", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2026-03-20", "If a milled card has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
        ruling("2026-03-20", "You pay all costs and follow all timing rules for cards played this way. For example, if one of the exiled cards is a land card, you may play it only during your main phase while the stack is empty and only if you have an available land play remaining.")
        ruling("2026-03-20", "Votes are cast in turn order, and each player will know the votes of players who voted beforehand.")
        ruling("2026-03-20", "Each player must vote for one of the available options. They can't abstain.")
        ruling("2026-03-20", "Abilities that trigger \"whenever players finish voting\" trigger once all players have voted or once all secret votes are revealed, but they won't go on the stack until the current spell or ability finishes resolving.")
    }
}
