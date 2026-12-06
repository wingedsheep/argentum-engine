package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Summoning Trap (Zendikar #184)
 * {4}{G}{G}
 * Instant — Trap
 *
 * If a creature spell you cast this turn was countered by a spell or ability an opponent
 * controlled, you may pay {0} rather than pay this spell's mana cost.
 * Look at the top seven cards of your library. You may put a creature card from among them onto
 * the battlefield. Put the rest on the bottom of your library in any order.
 */
val SummoningTrap = card("Summoning Trap") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant — Trap"
    oracleText = "If a creature spell you cast this turn was countered by a spell or ability an opponent controlled, you may pay {0} rather than pay this spell's mana cost.\n" +
        "Look at the top seven cards of your library. You may put a creature card from among them onto the battlefield. Put the rest on the bottom of your library in any order."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        condition = Conditions.SpellCounteredThisTurn(
            GameObjectFilter.Creature,
            player = Player.You,
            counteredBy = Player.EachOpponent
        )
    )

    spell {
        effect = Patterns.Library.lookAtTopAndTakeMatching(
            count = DynamicAmounts.fixed(7),
            filter = GameObjectFilter.Creature,
            prompt = "You may put a creature card onto the battlefield.",
            keepDestination = CardDestination.ToZone(Zone.BATTLEFIELD),
            restOrder = CardOrder.ControllerChooses
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "184"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72ce4a96-9cb2-4032-9291-7fa0849aeab9.jpg?1783942131"
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
        ruling("2009-10-01", "If there are seven or fewer cards in your library, you'll look at all of them.")
    }
}
