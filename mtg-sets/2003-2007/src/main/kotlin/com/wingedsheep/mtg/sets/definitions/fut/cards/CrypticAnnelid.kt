package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Cryptic Annelid
 * {3}{U}
 * Creature — Worm Beast
 * 1/4
 *
 * When this creature enters, scry 1, then scry 2, then scry 3. (To scry X, look at the top X cards of your library, then put any number of them on the bottom and the rest on top in any order.)
 *
 * Three separate scries in order, not one scry 6: each is its own look-and-arrange (and its own
 * "whenever you scry" event) finished before the next begins.
 */
val CrypticAnnelid = card("Cryptic Annelid") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Worm Beast"
    power = 1
    toughness = 4
    oracleText = "When this creature enters, scry 1, then scry 2, then scry 3. (To scry X, look at the top X cards of your library, then put any number of them on the bottom and the rest on top in any order.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Scry(1) then Effects.Scry(2) then Effects.Scry(3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a51026a-ae3c-4fa1-ac1e-96d44ae55b82.jpg"
    }
}
