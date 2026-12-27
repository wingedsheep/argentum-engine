package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MisthiossFury = card("Misthios's Fury") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Misthios's Fury deals 3 damage to target creature. If you control an Equipment, Misthios's Fury also deals 2 damage to that creature's controller."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(3, t) then Effects.If(
            Conditions.YouControl(GameObjectFilter.Permanent.withSubtype(Subtype.EQUIPMENT)),
            Effects.DealDamage(2, EffectTarget.TargetController)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "291"
        artist = "Allen Morris"
        flavorText = "\"I'm tired of all this sneaking. Come out and face me!\"\n—Kassandra, Eagle Bearer"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e34a45ab-793e-4198-8327-e13287e0b74c.jpg?1783910892"
    }
}
