package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

/**
 * Mitotic Manipulation
 * {1}{U}{U}
 * Sorcery
 *
 * Look at the top seven cards of your library. You may put one of those cards onto the battlefield
 * if it has the same name as a permanent. Put the rest on the bottom of your library in any order.
 *
 * "A permanent" is any permanent on the battlefield, whoever controls it — the any-controller form
 * of the name-sharing predicate (`sharingNameWithPermanent`). Only matching cards are selectable,
 * and "you may … one" is [SelectionMode.ChooseUpTo] 1.
 */
val MitoticManipulation = card("Mitotic Manipulation") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Look at the top seven cards of your library. You may put one of those cards onto the battlefield if it has the same name as a permanent. Put the rest on the bottom of your library in any order."

    spell {
        effect = Patterns.Library.lookAtTopAndTakeMatching(
            count = DynamicAmounts.fixed(7),
            filter = GameObjectFilter.Any.sharingNameWithPermanent(),
            prompt = "You may put a card with the same name as a permanent onto the battlefield",
            selection = SelectionMode.ChooseUpTo(DynamicAmounts.fixed(1)),
            keepDestination = CardDestination.ToZone(Zone.BATTLEFIELD),
            restDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
            restOrder = CardOrder.ControllerChooses
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Dan Murayama Scott"
        flavorText = "\"They can't even comprehend nature. How could they improve it?\"\n—Venser"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2abd4521-62c8-4b2f-a406-a8ddfa8f475a.jpg?1783941388"
    }
}
