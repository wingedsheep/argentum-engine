package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GinTakCharge = card("Gin'tak Charge") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Gin'tak Charge deals 2 damage to any target."

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "163"
        artist = "Johann Bodin"
        flavorText = "Four thousand throats may be cut in one night by a running man.\n—Klingon proverb"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5d7bb33-fdf7-479a-93df-b2d0acddf033.jpg?1785981126"
    }
}
