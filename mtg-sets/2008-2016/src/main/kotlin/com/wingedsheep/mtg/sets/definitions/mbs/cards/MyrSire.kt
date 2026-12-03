package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Myr Sire
 * {2}
 * Artifact Creature — Phyrexian Myr
 * 1/1
 * When this creature dies, create a 1/1 colorless Phyrexian Myr artifact creature token.
 */
val MyrSire = card("Myr Sire") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Myr"
    power = 1
    toughness = 1
    oracleText = "When this creature dies, create a 1/1 colorless Phyrexian Myr artifact creature token."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Phyrexian", "Myr"),
            artifactToken = true
        )
        description = "When this creature dies, create a 1/1 colorless Phyrexian Myr artifact creature token."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "116"
        artist = "Jaime Jones"
        flavorText = "For the Phyrexians, death is not an end, nor a one-time occurrence."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/507979fd-5459-4933-8707-adc303750ce9.jpg"
    }
}
