package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.splice
import com.wingedsheep.sdk.model.Rarity

val VitalSurge = card("Vital Surge") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant — Arcane"
    oracleText = "You gain 3 life.\n" +
        "Splice onto Arcane {1}{G} (As you cast an Arcane spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    splice("{1}{G}")

    spell {
        effect = Effects.GainLife(3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "150"
        artist = "Douglas Shuler"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba28f326-67d1-4afb-90fe-e9f036210942.jpg?1783944179"
    }
}
