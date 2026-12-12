package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Aeon Chronicler
 * {3}{U}{U}
 * Creature — Avatar
 * * / *
 * Aeon Chronicler's power and toughness are each equal to the number of cards in your hand.
 * Suspend X—{X}{3}{U}. X can't be 0.
 * Whenever a time counter is removed from this card while it's exiled, draw a card.
 */
val AeonChronicler = card("Aeon Chronicler") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Avatar"
    oracleText = "Aeon Chronicler's power and toughness are each equal to the number of cards in your hand.\n" +
        "Suspend X—{X}{3}{U}. X can't be 0.\n" +
        "Whenever a time counter is removed from this card while it's exiled, draw a card."

    dynamicStats(DynamicAmounts.cardsInYourHand())
    keywordAbility(KeywordAbility.suspendX("{X}{3}{U}"))

    triggeredAbility {
        trigger = Triggers.self.losesCounters(CounterType.TIME, perCounter = true)
        triggerZone = Zone.EXILE
        effect = Effects.DrawCards(1)
        description = "Whenever a time counter is removed from this card while it's exiled, draw a card."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Dan Dos Santos"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fbc2dd2-976b-4239-bef9-ea0f06be79ba.jpg?1783943163"
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to Aeon Chronicler may become lethal if cards leave your hand during that turn.")
        ruling("2021-03-19", "The ability that defines Aeon Chronicler's power and toughness applies in all zones, not just the battlefield.")
        ruling("2024-02-02", "If this is suspended, then when the last time counter is removed from it, both its triggered ability and the \"you may cast this spell\" part of the suspend ability will trigger. They can be put on the stack in either order.")
    }
}
