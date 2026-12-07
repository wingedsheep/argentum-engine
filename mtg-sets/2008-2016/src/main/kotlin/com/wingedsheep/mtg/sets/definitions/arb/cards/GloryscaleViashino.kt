package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gloryscale Viashino
 * {1}{R}{G}{W}
 * Creature — Lizard Soldier
 * 3/3
 * Whenever you cast a multicolored spell, this creature gets +3/+3 until end of turn.
 */
val GloryscaleViashino = card("Gloryscale Viashino") {
    manaCost = "{1}{R}{G}{W}"
    colorIdentity = "GRW"
    typeLine = "Creature — Lizard Soldier"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a multicolored spell, this creature gets +3/+3 until end of turn."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Multicolored)
        effect = Effects.ModifyStats(3, 3, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "120"
        artist = "Volkan Baǵa"
        flavorText = "\"This is a new world and a new war. We need warriors who know chaos and how to combat it.\"\n—Lisha of the Azure"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e02e9e6-4cff-404a-94a3-e844ef7cadee.jpg"
    }
}
