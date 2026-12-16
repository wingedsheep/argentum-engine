package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Unblinking Bleb
 * {3}{U}
 * Creature — Illusion
 * 1/3
 * Morph {2}{U}
 * Whenever this creature or another permanent is turned face up, you may scry 2.
 *
 * "This creature or another permanent" is every permanent, so the trigger is the unfiltered
 * "a permanent is turned face up" (Aphetto Runecaster) — any controller's, and this creature
 * itself, since detection reads the post-flip state where it already has the ability.
 */
val UnblinkingBleb = card("Unblinking Bleb") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 1
    toughness = 3
    oracleText = "Morph {2}{U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)\n" +
        "Whenever this creature or another permanent is turned face up, you may scry 2. (Look at the top two cards of your library, then put any number of them on the bottom and the rest on top in any order.)"

    morph = "{2}{U}"

    triggeredAbility {
        trigger = Triggers.a().turnedFaceUp()
        effect = Effects.May(Effects.Scry(2))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Shishizaru"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06111178-685d-4bda-8325-1db142d5801c.jpg?1783943119"
    }
}
