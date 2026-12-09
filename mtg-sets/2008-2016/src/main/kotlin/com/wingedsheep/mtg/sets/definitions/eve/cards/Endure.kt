package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Endure
 * {3}{W}{W}
 * Instant
 * Prevent all damage that would be dealt to you and permanents you control this turn.
 */
val Endure = card("Endure") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent all damage that would be dealt to you and permanents you control this turn."

    spell {
        effect = Effects.PreventDamage(toGroup = GameObjectFilter.Permanent.youControl(), alsoToYou = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Ralph Horsley"
        flavorText = "The Aurora had lessened the kithkins' kindness, deepened their paranoia, and " +
            "dulled their sense of pain."
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd7904ba-0764-4dd3-9c78-35f799e99049.jpg"
    }
}
