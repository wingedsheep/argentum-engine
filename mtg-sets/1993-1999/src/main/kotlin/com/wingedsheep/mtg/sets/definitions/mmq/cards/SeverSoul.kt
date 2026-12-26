package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SeverSoul = card("Sever Soul") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target nonblack creature. It can't be regenerated. You gain life equal to its toughness."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.notColor(Color.BLACK)))
        effect = Effects.Destroy(t, noRegenerate = true) then
            Effects.GainLife(DynamicAmounts.toughnessOf(t))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "159"
        artist = "Jeff Easley"
        flavorText = "\"With the proper tools, even the Great River can be dammed.\"\n—Ta-Spon, Cho-Arrim executioner"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2d84fec-18f1-4231-a293-0dc1ff868a40.jpg?1783945946"
    }
}
