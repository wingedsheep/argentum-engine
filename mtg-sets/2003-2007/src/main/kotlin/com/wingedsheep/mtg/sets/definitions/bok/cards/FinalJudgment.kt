package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FinalJudgment = card("Final Judgment") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Exile all creatures."

    spell {
        effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.Exile(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Kev Walker"
        flavorText = "\"The clashing warriors turned to face O-Kagachi, the greatest kami, and their sigh of awe was their last breath.\"\n—*Great Battles of Kamigawa*"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/2503e136-031f-498a-b042-4077baebe8f8.jpg?1783944215"
    }
}
