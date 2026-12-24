package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val Wurmquake = card("Wurmquake") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Corrupted — Create an X/X green Phyrexian Wurm creature token with trample and toxic 1, where X " +
        "is the amount of mana spent to cast this spell. Then for each opponent with three or more poison " +
        "counters, you create another one of those tokens.\n" +
        "Flashback {8}{G}{G} (You may cast this card from your graveyard for its flashback cost. Then " +
        "exile it.)"

    spell {
        fun wurms(count: DynamicAmount) = Effects.CreateToken(
            power = 0, toughness = 0, count = count,
            creatureTypes = setOf("Phyrexian", "Wurm"),
            colors = setOf(Color.GREEN),
            keywords = setOf(Keyword.TRAMPLE),
            numericKeywords = listOf(KeywordAbility.toxic(1)),
            dynamicPower = DynamicAmounts.totalManaSpent(),
            dynamicToughness = DynamicAmounts.totalManaSpent(),
            imageUri = "https://cards.scryfall.io/normal/front/5/9/594c55d3-d435-4dec-bc92-011442a43684.jpg?1783918174"
        )
        effect = wurms(DynamicAmounts.fixed(1)) then
            wurms(DynamicAmounts.countPlayersWith(Player.EachOpponent, Conditions.PoisonCountersAtLeast(3)))
    }

    keywordAbility(KeywordAbility.flashback("{8}{G}{G}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Xavier Ribeiro"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94f0a15e-9437-4aa9-86c5-482008124617.jpg?1783918157"
        ruling("2023-02-04", "You can't choose to spend more mana to cast Wurmquake than you're asked to just to make a bigger Wurm. In most cases, it's a 6/6 Phyrexian Wurm the first time, and a 10/10 Phyrexian Wurm when you cast Wurmquake with flashback. However, if there are any additional costs to cast it, the mana spent to pay those costs counts.")
        ruling("2023-02-04", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2023-02-04", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
        ruling("2023-02-04", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2023-02-04", "The first token that Wurmquake creates as it resolves is created and enters the battlefield before the rest of them, then you create a number of tokens equal to the number of opponents with three of more poison counters and they enter the battlefield at the same time.")
        ruling("2023-02-04", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2023-02-04", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2023-02-04", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
    }
}
