package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Advice from the Fae
 * {2/U}{2/U}{2/U}
 * Sorcery
 *
 * ({2/U} can be paid with any two mana or with {U}. This card's mana value is 6.)
 * Look at the top five cards of your library. If you control more creatures than each other
 * player, put two of those cards into your hand. Otherwise, put one of them into your hand. Then
 * put the rest on the bottom of your library in any order.
 *
 * - "More creatures than each other player" compares your creature count against the greatest
 *   count among the *other players* (2008-05-01 ruling: any single player tying or beating you
 *   drops the keep to one) — `greatestControlledBySinglePlayer(…, EachOtherPlayer)`, read on resolution.
 * - The keep count is a `DynamicAmounts.conditional` (2 / 1) fed to `lookAtTopAndKeep`.
 */
private val youControlMoreCreaturesThanEachOtherPlayer = Conditions.CompareAmounts(
    DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(),
    ComparisonOperator.GT,
    DynamicAmounts.greatestControlledBySinglePlayer(GameObjectFilter.Creature, Player.EachOtherPlayer),
)

val AdviceFromTheFae = card("Advice from the Fae") {
    manaCost = "{2/U}{2/U}{2/U}"
    typeLine = "Sorcery"
    oracleText = "({2/U} can be paid with any two mana or with {U}. This card's mana value is 6.)\n" +
        "Look at the top five cards of your library. If you control more creatures than each other " +
        "player, put two of those cards into your hand. Otherwise, put one of them into your hand. " +
        "Then put the rest on the bottom of your library in any order."

    spell {
        effect = Patterns.Library.lookAtTopAndKeep(
            count = DynamicAmounts.fixed(5),
            keepCount = DynamicAmounts.conditional(
                condition = youControlMoreCreaturesThanEachOtherPlayer,
                ifTrue = 2,
                ifFalse = 1,
            ),
            keepDestination = CardDestination.ToZone(Zone.HAND),
            restDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
            restOrder = CardOrder.ControllerChooses,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d874f345-e623-4317-9aa7-66d14a011303.jpg?1783942764"
        ruling("2008-05-01", "A card with monocolored hybrid mana symbols in its mana cost has a mana value equal to the highest possible cost it could be cast for. Its mana value never changes. Thus, Advice from the Fae has a mana value of 6, even if you spend {U}{U}{U} to cast it.")
        ruling("2008-05-01", "If a cost includes more than one monocolored hybrid mana symbol, you can choose a different way to pay for each symbol. For example, you can pay for Advice from the Fae by spending {U}{U}{U}, {2}{U}{U}, {4}{U}, or {6}.")
        ruling("2008-05-01", "In a multiplayer game, compare the number of creatures you control with the number of creatures each other player controls. If any single player controls at least as many creatures as you, you get to put only one card into your hand.")
    }
}
