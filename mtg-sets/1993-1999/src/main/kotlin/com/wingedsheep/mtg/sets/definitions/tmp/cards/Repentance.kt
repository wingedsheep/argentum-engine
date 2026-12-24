package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Repentance = card("Repentance") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Target creature deals damage to itself equal to its power."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.powerOf(t), t, damageSource = t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "Ron Spencer"
        flavorText = "\"The cannon wasn't aimed at you!\" pleaded Vhati. \"I'm not sure which is more pathetic,\" replied Greven, \"your judgment or your aim.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e28ac76-c671-4be1-bcfc-17f2d7bbe08f.jpg?1783946662"
    }
}
