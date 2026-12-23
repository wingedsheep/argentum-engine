package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Truce = card("Truce") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Each player may draw up to two cards. For each card less than two a player draws this way, that " +
        "player gains 2 life."

    spell {
        effect = Patterns.Hand.eachPlayerMayDraw(maxCards = 2, lifePerCardNotDrawn = 2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Melissa A. Benson"
        flavorText = "\"The people of Aysen feed us, and we don't kill them. That's my kind of truce.\"\n—Eron the Relentless"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35c5fd74-bd46-4833-ae25-1a11a8c15ed2.jpg?1783947298"
    }
}
