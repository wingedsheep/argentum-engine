package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val HungerOfTheNim = card("Hunger of the Nim") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target creature gets +1/+0 until end of turn for each artifact you control."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count(),
            DynamicAmounts.fixed(0),
            t
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Puddnhead"
        flavorText = "Their pain is so great, they can't help but share it with others."
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bba50e47-2417-447f-b334-50ef0faecfae.jpg?1783944443"
    }
}
