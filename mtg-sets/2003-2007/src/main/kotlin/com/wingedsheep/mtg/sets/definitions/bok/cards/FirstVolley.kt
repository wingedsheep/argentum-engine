package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FirstVolley = card("First Volley") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Arcane"
    oracleText = "First Volley deals 1 damage to target creature and 1 damage to that creature's controller."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, t) then Effects.DealDamage(1, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "Glen Angus"
        flavorText = "\"We searched their bodies for signs of the blades that had killed them, but found nothing more than scorched flesh.\"\n—Tender-Hand, kitsune healer"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6e5e360-ed47-40c1-8ad7-57645c2854ca.jpg?1783944191"
    }
}
