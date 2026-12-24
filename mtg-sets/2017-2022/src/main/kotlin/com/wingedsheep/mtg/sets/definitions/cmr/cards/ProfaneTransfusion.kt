package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val ProfaneTransfusion = card("Profane Transfusion") {
    manaCost = "{6}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Two target players exchange life totals. You create an X/X colorless Horror artifact creature " +
        "token, where X is the difference between those players' life totals."

    spell {
        val (first, second) = targets(TargetPlayer(count = 2))
        val a = DynamicAmounts.lifeTotal(Player.ContextPlayer(0))
        val b = DynamicAmounts.lifeTotal(Player.ContextPlayer(1))
        val difference = DynamicAmounts.max(a, b) - DynamicAmounts.min(a, b)
        effect = Effects.ExchangeLifeTotals(second, player = first) then
            Effects.CreateToken(
                power = 0, toughness = 0,
                creatureTypes = setOf("Horror"),
                artifactToken = true,
                dynamicPower = difference, dynamicToughness = difference,
                imageUri = "https://cards.scryfall.io/normal/front/7/d/7db68985-a1d5-4bd5-bfc6-c7208689d7df.jpg?1783928586",
            )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "145"
        artist = "Vincent Proce"
        flavorText = "\"Those that fall short of perfection can still contribute to the Great Work.\"\n—Keskit, the Flesh Sculptor"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c04d8edb-7350-4ab5-b721-390784c66329.jpg?1783928829"
        ruling("2020-11-10", "When life totals are exchanged, each player gains or loses the amount of life necessary to equal the other player's life total. For example, if one player has 10 life and the other has 17 life, the first player gains 7 life and the other one loses 7 life. Replacement effects may modify these gains and losses, and triggered abilities may trigger on them.")
        ruling("2020-11-10", "If a player can't gain life, that player can't exchange life totals with a player with a higher life total. Similarly, a player who can't lose life can't exchange life totals with a player with a lower life total.")
        ruling("2020-11-10", "Use the difference between the life totals after the exchange to determine the size of the Horror token. Because replacement effects can modify the life gain and life loss, this number may be different from what it was before the exchange.")
    }
}
