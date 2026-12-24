package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Cannibalize = card("Cannibalize") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose two target creatures controlled by the same player. Exile one of those creatures and put " +
        "two +1/+1 counters on the other."

    spell {
        targets(TargetFilter.Creature, count = 2, sameController = true)
        effect = Effects.Pipeline {
            val pair = gather(CardSource.ChosenTargets)
            val (exiled, kept) = chooseExactlySplit(1, pair, prompt = "Choose a creature to exile")
            exile(exiled)
            run(Effects.AddCountersToCollection(kept, CounterType.PLUS_ONE_PLUS_ONE, 2))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Robert Bliss"
        flavorText = "\"Mine.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0896ae6-fe96-44e8-ba62-a6d3fc1aae4f.jpg?1783946564"
        ruling("2008-05-01", "You choose the two target creatures during announcement. You choose which gets the counters and which is to get exiled on resolution.")
    }
}
