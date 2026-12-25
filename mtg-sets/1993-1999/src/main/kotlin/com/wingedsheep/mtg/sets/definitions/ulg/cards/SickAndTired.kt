package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SickAndTired = card("Sick and Tired") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Two target creatures each get -1/-1 until end of turn."

    spell {
        val chosen = targets(TargetFilter.Creature, 2)
        effect = Effects.ForEachTargetOf(chosen, Effects.ModifyStats(-1, -1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Val Mayerik"
        flavorText = "The Phyrexians' only interest in organic life is discerning its weakness."
        imageUri = "https://cards.scryfall.io/normal/front/8/7/8736f8a2-ee8d-49d2-883f-b22cbe3f3645.jpg?1783946239"
        ruling("2004-10-04", "Must target two different creatures.")
    }
}
