package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val CulturalExchange = card("Cultural Exchange") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Choose any number of creatures target player controls. Choose the same number of creatures " +
        "another target player controls. Those players exchange control of those creatures. (This effect " +
        "lasts indefinitely.)"

    spell {
        val (first, second) = targets(TargetPlayer(count = 2))
        effect = Effects.Pipeline {
            val left = gather(CardSource.ControlledPermanents(first.asPlayer, GameObjectFilter.Creature))
            val right = gather(CardSource.ControlledPermanents(second.asPlayer, GameObjectFilter.Creature))
            val giving = chooseUpTo(
                right.count, left, useTargetingUI = true,
                prompt = "Choose creatures controlled by the first player to exchange"
            )
            val receiving = chooseExactly(
                giving.count, right, useTargetingUI = true,
                prompt = "Choose the same number of creatures controlled by the second player"
            )
            run(Effects.ExchangeControl(giving, receiving))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4f38d07-829c-4311-a61b-2785cf2266ef.jpg?1783945262"
    }
}
