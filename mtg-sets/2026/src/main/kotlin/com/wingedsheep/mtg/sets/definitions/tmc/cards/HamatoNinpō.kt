package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HamatoNinpō = card("Hamato Ninpō") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Hamato Ninpō deals 4 damage to target attacking or blocking creature."

    spell {
        val t = target(TargetFilter.AttackingOrBlockingCreature)
        effect = Effects.DealDamage(4, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "Lie Setiawan"
        flavorText = "Strike with swiftness. Strike with purpose. Strike true."
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30f96e3b-fa3b-4737-ad66-1876a2482f14.jpg?1783904140"
    }
}
