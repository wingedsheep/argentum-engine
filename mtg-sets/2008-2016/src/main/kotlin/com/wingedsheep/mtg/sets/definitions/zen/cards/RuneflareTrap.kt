package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Runeflare Trap (Zendikar #146)
 * {4}{R}{R}
 * Instant — Trap
 *
 * If an opponent drew three or more cards this turn, you may pay {R} rather than pay this spell's
 * mana cost.
 * Runeflare Trap deals damage to target player equal to the number of cards in that player's hand.
 *
 * The trap condition is judged per opponent — the greatest cards-drawn count among them, never a sum
 * across opponents (two cards each from two opponents doesn't spring it).
 */
val RuneflareTrap = card("Runeflare Trap") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Trap"
    oracleText = "If an opponent drew three or more cards this turn, you may pay {R} rather than pay this spell's mana cost.\n" +
        "Runeflare Trap deals damage to target player equal to the number of cards in that player's hand."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{R}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.greatestAmongPlayers(
                DynamicAmounts.cardsDrawnThisTurn(Player.You),
                Player.EachOpponent
            ),
            ComparisonOperator.GTE,
            3
        )
    )

    spell {
        val player = target(Targets.Player)
        effect = Effects.DealDamage(
            DynamicAmounts.zone(player.asPlayer, Zone.HAND).count(),
            player,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "146"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2ceff22-0270-4c9d-9ae2-f40a7047335b.jpg?1783942140"
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
        ruling("2009-10-01", "The player you target with Runeflare Trap doesn't have to be the opponent that drew three or more cards this turn.")
    }
}
