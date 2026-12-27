package com.wingedsheep.mtg.sets.definitions.unk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val HidetsugusPoisonRite = card("Hidetsugu's Poison Rite") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player with exactly seven poison counters loses the game."

    spell {
        val player = target(TargetPlayer(restriction = Conditions.CompareAmounts(
            DynamicAmounts.playerCounterCount(CounterType.POISON, Player.Candidate), ComparisonOperator.EQ, 7
        )))
        effect = Effects.LoseGame(player)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20230218"
        artist = ""
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03ece5ca-bf16-4738-a9cf-89c43f8d4262.jpg?1783917764"
    }
}
