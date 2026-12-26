package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Cephalid Sage — Torment #29
 * {3}{U} · Creature — Octopus · 2/3
 *
 * Threshold — As long as there are seven or more cards in your graveyard, this creature has "When this
 * creature enters, draw three cards, then discard two cards."
 *
 * Threshold is judged right after this creature enters (CR 603.6a, 603.10) and not again on resolution:
 * it is not an intervening "if" (CR 603.4).
 */
val CephalidSage = card("Cephalid Sage") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Octopus"
    power = 2
    toughness = 3
    oracleText = "Threshold — As long as there are seven or more cards in your graveyard, this creature " +
        "has \"When this creature enters, draw three cards, then discard two cards.\""

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantTriggeredAbility(
                ability = grantedTriggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Effects.DrawCards(3) then Patterns.Hand.discardCards(2)
                    description = "When this creature enters, draw three cards, then discard two cards."
                },
                filter = GroupFilter.source(),
            ),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "29"
        artist = "Keith Garletts"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/434e2ece-7b00-4ad1-9c35-cca16fbb002b.jpg?1783945164"
        ruling(
            "2016-06-08",
            "You draw three cards and discard two cards all while Cephalid Sage’s ability is resolving. " +
                "Nothing can happen between the two, and no player may choose to take actions."
        )
        ruling(
            "2016-06-08",
            "If you don’t have enough cards in your graveyard at the moment Cephalid Sage enters the " +
                "battlefield, its threshold ability won’t trigger. If the number of cards in your graveyard " +
                "changes and Cephalid Sage loses the ability once it has triggered, the ability will still " +
                "resolve."
        )
    }
}
