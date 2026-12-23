package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Exile = card("Exile") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile target nonwhite attacking creature. You gain life equal to its toughness."

    spell {
        val attacker = target(TargetFilter(GameObjectFilter.Creature.attacking().notColor(Color.WHITE)))
        effect = Effects.Exile(attacker) then Effects.GainLife(DynamicAmounts.toughnessOf(attacker))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/108b85ff-ed03-4b3e-872f-1cad1a27b930.jpg?1783947203"
    }
}
