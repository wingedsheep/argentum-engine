package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MaliciousAdvice = card("Malicious Advice") {
    manaCost = "{X}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Instant"
    oracleText = "Tap X target artifacts, creatures, and/or lands. You lose X life."

    spell {
        val eligible = GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land
        targets(TargetFilter(eligible), exactly = DynamicAmounts.xValue())
        effect = Effects.TapEachTarget() then Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "114"
        artist = "Glen Angus"
        flavorText = "\"Rule through fear, Darigaaz. Only if the dragons feel terror will they truly be your servants.\"\n—Tevesh Szat"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b1547c2-ae9f-4871-a675-4026bf20e7e1.jpg?1783945605"
    }
}
