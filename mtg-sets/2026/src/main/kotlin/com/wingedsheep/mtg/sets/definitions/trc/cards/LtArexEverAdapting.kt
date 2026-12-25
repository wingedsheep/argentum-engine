package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LtArexEverAdapting = card("Lt. Arex, Ever-Adapting") {
    manaCost = "{5}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Edosian Officer"
    oracleText = "Trample\n" +
        "Strange new worlds — Lt. Arex's power and toughness are each equal to the number of differently " +
        "named lands you control.\n" +
        "When Lt. Arex enters, draw three cards. You may put up to three land cards from your hand onto " +
        "the battlefield tapped."

    keywords(Keyword.TRAMPLE)

    dynamicStats(DynamicAmounts.differentlyNamedLandsYouControl())

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(3) then Patterns.Hand.putFromHand(filter = GameObjectFilter.Land, count = 3, entersTapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Uzuri"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16787d1c-3a1c-4c72-a986-9cea0371fd75.jpg?1793281261"
        ruling("2026-10-07", "The ability that defines Lt. Arex's power and toughness functions in all zones, not just the battlefield.")
        ruling("2026-10-07", "To determine the number of differently named lands you control, count each land you control once, but only if its English name isn't exactly the same as another land you've already counted this way.")
    }
}
