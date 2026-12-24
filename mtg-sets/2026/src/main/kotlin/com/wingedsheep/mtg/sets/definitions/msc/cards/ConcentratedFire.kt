package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ConcentratedFire = card("Concentrated Fire") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Concentrated Fire deals 5 damage to target creature."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(5, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "847"
        artist = "Bachzim"
        flavorText = "\"Big target, big firepower. Don't hold back!\" Tony shouted. \"Copy that. I never do,\" James calmly replied."
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1bacc47-6e3f-4985-8711-72ed0a1ba7cf.jpg?1783902993"
    }
}
