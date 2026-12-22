package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TeferisImp = card("Teferi's Imp") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Imp"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)\n" +
        "Whenever this creature phases out, discard a card.\n" +
        "Whenever this creature phases in, draw a card."

    keywords(Keyword.FLYING, Keyword.PHASING)

    triggeredAbility {
        trigger = Triggers.self.phasesOut()
        effect = Effects.Discard()
    }

    triggeredAbility {
        trigger = Triggers.self.phasesIn()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Una Fricker"
        flavorText = "Made you look."
        imageUri = "https://cards.scryfall.io/normal/front/0/4/048f2368-0e2f-4197-b977-353d38b38ccc.jpg?1783947101"
        ruling("2004-10-04", "There is no negative effect if you can’t discard when it phases out. You still get to draw a card when it phases in.")
    }
}
