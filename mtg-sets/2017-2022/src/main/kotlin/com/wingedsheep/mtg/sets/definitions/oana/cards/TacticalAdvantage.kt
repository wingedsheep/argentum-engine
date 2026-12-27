package com.wingedsheep.mtg.sets.definitions.oana.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TacticalAdvantage = card("Tactical Advantage") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target blocking or blocked creature you control gets +2/+2 until end of turn."

    spell {
        val fighter = target(TargetFilter(
            GameObjectFilter.Creature.blocking().youControl() or GameObjectFilter.Creature.blocked().youControl()
        ))
        effect = Effects.ModifyStats(2, 2, fighter)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "12"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be47350e-7b58-490f-be37-22a945f319ab.jpg?1783934408"
    }
}
