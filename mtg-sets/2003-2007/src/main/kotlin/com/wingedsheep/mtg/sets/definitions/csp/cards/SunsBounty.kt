package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.recover
import com.wingedsheep.sdk.model.Rarity

/**
 * Sun's Bounty
 * {1}{W}
 * Instant
 *
 * You gain 4 life.
 * Recover {1}{W}
 */
val SunsBounty = card("Sun's Bounty") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "You gain 4 life.\n" +
        "Recover {1}{W} (When a creature is put into your graveyard from the battlefield, you may pay " +
        "{1}{W}. If you do, return this card from your graveyard to your hand. Otherwise, exile this card.)"

    spell {
        effect = Effects.GainLife(4)
    }

    recover(ManaCost.parse("{1}{W}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "18"
        artist = "Michael Sutfin"
        flavorText = "\"Heidar has forced the sun into hiding, but it has not forgotten us.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bde59b0e-c75e-455b-b375-e0dac430a6d1.jpg?1783943367"
    }
}
