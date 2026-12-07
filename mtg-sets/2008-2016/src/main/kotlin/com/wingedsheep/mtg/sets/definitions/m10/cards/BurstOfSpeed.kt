package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Burst of Speed
 * {R}
 * Sorcery
 * Creatures you control gain haste until end of turn. (They can attack and {T} even if they just came under your control.)
 */
val BurstOfSpeed = card("Burst of Speed") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Creatures you control gain haste until end of turn. (They can attack and {T} even if they just came under your control.)"

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl()),
            Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "129"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Great generals inspire by example. Goblin chieftains inspire by electrifying the barracks."
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc8c7aa0-2067-4513-a658-ed866279e671.jpg"
    }
}
