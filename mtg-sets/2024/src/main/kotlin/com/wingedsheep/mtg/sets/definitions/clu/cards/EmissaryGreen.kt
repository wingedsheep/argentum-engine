package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EmissaryGreen = card("Emissary Green") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Advisor"
    power = 3
    toughness = 3
    oracleText = "Whenever Emissary Green attacks, starting with you, each player votes for profit or security. You create a number of Treasure tokens equal to twice the number of profit votes. Put a number of +1/+1 counters on each creature you control equal to the number of security votes."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val (profit, security) = vote("profit", "security")
            run(Effects.CreateTreasure(profit.amount * 2))
            run(Effects.ForEachInGroup(
                GroupFilter.AllCreaturesYouControl,
                Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, security.amount, EffectTarget.IterationEntity)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Heonhwa"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/323e9430-b87c-4b02-9ade-c4c65343147b.jpg?1783912584"
        ruling("2024-02-02", "Abilities that trigger \"whenever players finish voting\" trigger once all players have voted or once all secret votes are revealed, but they won't go on the stack until the current spell or ability finishes resolving.")
        ruling("2024-02-02", "In the case of non-secret voting, votes are cast in turn order, and each player will know the votes of players who voted beforehand.")
        ruling("2024-02-02", "Each player must vote for one of the available options. They can't abstain.")
        ruling("2024-02-02", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
    }
}
